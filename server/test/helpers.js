require('dotenv').config();
const jwt = require('jsonwebtoken');
const mysql = require('mysql2/promise');

const BASE = process.env.API_URL || `http://localhost:${process.env.PORT || 3000}`;
const tok = (sub, role) => jwt.sign({ sub, role }, process.env.JWT_SECRET, { expiresIn: '1h' });
const ADMIN = tok(1, 'BDH');
const member = (id) => tok(id, 'MEMBER');
const inHours = (h) => new Date(Date.now() + h * 3600e3).toISOString();

let pass = 0, failed = 0;
function check(name, cond, extra = '') {
  if (cond) { pass++; console.log(`  ok   ${name}`); }
  else { failed++; console.log(`  FAIL ${name} ${extra}`); }
}
async function call(method, path, { token, body } = {}) {
  const t0 = Date.now();
  const res = await fetch(BASE + path, {
    method,
    headers: { 'Content-Type': 'application/json', ...(token ? { Authorization: `Bearer ${token}` } : {}) },
    body: body === undefined ? undefined : JSON.stringify(body),
  });
  const json = await res.json().catch(() => null);
  return { status: res.status, json, ms: Date.now() - t0 };
}
const db = () => mysql.createConnection({
  host: process.env.DB_HOST || '127.0.0.1', port: Number(process.env.DB_PORT || 3306),
  user: process.env.DB_USER, password: process.env.DB_PASSWORD, database: process.env.DB_NAME || 'clb',
});
async function newEvent(overrides = {}) {
  const r = await call('POST', '/api/events', { token: ADMIN, body: {
    name: 'Sự kiện thử', description: 'mô tả', location: 'Phòng 1',
    start_at: inHours(48), end_at: inHours(50), capacity: 5, ...overrides } });
  if (r.status !== 201) throw new Error('Không tạo được sự kiện thử: ' + JSON.stringify(r.json));
  return r.json.event;
}
function finish() {
  console.log(`\n${pass} đạt, ${failed} lỗi`);
  process.exit(failed ? 1 : 0);
}
module.exports = { call, tok, ADMIN, member, inHours, check, db, newEvent, finish };
