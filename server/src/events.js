import { Router } from 'express';

const asyncRoute = (handler) => (req, res, next) => Promise.resolve(handler(req, res, next)).catch(next);
const fail = (res, status, code, message) => res.status(status).json({ error: { code, message } });
const eventId = (value) => /^\d+$/.test(String(value)) && Number(value) > 0 ? Number(value) : null;
const EVENT_FIELDS = `
  e.id, e.title AS name, e.description, e.location,
  e.start_time AS start_at, e.end_time AS end_at,
  COALESCE(e.register_deadline, e.start_time) AS register_deadline,
  e.capacity,
  (SELECT COUNT(*)::int FROM event_registrations r WHERE r.event_id=e.id AND r.status='registered') AS registered_count,
  GREATEST(e.capacity - (SELECT COUNT(*)::int FROM event_registrations r WHERE r.event_id=e.id AND r.status='registered'), 0) AS available_slots,
  (e.capacity <= (SELECT COUNT(*) FROM event_registrations r WHERE r.event_id=e.id AND r.status='registered')) AS is_full,
  CASE WHEN e.status='cancelled' THEN 'cancelled' WHEN NOW() < e.start_time THEN 'upcoming'
       WHEN NOW() <= e.end_time THEN 'ongoing' ELSE 'ended' END AS status,
  (SELECT EXISTS(SELECT 1 FROM event_registrations r WHERE r.event_id=e.id AND r.user_id=$1 AND r.status='registered')) AS my_registered,
  (SELECT r.status FROM event_registrations r WHERE r.event_id=e.id AND r.user_id=$1 LIMIT 1) AS my_registration_status,
  e.cancelled_at, e.cancel_reason`;

function validateEvent(body) {
  const name = typeof body?.name === 'string' ? body.name.trim() : '';
  const location = typeof body?.location === 'string' ? body.location.trim() : '';
  const description = typeof body?.description === 'string' ? body.description.trim() : '';
  const start = new Date(body?.start_at);
  const end = new Date(body?.end_at);
  const deadline = body?.register_deadline ? new Date(body.register_deadline) : start;
  const capacity = Number(body?.capacity);
  if (!name || !location || !Number.isFinite(start.getTime()) || !Number.isFinite(end.getTime()) ||
      !Number.isFinite(deadline.getTime()) || !Number.isInteger(capacity) || capacity < 1 || end <= start || deadline > start) {
    return { error: 'Vui lòng kiểm tra tên, địa điểm, thời gian, hạn đăng ký và sức chứa.' };
  }
  return { value: { name, description, location, start, end, deadline, capacity } };
}

async function getEvent(pool, id, userId) {
  const result = await pool.query(`SELECT ${EVENT_FIELDS} FROM events e WHERE e.id=$2`, [userId, id]);
  return result.rows[0] ?? null;
}

async function notify(pool, userIds, type, eventId, title, content) {
  const ids = [...new Set(userIds.map(Number).filter(Number.isInteger))];
  if (!ids.length) return 0;
  await pool.query(
    `INSERT INTO notifications (user_id,title,content,type,ref_id)
     SELECT x,$2,$3,$4,$5 FROM unnest($1::bigint[]) AS x`,
    [ids, title, content, type, eventId]
  );
  return ids.length;
}

