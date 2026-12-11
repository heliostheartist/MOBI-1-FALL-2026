const pool = require('../config/db');
const { HttpError } = require('../errors');
const { validateEvent } = require('../validation/event');
const notifier = require('./notifier');
const push = require('./push');

// Trạng thái luôn tính bằng giờ UTC của DB, nên app và server không bao giờ lệch nhau.
const STATUS_SQL = `CASE
  WHEN e.cancelled_at IS NOT NULL THEN 'cancelled'
  WHEN UTC_TIMESTAMP() < e.start_at THEN 'upcoming'
  WHEN UTC_TIMESTAMP() <= e.end_at THEN 'ongoing'
  ELSE 'ended' END`;

// "Đã kết thúc" gồm cả sự kiện đã hủy (giống tab của app).
const FILTERS = {
  upcoming: 'e.cancelled_at IS NULL AND UTC_TIMESTAMP() < e.start_at',
  ongoing: 'e.cancelled_at IS NULL AND UTC_TIMESTAMP() >= e.start_at AND UTC_TIMESTAMP() <= e.end_at',
  ended: '(e.cancelled_at IS NOT NULL OR UTC_TIMESTAMP() > e.end_at)',
};
const ORDER = { upcoming: 'e.start_at ASC', ongoing: 'e.start_at ASC', ended: 'e.start_at DESC' };

const SELECT = `SELECT e.*, ${STATUS_SQL} AS status,
  (SELECT COUNT(*) FROM registrations r WHERE r.event_id = e.id AND r.status = 'registered') AS registered_count,
  (SELECT r.status FROM registrations r WHERE r.event_id = e.id AND r.member_id = ? LIMIT 1) AS my_registration_status
  FROM events e`;

function format(row) {
  const registered = Number(row.registered_count);
  const isFull = registered >= row.capacity;
  return {
    id: row.id,
    name: row.name,
    description: row.description ?? '',
    location: row.location,
    start_at: row.start_at,
    end_at: row.end_at,
    register_deadline: row.register_deadline,
    capacity: row.capacity,
    registered_count: registered,
    available_slots: Math.max(0, row.capacity - registered),
    is_full: isFull,
    status: row.status,                                  // upcoming | ongoing | ended | cancelled
    is_registration_open: row.status === 'upcoming' && !isFull && Date.now() <= row.register_deadline.getTime(),
    my_registration_status: row.my_registration_status ?? null,   // null | registered | cancelled
    my_registered: row.my_registration_status === 'registered',
    cancelled_at: row.cancelled_at,
    cancel_reason: row.cancel_reason,
    created_at: row.created_at,
    updated_at: row.updated_at,
  };
}

const safe = (p) => p.catch((e) => console.error('[notify] lỗi:', e.message));
const fail = (errors) => { throw new HttpError(400, 'VALIDATION_ERROR', 'Dữ liệu không hợp lệ', errors); };

async function getEvent(id, userId) {
  const [rows] = await pool.query(`${SELECT} WHERE e.id = ?`, [userId, id]);
  if (!rows.length) throw new HttpError(404, 'EVENT_NOT_FOUND', 'Không tìm thấy sự kiện');
  return format(rows[0]);
}

async function listEvents(query, userId) {
  const errors = {};
  const status = query.status || null;
  if (status && !FILTERS[status]) errors.status = 'Chỉ nhận: upcoming, ongoing, ended';
  const page = query.page === undefined ? 1 : Number(query.page);
  const limit = query.limit === undefined ? 20 : Number(query.limit);
  if (!Number.isInteger(page) || page < 1) errors.page = 'page phải là số nguyên >= 1';
  if (!Number.isInteger(limit) || limit < 1 || limit > 50) errors.limit = 'limit từ 1 đến 50';
  if (Object.keys(errors).length) fail(errors);

  const where = [];
  const wp = [];
  if (status) where.push(FILTERS[status]);
  const q = typeof query.q === 'string' ? query.q.trim() : '';
  if (q) { where.push('e.name LIKE ?'); wp.push(`%${q.replace(/[%_\\]/g, '\\$&')}%`); }
  const whereSql = where.length ? `WHERE ${where.join(' AND ')}` : '';
  const order = status ? ORDER[status] : 'e.start_at DESC';

  const [[{ total }]] = await pool.query(`SELECT COUNT(*) AS total FROM events e ${whereSql}`, wp);
  const [rows] = await pool.query(
    `${SELECT} ${whereSql} ORDER BY ${order}, e.id ASC LIMIT ? OFFSET ?`,
    [userId, ...wp, limit, (page - 1) * limit],
  );
  return { items: rows.map(format), page, limit, total };
}

async function createEvent(body, actor) {
  const { data, errors } = validateEvent(body);
  if (Object.keys(errors).length) fail(errors);

  const conn = await pool.getConnection();
  let id;
  let notified = 0;
  try {
    await conn.query('SET TRANSACTION ISOLATION LEVEL READ COMMITTED');
    await conn.beginTransaction();
    const [r] = await conn.query(
      `INSERT INTO events (name, description, location, start_at, end_at, register_deadline, capacity,
                           created_by, created_at, updated_at)
       VALUES (?, ?, ?, ?, ?, ?, ?, ?, UTC_TIMESTAMP(), UTC_TIMESTAMP())`,
      [data.name, data.description, data.location, data.start_at, data.end_at,
       data.register_deadline, data.capacity, actor.id],
    );
    id = r.insertId;
    notified = await notifier.notifyCreated(conn, { id, ...data });   // V5: báo toàn CLB
    await conn.commit();
  } catch (e) {
    await conn.rollback();
    throw e;
  } finally {
    conn.release();
  }
  return { event: await getEvent(id, actor.id), notified_count: notified };
}

