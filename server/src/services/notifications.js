const pool = require('../config/db');
const { HttpError } = require('../errors');

const shape = (r) => ({
  id: r.id, type: r.type, event_id: r.event_id, title: r.title, body: r.body,
  created_at: r.created_at, read_at: r.read_at, is_read: r.read_at !== null,
});

async function list(userId, query) {
  const unreadOnly = query.unread === 'true' || query.unread === '1';
  const page = query.page === undefined ? 1 : Number(query.page);
  const limit = query.limit === undefined ? 20 : Number(query.limit);
  const errors = {};
  if (!Number.isInteger(page) || page < 1) errors.page = 'page phải là số nguyên >= 1';
  if (!Number.isInteger(limit) || limit < 1 || limit > 50) errors.limit = 'limit từ 1 đến 50';
  if (Object.keys(errors).length) throw new HttpError(400, 'VALIDATION_ERROR', 'Dữ liệu không hợp lệ', errors);

  const where = `WHERE user_id = ? ${unreadOnly ? 'AND read_at IS NULL' : ''}`;
  const [[{ total }]] = await pool.query(`SELECT COUNT(*) AS total FROM notifications ${where}`, [userId]);
  const [[{ unread }]] = await pool.query(
    'SELECT COUNT(*) AS unread FROM notifications WHERE user_id = ? AND read_at IS NULL', [userId]);
  const [rows] = await pool.query(
    `SELECT * FROM notifications ${where} ORDER BY created_at DESC, id DESC LIMIT ? OFFSET ?`,
    [userId, limit, (page - 1) * limit]);
  return { items: rows.map(shape), unread_count: unread, page, limit, total };
}

async function markRead(userId, id) {
  const [r] = await pool.query(
    'UPDATE notifications SET read_at = COALESCE(read_at, UTC_TIMESTAMP()) WHERE id = ? AND user_id = ?', [id, userId]);
  if (r.affectedRows === 0) throw new HttpError(404, 'NOTIFICATION_NOT_FOUND', 'Không tìm thấy thông báo');
  return { ok: true };
}

async function markAllRead(userId) {
  const [r] = await pool.query(
    'UPDATE notifications SET read_at = UTC_TIMESTAMP() WHERE user_id = ? AND read_at IS NULL', [userId]);
  return { ok: true, updated: r.affectedRows };
}

module.exports = { list, markRead, markAllRead };
