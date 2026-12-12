import { Router } from 'express';
import bcrypt from 'bcryptjs';

const asyncRoute = (handler) => (req, res, next) => Promise.resolve(handler(req, res, next)).catch(next);
const error = (res, status, code, message) => res.status(status).json({ error: { code, message } });

export function createClubRouter({ pool, authenticate, requireOwner }) {
  const router = Router();

  router.post('/transfer-ownership', authenticate, requireOwner, asyncRoute(async (req, res) => {
    const successorId = Number(req.body?.new_owner_id);
    const currentPassword = req.body?.password;
    if (!Number.isSafeInteger(successorId) || successorId <= 0 || typeof currentPassword !== 'string' || !currentPassword) {
      return error(res, 400, 'VALIDATION_ERROR', 'Vui lòng chọn người kế nhiệm và nhập mật khẩu hiện tại');
    }

    const client = await pool.connect();
    try {
      await client.query('BEGIN');
      const current = await client.query(
        'SELECT id, full_name, password_hash, role, status FROM public.users WHERE id = $1 FOR UPDATE',
        [req.user.id]
      );
      if (!current.rowCount || current.rows[0].role !== 'CHU_NHIEM' || current.rows[0].status !== 'active') {
        await client.query('ROLLBACK');
        return error(res, 403, 'FORBIDDEN', 'Chỉ Chủ nhiệm hiện tại đang hoạt động mới được chuyển giao');
      }
      if (!current.rows[0].password_hash || !(await bcrypt.compare(currentPassword, current.rows[0].password_hash))) {
        await client.query('ROLLBACK');
        return error(res, 401, 'INVALID_CREDENTIALS', 'Mật khẩu hiện tại không đúng');
      }
      if (successorId === Number(req.user.id)) {
        await client.query('ROLLBACK');
        return error(res, 400, 'INVALID_SUCCESSOR', 'Người kế nhiệm phải là tài khoản khác');
      }

      const successor = await client.query(
        'SELECT id, full_name, role, status FROM public.users WHERE id = $1 FOR UPDATE',
        [successorId]
      );
      if (!successor.rowCount || successor.rows[0].status !== 'active' || !['BDH', 'THANH_VIEN'].includes(successor.rows[0].role)) {
        await client.query('ROLLBACK');
        return error(res, 400, 'INVALID_SUCCESSOR', 'Người kế nhiệm phải là thành viên đang hoạt động');
      }

      await client.query(
        `UPDATE public.users
         SET role = CASE WHEN id = $1 THEN 'BDH' ELSE 'CHU_NHIEM' END,
             token_version = token_version + 1, updated_at = now()
         WHERE id = ANY($2::bigint[])`,
        [req.user.id, [req.user.id, successorId]]
      );
      const history = await client.query(
        `INSERT INTO public.club_ownership_transfers (previous_owner_id, new_owner_id)
         VALUES ($1, $2) RETURNING id, transferred_at`,
        [req.user.id, successorId]
      );
      await client.query('COMMIT');
      return res.json({ data: {
        previous_owner: { id: current.rows[0].id, full_name: current.rows[0].full_name, role: 'exec' },
        new_owner: { id: successor.rows[0].id, full_name: successor.rows[0].full_name, role: 'owner' },
        transferred_at: history.rows[0].transferred_at
      } });
    } catch (err) {
      await client.query('ROLLBACK').catch(() => {});
      throw err;
    } finally {
      client.release();
    }
  }));

  return router;
}
