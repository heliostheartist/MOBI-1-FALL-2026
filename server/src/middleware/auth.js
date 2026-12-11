const jwt = require('jsonwebtoken');
const { HttpError } = require('../errors');

const ROLES = ['BDH', 'MEMBER'];

/**
 * Đọc JWT từ header "Authorization: Bearer <token>".
 * Giả định token do module đăng nhập ký, có: sub = id người dùng, role = 'BDH' | 'MEMBER'.
 * Nếu module đăng nhập dùng tên claim khác, chỉ cần sửa 2 dòng đánh dấu bên dưới.
 */
function auth(req, _res, next) {
  const h = req.headers.authorization || '';
  const token = h.startsWith('Bearer ') ? h.slice(7) : null;
  if (!token) return next(new HttpError(401, 'UNAUTHORIZED', 'Chưa đăng nhập'));
  try {
    const p = jwt.verify(token, process.env.JWT_SECRET);
    const id = Number(p.sub);                 // <-- claim id người dùng
    const role = String(p.role || '');        // <-- claim vai trò
    if (!Number.isInteger(id) || !ROLES.includes(role)) {
      return next(new HttpError(401, 'INVALID_TOKEN', 'Phiên đăng nhập không hợp lệ'));
    }
    req.user = { id, role };
    next();
  } catch {
    next(new HttpError(401, 'INVALID_TOKEN', 'Phiên đăng nhập không hợp lệ hoặc đã hết hạn'));
  }
}

const requireRole = (allowed, message = 'Bạn không có quyền thực hiện thao tác này') => (req, _res, next) =>
  allowed.includes(req.user.role) ? next() : next(new HttpError(403, 'FORBIDDEN', message));

module.exports = { auth, requireRole };
