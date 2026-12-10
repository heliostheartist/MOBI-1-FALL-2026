import 'dotenv/config';
import express from 'express';
import jwt from 'jsonwebtoken';
import pg from 'pg';
import { createMembersRouter } from './members.js';

const { Pool } = pg;
const app = express();
const databaseUrl = process.env.DATABASE_URL;
const jwtSecret = process.env.JWT_SECRET;

if (!databaseUrl) throw new Error('DATABASE_URL must be configured with a PostgreSQL connection string');
if (!jwtSecret) throw new Error('JWT_SECRET must be configured');
const pool = new Pool({ connectionString: databaseUrl });
app.locals.verifyToken = (token) => jwt.verify(token, jwtSecret);
app.use(express.json());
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
app.use('/api/v1/members', createMembersRouter({ pool }));
app.use((error, req, res, next) => {
  console.error(error);
  res.status(500).json({ error: { code: 'INTERNAL_ERROR', message: 'Đã xảy ra lỗi máy chủ' } });
});

const port = Number(process.env.PORT ?? 3000);
app.listen(port, () => console.log(`Blow Nexus API listening on :${port}`));
