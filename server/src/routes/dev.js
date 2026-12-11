// CHỈ DÙNG KHI PHÁT TRIỂN (DEV_LOGIN=true): cấp token cho user có sẵn để app chạy thử khi chưa nối module đăng nhập.
const express = require('express');
const jwt = require('jsonwebtoken');
const pool = require('../config/db');
const { HttpError } = require('../errors');

const router = express.Router();
router.post('/login', async (req, res, next) => {
  try {
    const id = Number(req.body && req.body.user_id);
    if (!Number.isInteger(id) || id < 1) throw new HttpError(400, 'VALIDATION_ERROR', 'Thiếu user_id', { user_id: 'Bắt buộc' });
    const [rows] = await pool.query('SELECT id, full_name, role, is_active FROM users WHERE id = ?', [id]);
    if (!rows.length) throw new HttpError(404, 'USER_NOT_FOUND', 'Không có người dùng này');
    const u = rows[0];
    const token = jwt.sign({ sub: u.id, role: u.role }, process.env.JWT_SECRET, { expiresIn: '7d' });
    res.json({ token, user: { id: u.id, full_name: u.full_name, role: u.role } });
  } catch (e) { next(e); }
});
module.exports = router;
