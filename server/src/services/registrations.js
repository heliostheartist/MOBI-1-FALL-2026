const pool = require('../config/db');
const { HttpError } = require('../errors');
const { STATUS_SQL, getEvent } = require('./events');

async function withTx(fn) {
  const conn = await pool.getConnection();
  try {
    // READ COMMITTED: mỗi câu lệnh thấy dữ liệu mới nhất đã commit (sau khi chờ khóa vẫn đếm đúng số chỗ)
    await conn.query('SET TRANSACTION ISOLATION LEVEL READ COMMITTED');
    await conn.beginTransaction();
    const out = await fn(conn);
    await conn.commit();
    return out;
  } catch (e) {
    await conn.rollback();
    if (e.errno === 1452) throw new HttpError(401, 'UNKNOWN_USER', 'Tài khoản không tồn tại');
    if (e.errno === 1062) throw new HttpError(409, 'ALREADY_REGISTERED', 'Bạn đã đăng ký sự kiện này');   // lưới an toàn của UNIQUE(event_id, member_id)
    throw e;
  } finally {
    conn.release();
  }
}

// Khóa dòng sự kiện: mọi đăng ký / hủy đăng ký / sửa / hủy sự kiện của CÙNG một sự kiện xếp hàng nhau,
// nên không thể vượt sức chứa dù nhiều người bấm cùng lúc.
async function lockEvent(conn, id) {
  const [rows] = await conn.query(
    `SELECT e.*, ${STATUS_SQL} AS status, (UTC_TIMESTAMP() > e.register_deadline) AS deadline_passed
       FROM events e WHERE e.id = ? FOR UPDATE`, [id]);
  if (!rows.length) throw new HttpError(404, 'EVENT_NOT_FOUND', 'Không tìm thấy sự kiện');
  return rows[0];
}

const shape = (r) => ({
  event_id: r.event_id, member_id: r.member_id, status: r.status,
  registered_at: r.registered_at, cancelled_at: r.cancelled_at,
});

/** UC26 — thành viên đăng ký tham gia. */
async function register(eventId, user) {
  await withTx(async (conn) => {
    const ev = await lockEvent(conn, eventId);   // PHẢI là câu lệnh đầu tiên: xếp hàng các lần đăng ký cùng sự kiện
    const [us] = await conn.query('SELECT is_active FROM users WHERE id = ?', [user.id]);
    if (us[0] && Number(us[0].is_active) === 0) throw new HttpError(403, 'ACCOUNT_LOCKED', 'Tài khoản đã bị khóa');
    if (ev.status === 'cancelled') throw new HttpError(409, 'EVENT_CANCELLED', 'Sự kiện đã bị hủy, không thể đăng ký');
    if (ev.status !== 'upcoming') {
      throw new HttpError(409, 'REGISTRATION_CLOSED', 'Sự kiện đã bắt đầu hoặc đã kết thúc, không thể đăng ký');
    }
    if (Number(ev.deadline_passed) === 1) throw new HttpError(409, 'REGISTRATION_CLOSED', 'Đã hết hạn đăng ký');

    const [ex] = await conn.query('SELECT * FROM registrations WHERE event_id = ? AND member_id = ?', [eventId, user.id]);
    if (ex[0] && ex[0].status === 'registered') {
      throw new HttpError(409, 'ALREADY_REGISTERED', 'Bạn đã đăng ký sự kiện này');
    }
    const [[{ c }]] = await conn.query(
      "SELECT COUNT(*) AS c FROM registrations WHERE event_id = ? AND status = 'registered'", [eventId]);
    if (c >= ev.capacity) {
      throw new HttpError(409, 'EVENT_FULL', `Sự kiện đã hết chỗ (${c}/${ev.capacity})`);
    }
    if (ex[0]) {   // đăng ký lại sau khi đã hủy: dùng lại dòng cũ (không tạo dòng trùng)
      await conn.query(
        "UPDATE registrations SET status = 'registered', registered_at = UTC_TIMESTAMP(), cancelled_at = NULL WHERE id = ?",
        [ex[0].id]);
    } else {
      await conn.query(
        "INSERT INTO registrations (event_id, member_id, status, registered_at) VALUES (?, ?, 'registered', UTC_TIMESTAMP())",
        [eventId, user.id]);
    }
  });
  const [rows] = await pool.query('SELECT * FROM registrations WHERE event_id = ? AND member_id = ?', [eventId, user.id]);
  return { registration: shape(rows[0]), event: await getEvent(eventId, user.id) };
}

/** UC27 — hủy đăng ký của chính mình, chỉ trước giờ bắt đầu. */
async function unregister(eventId, user) {
  await withTx(async (conn) => {
    const ev = await lockEvent(conn, eventId);
    const [ex] = await conn.query('SELECT * FROM registrations WHERE event_id = ? AND member_id = ?', [eventId, user.id]);
    if (!ex[0] || ex[0].status !== 'registered') {
      throw new HttpError(404, 'NOT_REGISTERED', 'Bạn chưa đăng ký sự kiện này');
    }
    if (ev.status === 'cancelled') throw new HttpError(409, 'EVENT_CANCELLED', 'Sự kiện đã bị hủy');
    if (ev.status !== 'upcoming') {
      throw new HttpError(409, 'CANNOT_UNREGISTER', 'Sự kiện đã bắt đầu, không thể hủy đăng ký');
    }
    await conn.query(
      "UPDATE registrations SET status = 'cancelled', cancelled_at = UTC_TIMESTAMP() WHERE id = ?", [ex[0].id]);
  });
  return { event: await getEvent(eventId, user.id) };
}

/** UC28 — Ban điều hành xem danh sách đăng ký của một sự kiện. */
async function listRegistrations(eventId, query, user) {
  const ev = await getEvent(eventId, user.id);   // 404 nếu không có
  const errors = {};
  const status = query.status || 'registered';
  if (!['registered', 'cancelled', 'all'].includes(status)) errors.status = 'Chỉ nhận: registered, cancelled, all';
  const page = query.page === undefined ? 1 : Number(query.page);
  const limit = query.limit === undefined ? 50 : Number(query.limit);
  if (!Number.isInteger(page) || page < 1) errors.page = 'page phải là số nguyên >= 1';
  if (!Number.isInteger(limit) || limit < 1 || limit > 200) errors.limit = 'limit từ 1 đến 200';
  if (Object.keys(errors).length) throw new HttpError(400, 'VALIDATION_ERROR', 'Dữ liệu không hợp lệ', errors);

  const where = status === 'all' ? '' : 'AND r.status = ?';
  const wp = status === 'all' ? [] : [status];
  const [[{ total }]] = await pool.query(
    `SELECT COUNT(*) AS total FROM registrations r WHERE r.event_id = ? ${where}`, [eventId, ...wp]);
  const [rows] = await pool.query(
    `SELECT r.member_id, r.status, r.registered_at, r.cancelled_at, u.full_name, u.student_id, u.email
       FROM registrations r JOIN users u ON u.id = r.member_id
      WHERE r.event_id = ? ${where}
      ORDER BY r.registered_at ASC, r.id ASC LIMIT ? OFFSET ?`,
    [eventId, ...wp, limit, (page - 1) * limit]);
  return {
    event: { id: ev.id, name: ev.name, capacity: ev.capacity, registered_count: ev.registered_count,
             available_slots: ev.available_slots, is_full: ev.is_full },
    items: rows, page, limit, total,
  };
}

module.exports = { register, unregister, listRegistrations };
