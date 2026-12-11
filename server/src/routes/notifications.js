const express = require('express');
const { auth } = require('../middleware/auth');
const { HttpError } = require('../errors');
const svc = require('../services/notifications');

const router = express.Router();
const wrap = (fn) => (req, res, next) => Promise.resolve(fn(req, res, next)).catch(next);

router.use(auth);   // thông báo của chính người đang đăng nhập

router.get('/', wrap(async (req, res) => res.json(await svc.list(req.user.id, req.query))));
router.post('/read-all', wrap(async (req, res) => res.json(await svc.markAllRead(req.user.id))));
router.post('/:id/read', wrap(async (req, res) => {
  const id = Number(req.params.id);
  if (!Number.isInteger(id) || id < 1) throw new HttpError(400, 'INVALID_ID', 'Mã thông báo không hợp lệ');
  res.json(await svc.markRead(req.user.id, id));
}));

module.exports = router;
