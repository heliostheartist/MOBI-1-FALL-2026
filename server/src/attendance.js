import { randomBytes } from 'node:crypto';
import { Router } from 'express';

const asyncRoute = (handler) => (req, res, next) => Promise.resolve(handler(req, res, next)).catch(next);
const fail = (res, status, code, message) => res.status(status).json({ error: { code, message } });
const idParam = (value) => /^\d+$/.test(String(value)) && Number(value) > 0 ? Number(value) : null;

export function createAttendanceRouter({ pool, authenticate: sharedAuthenticate }) {
  if (!pool) throw new Error('createAttendanceRouter requires a PostgreSQL pool');
  const router = Router();
  const authenticate = sharedAuthenticate ?? ((req, res, next) => {
    const token = (req.get('authorization') ?? '').match(/^Bearer\s+(.+)$/i)?.[1];
    if (!token) return fail(res, 401, 'UNAUTHORIZED', 'Vui lòng đăng nhập');
    try {
      req.user = req.app.locals.verifyToken(token);
      next();
    } catch {
      return fail(res, 401, 'UNAUTHORIZED', 'Phiên đăng nhập không hợp lệ');
    }
  });
  const member = (req, res, next) => {
    if (!['member', 'owner', 'exec'].includes(req.user?.role)) return fail(res, 403, 'FORBIDDEN', 'Tài khoản không có quyền điểm danh');
    if (req.user?.status === 'pending') return fail(res, 403, 'ACCOUNT_NOT_APPROVED', 'Tài khoản đang chờ duyệt, chưa thể sử dụng tính năng này');
    if (req.user?.status && req.user.status !== 'active') return fail(res, 403, 'ACCOUNT_DISABLED', 'Tài khoản đã bị vô hiệu hóa');
    next();
  };
  const admin = (req, res, next) => {
    if (!['owner', 'exec'].includes(req.user?.role)) return fail(res, 403, 'FORBIDDEN', 'Chỉ ban điều hành được tạo mã QR');
    next();
  };
  const userIdOf = (user) => Number(user.id ?? user.user_id ?? user.sub);

  router.post('/events/:id/qr', authenticate, admin, asyncRoute(async (req, res) => {
    const eventId = idParam(req.params.id);
    if (!eventId) return fail(res, 400, 'VALIDATION_ERROR', 'id sự kiện không hợp lệ');
    const validMinutes = req.body?.valid_minutes ?? 15;
    if (typeof validMinutes !== 'number' || !Number.isFinite(validMinutes) || validMinutes <= 0 || validMinutes > 120) {
      return fail(res, 400, 'VALIDATION_ERROR', 'valid_minutes phải lớn hơn 0 và không quá 120');
    }
    const client = await pool.connect();
    try {
      await client.query('BEGIN');
      const event = await client.query("SELECT id, (status = 'cancelled') AS is_cancelled FROM events WHERE id = $1 FOR UPDATE", [eventId]);
      if (!event.rowCount) { await client.query('ROLLBACK'); return fail(res, 404, 'NOT_FOUND', 'Không tìm thấy sự kiện'); }
      if (event.rows[0].is_cancelled) { await client.query('ROLLBACK'); return fail(res, 409, 'EVENT_CANCELLED', 'Sự kiện đã bị hủy'); }
      await client.query('UPDATE attendance_qr_tokens SET revoked_at = NOW() WHERE event_id = $1 AND revoked_at IS NULL', [eventId]);
      const token = randomBytes(24).toString('hex');
      const created = await client.query(
        `INSERT INTO attendance_qr_tokens (event_id, token, expires_at, created_by)
         VALUES ($1, $2, NOW() + ($3::double precision * INTERVAL '1 minute'), $4) RETURNING expires_at`,
        [eventId, token, validMinutes, userIdOf(req.user)]
      );
      await client.query('COMMIT');
      res.status(201).json({ data: { token, event_id: eventId, expires_at: created.rows[0].expires_at } });
    } catch (error) {
      await client.query('ROLLBACK').catch(() => {});
      throw error;
    } finally { client.release(); }
  }));

  router.post('/attendance', authenticate, member, asyncRoute(async (req, res) => {
    const token = typeof req.body?.token === 'string' ? req.body.token.trim() : '';
    if (!/^[a-f0-9]{48}$/i.test(token)) return fail(res, 400, 'QR_EXPIRED', 'Mã QR không hợp lệ hoặc đã hết hạn');
    const userId = userIdOf(req.user);
    if (!Number.isSafeInteger(userId) || userId <= 0) return fail(res, 401, 'UNAUTHORIZED', 'Tài khoản đăng nhập thiếu mã người dùng');

    const client = await pool.connect();
    try {
      await client.query('BEGIN');
      const qr = await client.query(
        `SELECT q.event_id, e.title, (e.status = 'cancelled') AS is_cancelled
         FROM attendance_qr_tokens q JOIN events e ON e.id = q.event_id
         WHERE q.token = $1 AND q.revoked_at IS NULL AND q.expires_at > NOW() FOR UPDATE OF q`, [token]
      );
      if (!qr.rowCount) { await client.query('ROLLBACK'); return fail(res, 400, 'QR_EXPIRED', 'Mã QR không hợp lệ hoặc đã hết hạn'); }
      const event = qr.rows[0];
      if (event.is_cancelled) { await client.query('ROLLBACK'); return fail(res, 409, 'EVENT_CANCELLED', 'Sự kiện đã bị hủy'); }
      const registration = await client.query(
        `SELECT id, checked_in_at FROM event_registrations
         WHERE event_id = $1 AND user_id = $2 FOR UPDATE`, [event.event_id, userId]
      );
      if (!registration.rowCount) { await client.query('ROLLBACK'); return fail(res, 403, 'NOT_REGISTERED', 'Bạn chưa đăng ký sự kiện này'); }
      if (registration.rows[0].checked_in_at) { await client.query('ROLLBACK'); return fail(res, 409, 'ALREADY_CHECKED_IN', 'Bạn đã điểm danh sự kiện này'); }
      const checked = await client.query(
        `UPDATE event_registrations SET checked_in_at = NOW(), check_in_method = 'qr'
         WHERE id = $1 AND checked_in_at IS NULL RETURNING checked_in_at`, [registration.rows[0].id]
      );
      if (!checked.rowCount) { await client.query('ROLLBACK'); return fail(res, 409, 'ALREADY_CHECKED_IN', 'Bạn đã điểm danh sự kiện này'); }
      await client.query('COMMIT');
      res.status(201).json({ data: {
        event_id: event.event_id,
        event_title: event.title,
        user_id: userId,
        full_name: req.user.full_name ?? req.user.name ?? null,
        student_id: req.user.student_id ?? req.user.mssv ?? null,
        checked_in_at: checked.rows[0].checked_in_at
      } });
    } catch (error) {
      await client.query('ROLLBACK').catch(() => {});
      throw error;
    } finally { client.release(); }
  }));
  router.post('/events/:id/attendance/manual', authenticate, admin, asyncRoute(async (req, res) => {
    const eventId = idParam(req.params.id);
    const userId = idParam(req.body?.user_id);
    if (!eventId || !userId) return fail(res, 400, 'VALIDATION_ERROR', 'Sự kiện và user_id phải hợp lệ');
    const client = await pool.connect();
    try {
      await client.query('BEGIN');
      const event = await client.query("SELECT id, (status = 'cancelled') AS is_cancelled, title FROM events WHERE id = $1 FOR UPDATE", [eventId]);
      if (!event.rowCount) { await client.query('ROLLBACK'); return fail(res, 404, 'NOT_FOUND', 'Không tìm thấy sự kiện'); }
      if (event.rows[0].is_cancelled) { await client.query('ROLLBACK'); return fail(res, 409, 'EVENT_CANCELLED', 'Sự kiện đã bị hủy'); }
      const registration = await client.query(
        `SELECT id, checked_in_at FROM event_registrations
         WHERE event_id = $1 AND user_id = $2 FOR UPDATE`, [eventId, userId]
      );
      if (!registration.rowCount) { await client.query('ROLLBACK'); return fail(res, 403, 'NOT_REGISTERED', 'Thành viên chưa đăng ký sự kiện'); }
      if (registration.rows[0].checked_in_at) { await client.query('ROLLBACK'); return fail(res, 409, 'ALREADY_CHECKED_IN', 'Thành viên đã điểm danh'); }
      const checked = await client.query(
        `UPDATE event_registrations SET checked_in_at = NOW(), check_in_method = 'manual'
         WHERE id = $1 AND checked_in_at IS NULL RETURNING checked_in_at`, [registration.rows[0].id]
      );
      if (!checked.rowCount) { await client.query('ROLLBACK'); return fail(res, 409, 'ALREADY_CHECKED_IN', 'Thành viên đã điểm danh'); }
      await client.query('COMMIT');
      res.status(201).json({ data: { event_id: eventId, user_id: userId, event_title: event.rows[0].title, checked_in_at: checked.rows[0].checked_in_at, method: 'manual' } });
    } catch (error) {
      await client.query('ROLLBACK').catch(() => {});
      throw error;
    } finally { client.release(); }
  }));

  router.get('/events/:id/attendance', authenticate, admin, asyncRoute(async (req, res) => {
    const eventId = idParam(req.params.id);
    if (!eventId) return fail(res, 400, 'VALIDATION_ERROR', 'id sự kiện không hợp lệ');
    const exists = await pool.query('SELECT id FROM events WHERE id = $1', [eventId]);
    if (!exists.rowCount) return fail(res, 404, 'NOT_FOUND', 'Không tìm thấy sự kiện');
    const [summary, present, absent] = await Promise.all([
      pool.query(`SELECT COUNT(*)::int AS registered, COUNT(*) FILTER (WHERE checked_in_at IS NOT NULL)::int AS present,
                         COUNT(*) FILTER (WHERE checked_in_at IS NULL)::int AS absent
                  FROM event_registrations WHERE event_id = $1`, [eventId]),
      pool.query(`SELECT r.user_id, ('Thành viên #' || r.user_id::text) AS full_name,
                         r.user_id::text AS student_id, r.checked_in_at,
                         COALESCE(r.check_in_method, 'qr') AS method
                  FROM event_registrations r
                  WHERE r.event_id = $1 AND r.checked_in_at IS NOT NULL
                  ORDER BY r.checked_in_at DESC`, [eventId]),
      pool.query(`SELECT r.user_id, ('Thành viên #' || r.user_id::text) AS full_name,
                         r.user_id::text AS student_id
                  FROM event_registrations r
                  WHERE r.event_id = $1 AND r.checked_in_at IS NULL
                  ORDER BY r.user_id`)
    ]);
    res.json({ data: { summary: summary.rows[0], present: present.rows, absent: absent.rows } });
  }));

  router.get('/me/history', authenticate, member, asyncRoute(async (req, res) => {
    const userId = userIdOf(req.user);
    const page = Number(req.query.page ?? 1);
    const limit = Number(req.query.limit ?? 20);
    if (!Number.isInteger(page) || page < 1 || !Number.isInteger(limit) || limit < 1 || limit > 100) return fail(res, 400, 'VALIDATION_ERROR', 'Phân trang không hợp lệ');
    const values = [userId];
    const total = await pool.query(
      `SELECT COUNT(*)::int AS total
       FROM event_registrations
       WHERE user_id = $1 AND (status = 'registered' OR checked_in_at IS NOT NULL)`,
      values
    );
    const result = await pool.query(
      `SELECT e.id AS event_id, e.title, e.start_time, TRUE AS registered,
              (r.checked_in_at IS NOT NULL) AS attended, r.checked_in_at
       FROM event_registrations r JOIN events e ON e.id = r.event_id
       WHERE r.user_id = $1 AND (r.status = 'registered' OR r.checked_in_at IS NOT NULL)
       ORDER BY e.start_time DESC LIMIT $2 OFFSET $3`, [userId, limit, (page - 1) * limit]
    );
    const count = total.rows[0].total;
    res.json({ data: result.rows, pagination: { page, limit, total: count, total_pages: Math.ceil(count / limit) } });
  }));

  const dateFilter = (req, res) => {
    const from = req.query.from;
    const to = req.query.to;
    if ((from && !/^\d{4}-\d{2}-\d{2}$/.test(from)) || (to && !/^\d{4}-\d{2}-\d{2}$/.test(to))) {
      fail(res, 400, 'VALIDATION_ERROR', 'from/to phải theo định dạng YYYY-MM-DD');
      return null;
    }
    return { from: from ?? null, to: to ?? null };
  };
  router.get('/stats/events', authenticate, admin, asyncRoute(async (req, res) => {
    const dates = dateFilter(req, res);
    if (!dates) return;
    const page = Math.max(1, Number(req.query.page ?? 1));
    const limit = Math.min(100, Math.max(1, Number(req.query.limit ?? 20)));
    if (!Number.isInteger(page) || !Number.isInteger(limit)) return fail(res, 400, 'VALIDATION_ERROR', 'Phân trang không hợp lệ');
    const result = await pool.query(
      `SELECT e.id AS event_id, e.title, e.start_time, e.capacity,
              COUNT(r.id)::int AS registered,
              COUNT(r.id) FILTER (WHERE r.checked_in_at IS NOT NULL)::int AS attended
       FROM events e LEFT JOIN event_registrations r ON r.event_id = e.id
       WHERE ($1::date IS NULL OR e.start_time >= $1::date)
         AND ($2::date IS NULL OR e.start_time < ($2::date + INTERVAL '1 day'))
       GROUP BY e.id ORDER BY e.start_time DESC LIMIT $3 OFFSET $4`,
      [dates.from, dates.to, limit, (page - 1) * limit]
    );
    const data = result.rows.map(row => ({ ...row, registration_rate: Number(row.capacity) ? row.registered / Number(row.capacity) : 0, attendance_rate: row.registered ? row.attended / row.registered : 0 }));
    res.json({ data });
  }));

  router.get('/stats/members', authenticate, admin, asyncRoute(async (req, res) => {
    const dates = dateFilter(req, res);
    if (!dates) return;
    if (req.query.department_id !== undefined) return fail(res, 400, 'VALIDATION_ERROR', 'Lọc ban cần bảng hồ sơ thành viên, chưa có trong schema này');
    const page = Math.max(1, Number(req.query.page ?? 1));
    const limit = Math.min(100, Math.max(1, Number(req.query.limit ?? 20)));
    if (!Number.isInteger(page) || !Number.isInteger(limit)) return fail(res, 400, 'VALIDATION_ERROR', 'Phân trang không hợp lệ');
    const result = await pool.query(
      `SELECT r.user_id, ('Thành viên #' || r.user_id::text) AS full_name,
              r.user_id::text AS student_id,
              COUNT(r.id)::int AS registered,
              COUNT(r.id) FILTER (WHERE r.checked_in_at IS NOT NULL)::int AS attended
       FROM event_registrations r JOIN events e ON e.id = r.event_id
       WHERE ($1::date IS NULL OR e.start_time >= $1::date)
         AND ($2::date IS NULL OR e.start_time < ($2::date + INTERVAL '1 day'))
       GROUP BY r.user_id ORDER BY attended DESC, r.user_id LIMIT $3 OFFSET $4`,
      [dates.from, dates.to, limit, (page - 1) * limit]
    );
    const data = result.rows.map(row => ({ ...row, attendance_rate: row.registered ? row.attended / row.registered : 0 }));
    res.json({ data });
  }));

  return router;
}
