const express = require('express');
const { auth, requireRole } = require('../middleware/auth');
const { HttpError } = require('../errors');
const svc = require('../services/events');
const regs = require('../services/registrations');

const router = express.Router();
const wrap = (fn) => (req, res, next) => Promise.resolve(fn(req, res, next)).catch(next);
const BDH = requireRole(['BDH'], 'Chỉ Ban điều hành mới có quyền này');
const MEMBER = requireRole(['MEMBER'], 'Chỉ thành viên mới đăng ký / hủy đăng ký được');

function idParam(req) {
  const id = Number(req.params.id);
  if (!Number.isInteger(id) || id < 1) throw new HttpError(400, 'INVALID_ID', 'Mã sự kiện không hợp lệ');
  return id;
}

router.use(auth);

// UC24: danh sách (?status=upcoming|ongoing|ended&q=&page=&limit=)  — mọi người dùng
router.get('/', wrap(async (req, res) => res.json(await svc.listEvents(req.query, req.user.id))));

// UC25: chi tiết (kèm trạng thái đăng ký của chính mình) — mọi người dùng
router.get('/:id', wrap(async (req, res) =>
  res.json({ event: await svc.getEvent(idParam(req), req.user.id) })));

// UC21: tạo — chỉ BĐH (tự báo toàn CLB)
router.post('/', BDH, wrap(async (req, res) =>
  res.status(201).json(await svc.createEvent(req.body, req.user))));

// UC22: sửa — chỉ BĐH
router.put('/:id', BDH, wrap(async (req, res) =>
  res.json(await svc.updateEvent(idParam(req), req.body, req.user))));

// UC23: hủy — chỉ BĐH
router.post('/:id/cancel', BDH, wrap(async (req, res) =>
  res.json(await svc.cancelEvent(idParam(req), req.body, req.user))));

// UC26: đăng ký tham gia — chỉ thành viên
router.post('/:id/registrations', MEMBER, wrap(async (req, res) =>
  res.status(201).json(await regs.register(idParam(req), req.user))));

// UC27: hủy đăng ký của mình (trước giờ bắt đầu) — chỉ thành viên
router.delete('/:id/registrations/me', MEMBER, wrap(async (req, res) =>
  res.json(await regs.unregister(idParam(req), req.user))));

// UC28: danh sách đăng ký của sự kiện — chỉ BĐH
router.get('/:id/registrations', BDH, wrap(async (req, res) =>
  res.json(await regs.listRegistrations(idParam(req), req.query, req.user))));

module.exports = router;
