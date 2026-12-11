import 'dotenv/config';
import express from 'express';
import jwt from 'jsonwebtoken';
import pg from 'pg';
import nodemailer from 'nodemailer';
import path from 'node:path';
import { fileURLToPath } from 'node:url';
import { createAuthMiddleware, createAuthRouter, requireActiveMember, requireRole } from './auth.js';
import { createMembersRouter } from './members.js';
import { createLeaveRequestsRouter } from './leave-requests.js';
import { createAttendanceRouter } from './attendance.js';
import { createEventsRouter } from './events.js';

const { Pool } = pg;
const app = express();
const databaseUrl = process.env.DATABASE_URL;
const jwtSecret = process.env.JWT_SECRET;
const here = path.dirname(fileURLToPath(import.meta.url));
const uploadDir = path.resolve(process.env.UPLOAD_DIR || path.join(here, '..', 'uploads'));

if (!databaseUrl) throw new Error('DATABASE_URL must be configured with a PostgreSQL connection string');
if (!jwtSecret) throw new Error('JWT_SECRET must be configured');
const pool = new Pool({ connectionString: databaseUrl });
app.locals.verifyToken = (token) => jwt.verify(token, jwtSecret);
const smtpConfigured = process.env.SMTP_HOST && process.env.MAIL_FROM;
const mailer = smtpConfigured ? nodemailer.createTransport({
  host: process.env.SMTP_HOST,
  port: Number(process.env.SMTP_PORT || 587),
  secure: process.env.SMTP_SECURE === 'true',
  auth: process.env.SMTP_USER ? { user: process.env.SMTP_USER, pass: process.env.SMTP_PASSWORD } : undefined
}) : null;
if (!mailer) console.warn('SMTP is not configured; password-reset emails are disabled');
app.use(express.json());
app.use('/uploads', express.static(uploadDir, { fallthrough: false, immutable: true, maxAge: '1y' }));
app.get('/', (req, res) => res.type('html').send(`<!doctype html>
<html lang="vi"><meta charset="utf-8"><meta name="viewport" content="width=device-width, initial-scale=1">
<title>Blow Nexus API</title>
<body style="font:16px system-ui;max-width:720px;margin:48px auto;padding:0 20px;color:#202124">
  <h1>Blow Nexus API đang chạy</h1>
  <p>API thành viên T3 đã sẵn sàng.</p>
  <ul>
    <li><a href="/health">Kiểm tra trạng thái API</a></li>
    <li><code>GET /api/v1/members</code> — danh sách, tìm kiếm và lọc thành viên</li>
    <li><code>GET /api/v1/members/:id</code> — chi tiết thành viên</li>
  </ul>
  <p>Các endpoint thành viên yêu cầu Bearer token có quyền quản trị.</p>
</body></html>`));
app.get('/health', (req, res) => res.json({ data: { status: 'ok' } }));
const authenticate = createAuthMiddleware({ pool, jwtSecret });
app.use('/api/v1', createAuthRouter({ pool, jwtSecret, mailer, uploadDir, publicUrl: process.env.PUBLIC_URL }));
app.use('/api/v1', createLeaveRequestsRouter({
  pool,
  authenticate,
  requireAdmin: requireRole('owner', 'exec'),
  requireActiveMember
}));
app.get('/api/v1/departments', authenticate, requireActiveMember, async (req, res, next) => {
  try {
    const result = await pool.query(
      `SELECT d.id, d.name, d.description,
              COUNT(dm.user_id)::int AS member_count
       FROM departments d
       LEFT JOIN department_members dm ON dm.department_id = d.id
       GROUP BY d.id
       ORDER BY d.name ASC, d.id ASC`
    );
    res.json({ data: result.rows });
  } catch (err) {
    next(err);
  }
});
app.use('/api/v1/members', createMembersRouter({
  pool,
  authenticate,
  requireAdmin: requireRole('owner', 'exec')
}));
// Chặn thành viên chưa duyệt (pending) hoặc đã vô hiệu hóa gọi nhóm API sự kiện, điểm danh, thông báo, thống kê.
app.use(['/api/v1/events', '/api/v1/attendance', '/api/v1/notifications', '/api/v1/stats'], authenticate, requireActiveMember);
app.use('/api/v1', createEventsRouter({ pool, authenticate }));
app.use('/api/v1', createAttendanceRouter({ pool, authenticate }));
app.use((error, req, res, next) => {
  console.error(error);
  res.status(500).json({ error: { code: 'INTERNAL_ERROR', message: 'Đã xảy ra lỗi máy chủ' } });
});

const port = Number(process.env.PORT ?? 3000);
const server = app.listen(port, () => console.log(`Blow Nexus API listening on :${port}`));

async function shutdown() {
  server.close(async () => {
    await pool.end();
    process.exit(0);
  });
}
process.on('SIGINT', shutdown);
process.on('SIGTERM', shutdown);