const pick = (ev) => ({
  name: ev.name, description: ev.description ?? '', location: ev.location,
  start_at: ev.start_at, end_at: ev.end_at, register_deadline: ev.register_deadline, capacity: ev.capacity,
});

async function updateEvent(id, body, actor) {
  const conn = await pool.getConnection();
  let recipients = [];
  const changes = [];
  try {
    await conn.query('SET TRANSACTION ISOLATION LEVEL READ COMMITTED');
    await conn.beginTransaction();
    // Khóa dòng sự kiện: V3 (đăng ký) cũng phải SELECT ... FOR UPDATE dòng này để không lệch sức chứa.
    const [rows] = await conn.query(`SELECT e.*, ${STATUS_SQL} AS status FROM events e WHERE e.id = ? FOR UPDATE`, [id]);
    if (!rows.length) throw new HttpError(404, 'EVENT_NOT_FOUND', 'Không tìm thấy sự kiện');
    const ev = rows[0];
    if (ev.status === 'cancelled') throw new HttpError(409, 'EVENT_CANCELLED', 'Sự kiện đã bị hủy, không thể sửa');
    if (ev.status === 'ended') throw new HttpError(409, 'EVENT_ENDED', 'Sự kiện đã kết thúc, không thể sửa');

    const { data, errors } = validateEvent(body, { existing: pick(ev) });
    const startChanged = !errors.start_at && +data.start_at !== +ev.start_at;
    if (startChanged) {
      if (ev.status === 'ongoing') errors.start_at = 'Sự kiện đang diễn ra, không đổi được giờ bắt đầu';
      else if (data.start_at <= new Date()) errors.start_at = 'Thời gian bắt đầu phải ở tương lai';
    }
    if (Object.keys(errors).length) fail(errors);

    const [[{ c }]] = await conn.query(
      `SELECT COUNT(*) AS c FROM registrations WHERE event_id = ? AND status = 'registered'`, [id]);
    if (data.capacity < c) {
      throw new HttpError(409, 'CAPACITY_BELOW_REGISTERED',
        `Sức chứa không được nhỏ hơn số người đã đăng ký (${c})`,
        { capacity: `Tối thiểu ${c}` });
    }

    if (data.name !== ev.name) changes.push('name');
    if (data.location !== ev.location) changes.push('location');
    if (+data.start_at !== +ev.start_at) changes.push('start_at');
    if (+data.end_at !== +ev.end_at) changes.push('end_at');

    await conn.query(
      `UPDATE events SET name=?, description=?, location=?, start_at=?, end_at=?, register_deadline=?,
                         capacity=?, updated_at=UTC_TIMESTAMP() WHERE id=?`,
      [data.name, data.description, data.location, data.start_at, data.end_at,
       data.register_deadline, data.capacity, id]);

    if (changes.length) {
      const [regs] = await conn.query(
        `SELECT member_id FROM registrations WHERE event_id = ? AND status = 'registered'`, [id]);
      recipients = regs.map((r) => r.member_id);
      // V5: chỉ báo người ĐANG đăng ký (đã hủy đăng ký thì không báo)
      await notifier.notifyUpdated(conn, { id, ...data }, changes, recipients);
    }
    await conn.commit();
  } catch (e) {
    await conn.rollback();
    throw e;
  } finally {
    conn.release();
  }
  const event = await getEvent(id, actor.id);
  if (recipients.length) {
    safe(push.send(recipients, { title: `Sự kiện "${event.name}" có thay đổi`, body: changes.join(', '), eventId: id }));
  }
  return { event, notified_count: recipients.length };
}

async function cancelEvent(id, body, actor) {
  const reason = body && typeof body.reason === 'string' ? body.reason.trim() : '';
  if (reason.length > 500) fail({ reason: 'Lý do tối đa 500 ký tự' });

  const conn = await pool.getConnection();
  let recipients = [];
  try {
    await conn.query('SET TRANSACTION ISOLATION LEVEL READ COMMITTED');
    await conn.beginTransaction();
    const [rows] = await conn.query(`SELECT e.*, ${STATUS_SQL} AS status FROM events e WHERE e.id = ? FOR UPDATE`, [id]);
    if (!rows.length) throw new HttpError(404, 'EVENT_NOT_FOUND', 'Không tìm thấy sự kiện');
    const st = rows[0].status;
    if (st === 'cancelled') throw new HttpError(409, 'EVENT_CANCELLED', 'Sự kiện đã bị hủy trước đó');
    if (st === 'ended') throw new HttpError(409, 'EVENT_ENDED', 'Sự kiện đã kết thúc, không thể hủy');

    await conn.query(
      `UPDATE events SET cancelled_at = UTC_TIMESTAMP(), cancel_reason = ?, cancelled_by = ?,
                         updated_at = UTC_TIMESTAMP() WHERE id = ?`,
      [reason || null, actor.id, id]);
    // Giữ nguyên bảng registrations (lịch sử tham gia), chỉ lấy danh sách người cần báo.
    const [regs] = await conn.query(
      `SELECT member_id FROM registrations WHERE event_id = ? AND status = 'registered'`, [id]);
    recipients = regs.map((r) => r.member_id);
    // V5: báo người đang đăng ký, kèm lý do
    await notifier.notifyCancelled(conn, rows[0], reason, recipients);
    await conn.commit();
  } catch (e) {
    await conn.rollback();
    throw e;
  } finally {
    conn.release();
  }
  const event = await getEvent(id, actor.id);
  if (recipients.length) {
    safe(push.send(recipients, { title: `Sự kiện "${event.name}" đã bị hủy`, body: reason, eventId: id }));
  }
  return { event, notified_count: recipients.length };
}

module.exports = { STATUS_SQL, listEvents, getEvent, createEvent, updateEvent, cancelEvent };
