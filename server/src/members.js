import { Router } from 'express';
import bcrypt from 'bcryptjs';

const ROLES = new Set(['owner', 'exec', 'member']);
const STATUSES = new Set(['pending', 'active', 'left', 'locked']);
const DB_ROLES = { owner: 'CHU_NHIEM', exec: 'BDH', member: 'THANH_VIEN' };
const EMAIL_RE = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
const PHONE_RE = /^(0|\+84)\d{8,10}$/;

function badRequest(res, message, details = {}) {
  return res.status(400).json({ error: { code: 'VALIDATION_ERROR', message, details } });
}

function parsePositiveInt(value, fallback, max = Number.MAX_SAFE_INTEGER) {
  if (value === undefined) return fallback;
  if (!/^\d+$/.test(String(value))) return null;
  const parsed = Number(value);
  return parsed > 0 && parsed <= max ? parsed : null;
}

const asyncRoute = (handler) => (req, res, next) => Promise.resolve(handler(req, res, next)).catch(next);

/**
 * Build the members API router. `authenticate` and `requireAdmin` can be the
 * shared middleware from the host API; defaults are provided for this standalone
 * starter so the endpoints remain protected when run directly.
 */
export function createMembersRouter({ pool, authenticate, requireAdmin, requireOwner }) {
  if (!pool) throw new Error('createMembersRouter requires a PostgreSQL pool');
  const router = Router();
  const auth = authenticate ?? ((req, res, next) => {
    const header = req.get('authorization') ?? '';
    const token = header.match(/^Bearer\s+(.+)$/i)?.[1];
    if (!token) return res.status(401).json({ error: { code: 'UNAUTHORIZED', message: 'Vui lòng đăng nhập' } });
    try {
      req.user = req.app.locals.verifyToken(token);
      next();
    } catch {
      return res.status(401).json({ error: { code: 'UNAUTHORIZED', message: 'Phiên đăng nhập không hợp lệ' } });
    }
  });
  const admin = requireAdmin ?? ((req, res, next) => {
    if (!['owner', 'exec'].includes(req.user?.role)) {
      return res.status(403).json({ error: { code: 'FORBIDDEN', message: 'Bạn không có quyền thực hiện thao tác này' } });
    }
    next();
  });
  const owner = requireOwner ?? ((req, res, next) => {
    if (req.user?.role !== 'owner') {
      return res.status(403).json({ error: { code: 'FORBIDDEN', message: 'Chỉ Chủ nhiệm mới có quyền thực hiện thao tác này' } });
    }
    next();
  });

  router.get('/', auth, admin, asyncRoute(async (req, res) => {
    const page = parsePositiveInt(req.query.page, 1);
    const limit = parsePositiveInt(req.query.limit, 20, 100);
    const departmentId = req.query.department_id === undefined
      ? undefined : parsePositiveInt(req.query.department_id, null);
    const role = req.query.role;
    const status = req.query.status;
    if (!page) return badRequest(res, 'page phải là số nguyên dương');
    if (!limit) return badRequest(res, 'limit phải từ 1 đến 100');
    if (req.query.department_id !== undefined && !departmentId) return badRequest(res, 'department_id không hợp lệ');
    if (role !== undefined && !ROLES.has(role)) return badRequest(res, 'role không hợp lệ', { role: 'Giá trị không được hỗ trợ' });
    if (status !== undefined && !STATUSES.has(status)) return badRequest(res, 'status không hợp lệ', { status: 'Giá trị không được hỗ trợ' });

    const q = String(req.query.q ?? '').trim();
    if (q.length > 100) return badRequest(res, 'q không được dài quá 100 ký tự');
    const values = [];
    const where = [];
    const add = (value) => { values.push(value); return `$${values.length}`; };
    if (q) {
      const pattern = `%${q.replace(/[\\%_]/g, '\\$&')}%`;
      const p = add(pattern);
      where.push(`(u.full_name ILIKE ${p} ESCAPE E'\\\\' OR u.mssv ILIKE ${p} ESCAPE E'\\\\')`);
    }
    if (departmentId) where.push(`EXISTS (SELECT 1 FROM department_members udx WHERE udx.user_id = u.id AND udx.department_id = ${add(departmentId)})`);
    if (role) where.push(`u.role = ${add(DB_ROLES[role])}`);
    if (status) where.push(`u.status = ${add(status)}`);
    const clause = where.length ? `WHERE ${where.join(' AND ')}` : '';
    const totalResult = await pool.query(`SELECT COUNT(*)::int AS total FROM users u ${clause}`, values);
    const total = totalResult.rows[0].total;
    const offset = (page - 1) * limit;
    const dataValues = [...values, limit, offset];
    const limitParam = `$${values.length + 1}`;
    const offsetParam = `$${values.length + 2}`;
    const result = await pool.query(
      `SELECT u.id, u.full_name, u.mssv AS student_id, u.email, u.avatar_url,
              CASE u.role WHEN 'CHU_NHIEM' THEN 'owner' WHEN 'BDH' THEN 'exec' ELSE 'member' END AS role,
              u.status,
              COALESCE(d.departments, '[]'::json) AS departments
       FROM users u
       LEFT JOIN LATERAL (
         SELECT json_agg(json_build_object('id', x.id, 'name', x.name, 'position', x.position)
                         ORDER BY x.name) AS departments
         FROM (SELECT dep.id, dep.name, ud.position
               FROM department_members ud JOIN departments dep ON dep.id = ud.department_id
               WHERE ud.user_id = u.id) x
       ) d ON TRUE
       ${clause}
       ORDER BY u.full_name ASC, u.id ASC
       LIMIT ${limitParam} OFFSET ${offsetParam}`,
      dataValues
    );
    res.json({
      data: result.rows,
      pagination: { page, limit, total, total_pages: Math.ceil(total / limit) }
    });
  }));

  router.get('/:id', auth, admin, asyncRoute(async (req, res) => {
    const id = parsePositiveInt(req.params.id, null);
    if (!id) return badRequest(res, 'id không hợp lệ');
    const result = await pool.query(
      `SELECT u.id, u.full_name, u.mssv AS student_id, u.email, u.phone, u.avatar_url, u.status_reason,
              CASE u.role WHEN 'CHU_NHIEM' THEN 'owner' WHEN 'BDH' THEN 'exec' ELSE 'member' END AS role,
              u.status, u.created_at,
              COALESCE(d.departments, '[]'::json) AS departments,
              COALESCE(a.registered, 0)::int AS registered,
              COALESCE(a.attended, 0)::int AS attended
       FROM users u
       LEFT JOIN LATERAL (
         SELECT json_agg(json_build_object('id', x.id, 'name', x.name, 'position', x.position)
                         ORDER BY x.name) AS departments
         FROM (SELECT dep.id, dep.name, ud.position
               FROM department_members ud JOIN departments dep ON dep.id = ud.department_id
               WHERE ud.user_id = u.id) x
       ) d ON TRUE
       LEFT JOIN LATERAL (
         SELECT (SELECT COUNT(DISTINCT r.event_id) FROM event_registrations r WHERE r.user_id = u.id) AS registered,
                (SELECT COUNT(DISTINCT at.event_id) FROM event_registrations at WHERE at.user_id = u.id AND at.checked_in_at IS NOT NULL) AS attended
       ) a ON TRUE
       WHERE u.id = $1`, [id]
    );
    if (!result.rowCount) return res.status(404).json({ error: { code: 'NOT_FOUND', message: 'Không tìm thấy thành viên' } });
    const { registered, attended, ...member } = result.rows[0];
    res.json({ data: { ...member, attendance_summary: { registered, attended } } });
  }));

  async function fetchMemberDetail(client, id) {
    const result = await client.query(
      `SELECT u.id, u.full_name, u.mssv AS student_id, u.email, u.phone, u.avatar_url, u.status_reason,
              CASE u.role WHEN 'CHU_NHIEM' THEN 'owner' WHEN 'BDH' THEN 'exec' ELSE 'member' END AS role,
              u.status, u.created_at,
              COALESCE(d.departments, '[]'::json) AS departments,
              COALESCE(a.registered, 0)::int AS registered,
              COALESCE(a.attended, 0)::int AS attended
       FROM users u
       LEFT JOIN LATERAL (
         SELECT json_agg(json_build_object('id', x.id, 'name', x.name, 'position', x.position)
                         ORDER BY x.name) AS departments
         FROM (SELECT dep.id, dep.name, ud.position
               FROM department_members ud JOIN departments dep ON dep.id = ud.department_id
               WHERE ud.user_id = u.id) x
       ) d ON TRUE
       LEFT JOIN LATERAL (
         SELECT (SELECT COUNT(DISTINCT r.event_id) FROM event_registrations r WHERE r.user_id = u.id AND r.status = 'registered') AS registered,
                (SELECT COUNT(DISTINCT at.event_id) FROM event_registrations at WHERE at.user_id = u.id AND at.checked_in_at IS NOT NULL) AS attended
       ) a ON TRUE
       WHERE u.id = $1`, [id]
    );
    if (!result.rowCount) return null;
    const { registered, attended, ...member } = result.rows[0];
    return { ...member, attendance_summary: { registered, attended } };
  }

  router.post('/', auth, admin, asyncRoute(async (req, res) => {
    const body = req.body ?? {};
    const fullName = String(body.full_name ?? '').trim();
    const email = String(body.email ?? '').trim().toLowerCase();
    const studentId = String(body.student_id ?? '').trim();
    const phoneRaw = body.phone === undefined || body.phone === null ? '' : String(body.phone).trim();
    const phone = phoneRaw.length > 0 ? phoneRaw : null;
    const password = String(body.password ?? '');
    const role = body.role === undefined || body.role === null || body.role === '' ? 'member' : String(body.role);
    const status = body.status === undefined || body.status === null || body.status === '' ? 'active' : String(body.status);
    const deptIdsRaw = Array.isArray(body.department_ids) ? body.department_ids : [];

    if (!fullName || fullName.length > 120) return badRequest(res, 'Họ tên không hợp lệ', { full_name: 'Bắt buộc (tối đa 120 ký tự)' });
    if (!email || !EMAIL_RE.test(email)) return badRequest(res, 'Email không hợp lệ', { email: 'Email không đúng định dạng' });
    if (!studentId || studentId.length > 30) return badRequest(res, 'MSSV không hợp lệ', { student_id: 'Bắt buộc (tối đa 30 ký tự)' });
    if (phone && !PHONE_RE.test(phone)) return badRequest(res, 'Số điện thoại không hợp lệ', { phone: 'Bắt đầu bằng 0 hoặc +84' });
    if (password.length < 8 || password.length > 72) return badRequest(res, 'Mật khẩu phải từ 8 đến 72 ký tự', { password: 'Tối thiểu 8 ký tự' });
    if (!ROLES.has(role)) return badRequest(res, 'Vai trò không hợp lệ', { role: 'Giá trị không được hỗ trợ' });
    if (!STATUSES.has(status)) return badRequest(res, 'Trạng thái không hợp lệ', { status: 'Giá trị không được hỗ trợ' });

    const deptIds = [...new Set(deptIdsRaw.map((v) => parsePositiveInt(v, null)).filter(Boolean))];
    if (deptIds.length !== deptIdsRaw.length && deptIdsRaw.some((v) => !parsePositiveInt(v, null))) {
      return badRequest(res, 'department_ids không hợp lệ');
    }

    const passwordHash = await bcrypt.hash(password, 10);
    const client = await pool.connect();
    try {
      await client.query('BEGIN');
      const dupEmail = await client.query('SELECT 1 FROM users WHERE lower(email) = $1 LIMIT 1', [email]);
      if (dupEmail.rowCount) {
        await client.query('ROLLBACK');
        return res.status(409).json({ error: { code: 'EMAIL_EXISTS', message: 'Email này đã tồn tại trong hệ thống' } });
      }
      const dupMssv = await client.query('SELECT 1 FROM users WHERE mssv = $1 LIMIT 1', [studentId]);
      if (dupMssv.rowCount) {
        await client.query('ROLLBACK');
        return res.status(409).json({ error: { code: 'STUDENT_ID_EXISTS', message: 'Mã số sinh viên này đã tồn tại' } });
      }

      const inserted = await client.query(
        `INSERT INTO users (mssv, full_name, email, password_hash, phone, role, status)
         VALUES ($1, $2, $3, $4, $5, $6, $7)
         RETURNING id`,
        [studentId, fullName, email, passwordHash, phone, DB_ROLES[role], status]
      );
      const userId = inserted.rows[0].id;

      for (const depId of deptIds) {
        const depExists = await client.query('SELECT 1 FROM departments WHERE id = $1', [depId]);
        if (!depExists.rowCount) {
          await client.query('ROLLBACK');
          return badRequest(res, `Không tìm thấy ban id=${depId}`);
        }
        await client.query(
          `INSERT INTO department_members (department_id, user_id, position)
           VALUES ($1, $2, 'THANH_VIEN')
           ON CONFLICT DO NOTHING`,
          [depId, userId]
        );
      }

      const detail = await fetchMemberDetail(client, userId);
      await client.query('COMMIT');
      return res.status(201).json({ data: detail });
    } catch (err) {
      await client.query('ROLLBACK').catch(() => {});
      if (err?.code === '23505') {
        const detail = String(err.detail ?? '').toLowerCase();
        if (detail.includes('email')) {
          return res.status(409).json({ error: { code: 'EMAIL_EXISTS', message: 'Email này đã tồn tại trong hệ thống' } });
        }
        if (detail.includes('mssv')) {
          return res.status(409).json({ error: { code: 'STUDENT_ID_EXISTS', message: 'Mã số sinh viên này đã tồn tại' } });
        }
      }
      throw err;
    } finally {
      client.release();
    }
  }));

  router.put('/:id', auth, admin, asyncRoute(async (req, res) => {
    const id = parsePositiveInt(req.params.id, null);
    if (!id) return badRequest(res, 'id không hợp lệ');

    const body = req.body ?? {};
    const updates = [];
    const values = [];
    const add = (value) => { values.push(value); return `$${values.length}`; };

    if (body.full_name !== undefined) {
      const fullName = String(body.full_name ?? '').trim();
      if (!fullName || fullName.length > 120) return badRequest(res, 'Họ tên không hợp lệ', { full_name: 'Bắt buộc (tối đa 120 ký tự)' });
      updates.push(`full_name = ${add(fullName)}`);
    }
    let emailCheck = null;
    if (body.email !== undefined) {
      const email = String(body.email ?? '').trim().toLowerCase();
      if (!email || !EMAIL_RE.test(email)) return badRequest(res, 'Email không hợp lệ', { email: 'Email không đúng định dạng' });
      emailCheck = email;
      updates.push(`email = ${add(email)}`);
    }
    let mssvCheck = null;
    if (body.student_id !== undefined) {
      const studentId = String(body.student_id ?? '').trim();
      if (!studentId || studentId.length > 30) return badRequest(res, 'MSSV không hợp lệ', { student_id: 'Bắt buộc (tối đa 30 ký tự)' });
      mssvCheck = studentId;
      updates.push(`mssv = ${add(studentId)}`);
    }
    if (body.phone !== undefined) {
      const phoneRaw = body.phone === null ? '' : String(body.phone).trim();
      const phone = phoneRaw.length > 0 ? phoneRaw : null;
      if (phone && !PHONE_RE.test(phone)) return badRequest(res, 'Số điện thoại không hợp lệ', { phone: 'Bắt đầu bằng 0 hoặc +84' });
      updates.push(`phone = ${add(phone)}`);
    }
    if (updates.length === 0) return badRequest(res, 'Không có trường nào để cập nhật');

    const client = await pool.connect();
    try {
      await client.query('BEGIN');
      const existing = await client.query('SELECT id FROM users WHERE id = $1', [id]);
      if (!existing.rowCount) {
        await client.query('ROLLBACK');
        return res.status(404).json({ error: { code: 'NOT_FOUND', message: 'Không tìm thấy thành viên' } });
      }
      if (emailCheck) {
        const dup = await client.query('SELECT 1 FROM users WHERE lower(email) = $1 AND id <> $2 LIMIT 1', [emailCheck, id]);
        if (dup.rowCount) {
          await client.query('ROLLBACK');
          return res.status(409).json({ error: { code: 'EMAIL_EXISTS', message: 'Email này đã tồn tại trong hệ thống' } });
        }
      }
      if (mssvCheck) {
        const dup = await client.query('SELECT 1 FROM users WHERE mssv = $1 AND id <> $2 LIMIT 1', [mssvCheck, id]);
        if (dup.rowCount) {
          await client.query('ROLLBACK');
          return res.status(409).json({ error: { code: 'STUDENT_ID_EXISTS', message: 'Mã số sinh viên này đã tồn tại' } });
        }
      }

      updates.push('updated_at = now()');
      const idParam = add(id);
      await client.query(`UPDATE users SET ${updates.join(', ')} WHERE id = ${idParam}`, values);
      const detail = await fetchMemberDetail(client, id);
      await client.query('COMMIT');
      return res.json({ data: detail });
    } catch (err) {
      await client.query('ROLLBACK').catch(() => {});
      throw err;
    } finally {
      client.release();
    }
  }));

  router.patch('/:id/status', auth, admin, asyncRoute(async (req, res) => {
    const id = parsePositiveInt(req.params.id, null);
    if (!id) return badRequest(res, 'id không hợp lệ');

    const status = String(req.body?.status ?? '');
    if (!STATUSES.has(status)) {
      return badRequest(res, 'Trạng thái không hợp lệ', { status: 'Chỉ chấp nhận active, pending, left hoặc locked' });
    }
    const reason = typeof req.body?.reason === 'string' ? req.body.reason.trim() : '';
    if (status === 'locked' && (reason.length < 5 || reason.length > 2000)) {
      return badRequest(res, 'Lý do khóa phải từ 5 đến 2000 ký tự', { reason: 'Bắt buộc khi khóa tài khoản' });
    }
    if (String(id) === String(req.user?.id) && status !== 'active') {
      return badRequest(res, 'Không thể tự vô hiệu hóa tài khoản đang đăng nhập');
    }

    const client = await pool.connect();
    try {
      await client.query('BEGIN');
      const existing = await client.query('SELECT id FROM users WHERE id = $1', [id]);
      if (!existing.rowCount) {
        await client.query('ROLLBACK');
        return res.status(404).json({ error: { code: 'NOT_FOUND', message: 'Không tìm thấy thành viên' } });
      }
      const invalidateToken = status === 'left' || status === 'locked';
      await client.query(
        `UPDATE users
         SET status = $1,
             status_reason = CASE WHEN $1 IN ('locked', 'left') THEN NULLIF($2, '') ELSE NULL END,
             token_version = token_version + $3,
             updated_at = now()
         WHERE id = $4`,
        [status, reason, invalidateToken ? 1 : 0, id]
      );
      const detail = await fetchMemberDetail(client, id);
      await client.query('COMMIT');
      return res.json({ data: detail });
    } catch (err) {
      await client.query('ROLLBACK').catch(() => {});
      throw err;
    } finally {
      client.release();
    }
  }));

  // PATCH /api/v1/members/:id/role (T8 / UC19) — Chỉ Chủ nhiệm được đổi vai trò hệ thống (exec, member).
  // Không tăng token_version để quyền mới có hiệu lực ngay ở lần gọi API tiếp theo (auth middleware đọc role trực tiếp từ DB).
  router.patch('/:id/role', auth, owner, asyncRoute(async (req, res) => {
    const id = parsePositiveInt(req.params.id, null);
    if (!id) return badRequest(res, 'id không hợp lệ');

    const role = String(req.body?.role ?? '').trim();
    if (role === 'owner') {
      return badRequest(
        res,
        'Không thể gán vai trò Chủ nhiệm tại đây. Vui lòng dùng chức năng Chuyển giao Chủ nhiệm.',
        { role: 'Dùng POST /club/transfer-ownership (UC20) để chuyển giao Chủ nhiệm' }
      );
    }
    if (!['exec', 'member'].includes(role)) {
      return badRequest(res, 'Vai trò không hợp lệ', { role: 'Chỉ chấp nhận exec hoặc member' });
    }
    if (String(id) === String(req.user?.id)) {
      return badRequest(
        res,
        'Không thể tự thay đổi vai trò Chủ nhiệm của chính mình. Vui lòng dùng chức năng Chuyển giao Chủ nhiệm.'
      );
    }

    const client = await pool.connect();
    try {
      await client.query('BEGIN');
      const existing = await client.query('SELECT id, role, status FROM users WHERE id = $1 FOR UPDATE', [id]);
      if (!existing.rowCount) {
        await client.query('ROLLBACK');
        return res.status(404).json({ error: { code: 'NOT_FOUND', message: 'Không tìm thấy thành viên' } });
      }
      if (['CHU_NHIEM', 'owner'].includes(existing.rows[0].role)) {
        await client.query('ROLLBACK');
        return badRequest(
          res,
          'Không thể thay đổi vai trò của Chủ nhiệm tại đây. Vui lòng dùng chức năng Chuyển giao Chủ nhiệm.'
        );
      }

      await client.query(
        'UPDATE users SET role = $1, updated_at = now() WHERE id = $2',
        [DB_ROLES[role], id]
      );
      const detail = await fetchMemberDetail(client, id);
      await client.query('COMMIT');
      return res.json({ data: detail });
    } catch (err) {
      await client.query('ROLLBACK').catch(() => {});
      throw err;
    } finally {
      client.release();
    }
  }));

  router.use((error, req, res, next) => {
    next(error);
  });
  return router;
}
