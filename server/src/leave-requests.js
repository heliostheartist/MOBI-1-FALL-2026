import { Router } from 'express';

const asyncRoute = (handler) => (req, res, next) => Promise.resolve(handler(req, res, next)).catch(next);
const positiveId = (value) => /^\d+$/.test(String(value)) && Number(value) > 0 ? Number(value) : null;

export function createLeaveRequestsRouter({ pool, authenticate, requireAdmin, requireActiveMember }) {
  if (!pool || !authenticate || !requireAdmin || !requireActiveMember) {
    throw new Error('createLeaveRequestsRouter requires pool and auth middleware');
  }
  const router = Router();

  router.get('/me/leave-request', authenticate, requireActiveMember, asyncRoute(async (req, res) => {
    const result = await pool.query(
      `SELECT id, user_id, reason, status, submitted_at, decided_at, decision_note
       FROM public.member_leave_requests
       WHERE user_id = $1
       ORDER BY submitted_at DESC, id DESC
       LIMIT 1`,
      [req.user.id]
    );
    res.json({ data: result.rows[0] ?? null });
  }));

  router.post('/me/leave-request', authenticate, requireActiveMember, asyncRoute(async (req, res) => {
    const reason = typeof req.body?.reason === 'string' ? req.body.reason.trim() : '';
    if (reason.length < 10 || reason.length > 2000) {
      return res.status(400).json({
        error: { code: 'VALIDATION_ERROR', message: 'Lý do xin rời CLB phải từ 10 đến 2000 ký tự' }
      });
    }
    try {
      const result = await pool.query(
        `INSERT INTO public.member_leave_requests (user_id, reason)
         VALUES ($1, $2)
         RETURNING id, user_id, reason, status, submitted_at, decided_at, decision_note`,
        [req.user.id, reason]
      );
      return res.status(201).json({ data: result.rows[0] });
    } catch (err) {
      if (err?.code === '23505' && String(err.constraint ?? '').includes('one_pending')) {
        return res.status(409).json({
          error: { code: 'LEAVE_REQUEST_PENDING', message: 'Bạn đã có đơn xin rời CLB đang chờ duyệt' }
        });
      }
      throw err;
    }
  }));

  router.get('/members/leave-requests', authenticate, requireAdmin, asyncRoute(async (req, res) => {
    const status = typeof req.query.status === 'string' ? req.query.status : 'pending';
    if (!['pending', 'approved', 'rejected', 'all'].includes(status)) {
      return res.status(400).json({ error: { code: 'VALIDATION_ERROR', message: 'status không hợp lệ' } });
    }
    const result = await pool.query(
      `SELECT lr.id, lr.user_id, lr.reason, lr.status, lr.submitted_at, lr.decided_at,
              u.full_name, u.mssv AS student_id, u.email, u.status AS member_status,
              COALESCE(string_agg(DISTINCT d.name, ', ' ORDER BY d.name), 'Chưa phân ban') AS department_names
       FROM public.member_leave_requests lr
       JOIN public.users u ON u.id = lr.user_id
       LEFT JOIN public.department_members dm ON dm.user_id = u.id
       LEFT JOIN public.departments d ON d.id = dm.department_id
       WHERE ($1 = 'all' OR lr.status = $1)
       GROUP BY lr.id, u.id
       ORDER BY CASE WHEN lr.status = 'pending' THEN 0 ELSE 1 END, lr.submitted_at DESC, lr.id DESC
       LIMIT 100`,
      [status]
    );
    res.json({ data: result.rows });
  }));

  router.post('/members/leave-requests/:id/approve', authenticate, requireAdmin, asyncRoute(async (req, res) => {
    const id = positiveId(req.params.id);
    if (!id) return res.status(400).json({ error: { code: 'VALIDATION_ERROR', message: 'Mã đơn không hợp lệ' } });
    const client = await pool.connect();
    try {
      await client.query('BEGIN');
      const request = await client.query(
        `SELECT id, user_id, reason, status, submitted_at
         FROM public.member_leave_requests
         WHERE id = $1
         FOR UPDATE`,
        [id]
      );
      const row = request.rows[0];
      if (!row) {
        await client.query('ROLLBACK');
        return res.status(404).json({ error: { code: 'NOT_FOUND', message: 'Không tìm thấy đơn xin rời CLB' } });
      }
      if (row.status !== 'pending') {
        await client.query('ROLLBACK');
        return res.status(409).json({ error: { code: 'LEAVE_REQUEST_PROCESSED', message: 'Đơn này đã được xử lý' } });
      }
      const member = await client.query(
        `SELECT u.full_name, u.mssv AS student_id,
                COALESCE(string_agg(DISTINCT d.name, ', ' ORDER BY d.name), 'Chưa phân ban') AS department_names
         FROM public.users u
         LEFT JOIN public.department_members dm ON dm.user_id = u.id
         LEFT JOIN public.departments d ON d.id = dm.department_id
         WHERE u.id = $1
         GROUP BY u.id`,
        [row.user_id]
      );
      const decision = await client.query(
        `UPDATE public.member_leave_requests
         SET status = 'approved', decided_at = now(), decided_by = $2
         WHERE id = $1
         RETURNING decided_at`,
        [id, req.user.id]
      );
      await client.query(
        `UPDATE public.users
         SET status = 'left', status_reason = 'Đơn xin rời CLB đã được duyệt',
             token_version = token_version + 1, updated_at = now()
         WHERE id = $1`,
        [row.user_id]
      );
      await client.query('COMMIT');
      return res.json({
        data: {
          ...row,
          ...member.rows[0],
          status: 'approved',
          member_status: 'left',
          decided_at: decision.rows[0].decided_at
        }
      });
    } catch (err) {
      await client.query('ROLLBACK').catch(() => {});
      throw err;
    } finally {
      client.release();
    }
  }));

  return router;
}