export function createEventsRouter({ pool, authenticate }) {
  const router = Router();
  router.use(authenticate);
  const admin = (req, res, next) => ['owner', 'exec'].includes(req.user?.role)
    ? next() : fail(res, 403, 'FORBIDDEN', 'Chỉ Ban điều hành mới được quản lý sự kiện');
  const member = (req, res, next) => req.user?.role === 'member'
    ? next() : fail(res, 403, 'FORBIDDEN', 'Chỉ thành viên mới đăng ký sự kiện');

  router.get('/events', asyncRoute(async (req, res) => {
    const page = Math.max(1, Number(req.query.page ?? 1));
    const limit = Math.min(100, Math.max(1, Number(req.query.limit ?? 50)));
    if (!Number.isInteger(page) || !Number.isInteger(limit)) return fail(res, 400, 'VALIDATION_ERROR', 'Phân trang không hợp lệ');
    const filters = [];
    const filterValues = [];
    if (req.query.status === 'upcoming') filters.push(`e.status <> 'cancelled' AND e.start_time > NOW()`);
    if (req.query.status === 'ongoing') filters.push(`e.status <> 'cancelled' AND e.start_time <= NOW() AND e.end_time >= NOW()`);
    if (req.query.status === 'ended') filters.push(`(e.status='cancelled' OR e.end_time < NOW())`);
    const q = String(req.query.q ?? '').trim();
    if (q) {
      filterValues.push(`%${q}%`);
      const param = `$${filterValues.length}`;
      filters.push(`(e.title ILIKE ${param} OR e.location ILIKE ${param})`);
    }
    const where = filters.length ? `WHERE ${filters.join(' AND ')}` : '';
    const total = await pool.query(`SELECT COUNT(*)::int AS total FROM events e ${where}`, filterValues);
    const whereForEvents = where.replace(/\$(\d+)/g, (_match, index) => `$${Number(index) + 1}`);
    const values = [Number(req.user.id), ...filterValues, limit, (page - 1) * limit];
    const result = await pool.query(
      `SELECT ${EVENT_FIELDS} FROM events e ${whereForEvents} ORDER BY e.start_time ASC LIMIT $${values.length - 1} OFFSET $${values.length}`,
      values
    );
    res.json({ items: result.rows, page, limit, total: total.rows[0].total });
  }));

  router.get('/events/:id', asyncRoute(async (req, res) => {
    const id = eventId(req.params.id);
    if (!id) return fail(res, 400, 'INVALID_ID', 'Mã sự kiện không hợp lệ');
    const event = await getEvent(pool, id, Number(req.user.id));
    if (!event) return fail(res, 404, 'NOT_FOUND', 'Không tìm thấy sự kiện');
    res.json({ event });
  }));

  router.post('/events', admin, asyncRoute(async (req, res) => {
    const parsed = validateEvent(req.body);
    if (parsed.error) return fail(res, 400, 'VALIDATION_ERROR', parsed.error);
    const v = parsed.value;
    const created = await pool.query(
      `INSERT INTO events (title,description,location,start_time,end_time,register_deadline,capacity,status,created_by)
       VALUES ($1,$2,$3,$4,$5,$6,$7,'upcoming',$8) RETURNING id`,
      [v.name,v.description,v.location,v.start,v.end,v.deadline,v.capacity,Number(req.user.id)]
    );
    const users = await pool.query(`SELECT id FROM users WHERE role='THANH_VIEN' AND status='active'`);
    const n = await notify(pool, users.rows.map(x => x.id), 'event_created', created.rows[0].id, 'Sự kiện mới', v.name);
    res.status(201).json({ event: await getEvent(pool, created.rows[0].id, Number(req.user.id)), notified_count: n });
  }));

  router.put('/events/:id', admin, asyncRoute(async (req, res) => {
    const id = eventId(req.params.id);
    if (!id) return fail(res, 400, 'INVALID_ID', 'Mã sự kiện không hợp lệ');
    const parsed = validateEvent(req.body);
    if (parsed.error) return fail(res, 400, 'VALIDATION_ERROR', parsed.error);
    const v = parsed.value;
    const client = await pool.connect();
    try {
      await client.query('BEGIN');
      const old = await client.query(`SELECT status FROM events WHERE id=$1 FOR UPDATE`, [id]);
      if (!old.rowCount) { await client.query('ROLLBACK'); return fail(res, 404, 'NOT_FOUND', 'Không tìm thấy sự kiện'); }
      if (old.rows[0].status === 'cancelled' || new Date(req.body.start_at) < new Date()) {
        await client.query('ROLLBACK'); return fail(res, 409, 'EVENT_NOT_EDITABLE', 'Sự kiện đã bắt đầu hoặc đã hủy, không thể sửa');
      }
      const count = await client.query(`SELECT COUNT(*)::int AS n FROM event_registrations WHERE event_id=$1 AND status='registered'`, [id]);
      if (v.capacity < count.rows[0].n) { await client.query('ROLLBACK'); return fail(res, 409, 'CAPACITY_TOO_SMALL', `Sức chứa không được nhỏ hơn ${count.rows[0].n} người đã đăng ký`); }
      await client.query(
        `UPDATE events SET title=$2,description=$3,location=$4,start_time=$5,end_time=$6,register_deadline=$7,capacity=$8 WHERE id=$1`,
        [id,v.name,v.description,v.location,v.start,v.end,v.deadline,v.capacity]
      );
      const recipients = await client.query(`SELECT user_id AS id FROM event_registrations WHERE event_id=$1 AND status='registered'`, [id]);
      const n = await notify(client, recipients.rows.map(x => x.id), 'event_updated', id, 'Sự kiện đã cập nhật', v.name);
      await client.query('COMMIT');
      res.json({ event: await getEvent(pool, id, Number(req.user.id)), notified_count: n });
    } catch (error) { await client.query('ROLLBACK').catch(() => {}); throw error; }
    finally { client.release(); }
  }));

  router.post('/events/:id/cancel', admin, asyncRoute(async (req, res) => {
    const id = eventId(req.params.id);
    if (!id) return fail(res, 400, 'INVALID_ID', 'Mã sự kiện không hợp lệ');
    const client = await pool.connect();
    try {
      await client.query('BEGIN');
      const event = await client.query(`SELECT title,status,start_time FROM events WHERE id=$1 FOR UPDATE`, [id]);
      if (!event.rowCount) { await client.query('ROLLBACK'); return fail(res, 404, 'NOT_FOUND', 'Không tìm thấy sự kiện'); }
      if (event.rows[0].status === 'cancelled' || new Date(event.rows[0].start_time) <= new Date()) {
        await client.query('ROLLBACK'); return fail(res, 409, 'EVENT_NOT_CANCELLABLE', 'Chỉ hủy được sự kiện trước giờ bắt đầu');
      }
      await client.query(`UPDATE events SET status='cancelled',cancelled_at=NOW(),cancel_reason=$2 WHERE id=$1`, [id,String(req.body?.reason ?? '').trim() || null]);
      const recipients = await client.query(`SELECT user_id AS id FROM event_registrations WHERE event_id=$1 AND status='registered'`, [id]);
      const n = await notify(client, recipients.rows.map(x => x.id), 'event_cancelled', id, 'Sự kiện đã hủy', event.rows[0].title);
      await client.query('COMMIT');
      res.json({ event: await getEvent(pool, id, Number(req.user.id)), notified_count: n });
    } catch (error) { await client.query('ROLLBACK').catch(() => {}); throw error; }
    finally { client.release(); }
  }));

  router.post('/events/:id/registrations', member, asyncRoute(async (req, res) => {
    const id = eventId(req.params.id);
    if (!id) return fail(res, 400, 'INVALID_ID', 'Mã sự kiện không hợp lệ');
    const client = await pool.connect();
    try {
      await client.query('BEGIN');
      const event = await client.query(`SELECT id,status,start_time,register_deadline,capacity FROM events WHERE id=$1 FOR UPDATE`, [id]);
      if (!event.rowCount) { await client.query('ROLLBACK'); return fail(res, 404, 'NOT_FOUND', 'Không tìm thấy sự kiện'); }
      const e = event.rows[0];
      if (e.status === 'cancelled' || new Date(e.start_time) <= new Date()) { await client.query('ROLLBACK'); return fail(res, 409, 'REGISTRATION_CLOSED', 'Sự kiện đã bắt đầu hoặc đã hủy'); }
      if (new Date(e.register_deadline) < new Date()) { await client.query('ROLLBACK'); return fail(res, 409, 'REGISTRATION_CLOSED', 'Đã hết hạn đăng ký'); }
      const prior = await client.query(`SELECT status FROM event_registrations WHERE event_id=$1 AND user_id=$2 FOR UPDATE`, [id,Number(req.user.id)]);
      if (prior.rows[0]?.status === 'registered') { await client.query('ROLLBACK'); return fail(res, 409, 'ALREADY_REGISTERED', 'Bạn đã đăng ký sự kiện này'); }
      const count = await client.query(`SELECT COUNT(*)::int AS n FROM event_registrations WHERE event_id=$1 AND status='registered'`, [id]);
      if (count.rows[0].n >= e.capacity) { await client.query('ROLLBACK'); return fail(res, 409, 'EVENT_FULL', 'Sự kiện đã hết chỗ'); }
      const registration = await client.query(
        `INSERT INTO event_registrations (event_id,user_id,status,registered_at,checked_in_at,cancelled_at)
         VALUES ($1,$2,'registered',NOW(),NULL,NULL)
         ON CONFLICT (event_id,user_id) DO UPDATE SET status='registered',registered_at=NOW(),checked_in_at=NULL,cancelled_at=NULL RETURNING id,event_id,user_id,status,registered_at`,
        [id,Number(req.user.id)]
      );
      await client.query('COMMIT');
      res.status(201).json({ registration: { event_id:id,member_id:Number(req.user.id),status:'registered',registered_at:registration.rows[0].registered_at,cancelled_at:null }, event: await getEvent(pool,id,Number(req.user.id)) });
    } catch (error) { await client.query('ROLLBACK').catch(() => {}); throw error; }
    finally { client.release(); }
  }));

  router.delete('/events/:id/registrations/me', member, asyncRoute(async (req, res) => {
    const id = eventId(req.params.id);
    if (!id) return fail(res, 400, 'INVALID_ID', 'Mã sự kiện không hợp lệ');
    const event = await pool.query(`SELECT start_time,status FROM events WHERE id=$1`, [id]);
    if (!event.rowCount) return fail(res, 404, 'NOT_FOUND', 'Không tìm thấy sự kiện');
    if (event.rows[0].status === 'cancelled' || new Date(event.rows[0].start_time) <= new Date()) return fail(res, 409, 'UNREGISTER_CLOSED', 'Chỉ hủy đăng ký được trước giờ bắt đầu');
    const changed = await pool.query(`UPDATE event_registrations SET status='cancelled',cancelled_at=NOW() WHERE event_id=$1 AND user_id=$2 AND status='registered'`, [id,Number(req.user.id)]);
    if (!changed.rowCount) return fail(res, 404, 'NOT_REGISTERED', 'Bạn chưa đăng ký sự kiện này');
    res.json({ event: await getEvent(pool,id,Number(req.user.id)) });
  }));

  router.get('/events/:id/registrations', admin, asyncRoute(async (req, res) => {
    const id = eventId(req.params.id);
    if (!id) return fail(res, 400, 'INVALID_ID', 'Mã sự kiện không hợp lệ');
    const event = await pool.query(
      `SELECT e.id,e.title AS name,e.capacity,COUNT(r.id)::int AS registered_count,GREATEST(e.capacity-COUNT(r.id)::int,0) AS available_slots,(e.capacity<=COUNT(r.id)) AS is_full
       FROM events e LEFT JOIN event_registrations r ON r.event_id=e.id AND r.status='registered' WHERE e.id=$1 GROUP BY e.id`,[id]);
    if (!event.rowCount) return fail(res, 404, 'NOT_FOUND', 'Không tìm thấy sự kiện');
    const page = Math.max(1,Number(req.query.page ?? 1)); const limit = Math.min(200,Math.max(1,Number(req.query.limit ?? 50)));
    const items = await pool.query(
      `SELECT r.user_id AS member_id,u.full_name,COALESCE(u.mssv,'') AS student_id,u.email,r.status,r.registered_at,r.cancelled_at
       FROM event_registrations r JOIN users u ON u.id=r.user_id WHERE r.event_id=$1 AND r.status='registered'
       ORDER BY r.registered_at DESC LIMIT $2 OFFSET $3`,[id,limit,(page-1)*limit]);
    const total = event.rows[0].registered_count;
    res.json({ event:event.rows[0],items:items.rows,page,limit,total });
  }));

  router.get('/notifications', asyncRoute(async (req, res) => {
    const limit = Math.min(100, Math.max(1, Number(req.query.limit ?? 50)));
    const rows = await pool.query(
      `SELECT n.id, n.type,
              CASE WHEN n.type LIKE 'event_%' THEN n.ref_id ELSE NULL END AS event_id,
              n.title, n.content AS body, n.created_at,
              NULL::timestamptz AS read_at, n.is_read,
              COALESCE(u.full_name, 'Ban chủ nhiệm') AS sender_name
       FROM notifications n
       LEFT JOIN users u ON u.id = n.created_by
       WHERE n.user_id = $1
       ORDER BY n.created_at DESC, n.id DESC
       LIMIT $2`,
      [Number(req.user.id), limit]
    );
    const unread = await pool.query(
      `SELECT COUNT(*)::int AS count FROM notifications WHERE user_id = $1 AND NOT is_read`,
      [Number(req.user.id)]
    );
    res.json({ items: rows.rows, unread_count: unread.rows[0].count, page: 1, limit, total: rows.rows.length });
  }));

  router.post('/notifications', admin, asyncRoute(async (req, res) => {
    const title = typeof req.body?.title === 'string' ? req.body.title.trim() : '';
    const content = typeof req.body?.content === 'string' ? req.body.content.trim() : '';
    const push = true;
    const rawDeptId = req.body?.department_id;
    const deptId = rawDeptId != null && rawDeptId !== '' ? Number(rawDeptId) : null;
    if (!title || !content) return fail(res, 400, 'VALIDATION_ERROR', 'Vui lòng nhập tiêu đề và nội dung thông báo.');
    if (deptId !== null && (!Number.isInteger(deptId) || deptId <= 0)) {
      return fail(res, 400, 'VALIDATION_ERROR', 'Ban nhận thông báo không hợp lệ.');
    }

    let userRows;
    if (deptId !== null) {
      userRows = await pool.query(
        `SELECT DISTINCT u.id
         FROM users u
         JOIN department_members dm ON dm.user_id = u.id
         WHERE dm.department_id = $1 AND u.status = 'active'`,
        [deptId]
      );
    } else {
      userRows = await pool.query(`SELECT id FROM users WHERE status = 'active'`);
    }
    const userIds = userRows.rows.map((r) => Number(r.id));
    if (!userIds.length) {
      return fail(res, 400, 'NO_RECIPIENTS', 'Không có thành viên đang hoạt động trong nhóm nhận này.');
    }

    const type = push ? 'announcement_push' : 'announcement';
    const createdBy = Number(req.user.id);
    const inserted = await pool.query(
      `INSERT INTO notifications (user_id, title, content, created_by, type, ref_id)
       SELECT x, $2, $3, $4, $5, $6 FROM unnest($1::bigint[]) AS x
       RETURNING created_at`,
      [userIds, title, content, createdBy, type, deptId]
    );
    res.status(201).json({
      data: {
        title,
        content,
        push,
        department_id: deptId,
        recipient_count: userIds.length,
        created_at: inserted.rows[0]?.created_at ?? new Date().toISOString()
      }
    });
  }));

  router.get('/notifications/sent', admin, asyncRoute(async (req, res) => {
    const limit = Math.min(100, Math.max(1, Number(req.query.limit ?? 50)));
    const rows = await pool.query(
      `SELECT MIN(n.id)::int AS id,
              n.title,
              n.content AS body,
              n.type,
              (n.type = 'announcement_push') AS push,
              n.ref_id AS department_id,
              COALESCE(d.name, 'Toàn câu lạc bộ') AS recipient_label,
              COALESCE(u.full_name, 'Ban chủ nhiệm') AS sender_name,
              COUNT(*)::int AS recipient_count,
              MAX(n.created_at) AS created_at
       FROM notifications n
       LEFT JOIN users u ON u.id = n.created_by
       LEFT JOIN departments d ON d.id = n.ref_id
       WHERE n.type IN ('announcement', 'announcement_push')
       GROUP BY n.title, n.content, n.type, n.ref_id, d.name, u.full_name, date_trunc('second', n.created_at)
       ORDER BY MAX(n.created_at) DESC
       LIMIT $1`,
      [limit]
    );
    res.json({ items: rows.rows });
  }));

  router.post('/notifications/read-all', asyncRoute(async (req, res) => {
    await pool.query(`UPDATE notifications SET is_read = TRUE WHERE user_id = $1 AND NOT is_read`, [Number(req.user.id)]);
    res.json({ ok: true });
  }));

  router.post('/notifications/:id/read', asyncRoute(async (req, res) => {
    const id = eventId(req.params.id);
    if (!id) return fail(res, 400, 'VALIDATION_ERROR', 'Mã thông báo không hợp lệ');
    await pool.query(`UPDATE notifications SET is_read = TRUE WHERE id = $1 AND user_id = $2`, [id, Number(req.user.id)]);
    res.json({ ok: true });
  }));

  return router;
}
