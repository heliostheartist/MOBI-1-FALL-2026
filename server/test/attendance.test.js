import assert from 'node:assert/strict';
import { after, before, beforeEach, test } from 'node:test';
import express from 'express';
import jwt from 'jsonwebtoken';
import { createServer } from 'node:http';
import { createAuthMiddleware } from '../src/auth.js';
import { createAttendanceRouter } from '../src/attendance.js';

const secret = 'attendance-route-tests-secret-that-is-long-enough';

class FakePool {
  constructor() {
    this.events = new Map([[10, { id: 10, title: 'Test event', capacity: 60, is_cancelled: false, start_time: new Date() }]]);
    this.users = new Map([
      [1, { id: 1, role: 'BDH', status: 'active', token_version: 0 }],
      [7, { id: 7, role: 'THANH_VIEN', status: 'active', token_version: 0 }],
      [8, { id: 8, role: 'THANH_VIEN', status: 'active', token_version: 0 }],
      [9, { id: 9, role: 'THANH_VIEN', status: 'active', token_version: 0 }],
      [11, { id: 11, role: 'THANH_VIEN', status: 'locked', token_version: 0 }],
    ]);
    this.registrations = new Map([
      ['10:7', { id: 70, event_id: 10, user_id: 7, checked_in_at: null, check_in_method: null }],
      ['10:9', { id: 90, event_id: 10, user_id: 9, checked_in_at: null, check_in_method: null }],
    ]);
    this.qrTokens = new Map();
    this.nextRegistrationId = 100;
  }

  reset() {
    Object.assign(this, new FakePool());
  }

  async connect() {
    return { query: (sql, values = []) => this.query(sql, values), release() {} };
  }

  async query(sql, values = []) {
    const q = sql.replace(/\s+/g, ' ').trim().toLowerCase();
    if (['begin', 'commit', 'rollback'].includes(q)) return { rows: [], rowCount: 0 };
    if (q.startsWith('select id, role, status, token_version from users')) {
      const user = this.users.get(Number(values[0]));
      return { rows: user ? [{ ...user }] : [], rowCount: user ? 1 : 0 };
    }
    if (q.startsWith('select id, is_cancelled') || q.startsWith('select id, is_cancelled, title')) {
      const event = this.events.get(Number(values[0]));
      return { rows: event ? [{ ...event }] : [], rowCount: event ? 1 : 0 };
    }
    if (q.startsWith('update attendance_qr_tokens')) {
      for (const record of this.qrTokens.values()) {
        if (record.event_id === Number(values[0]) && record.revoked_at == null) record.revoked_at = new Date();
      }
      return { rows: [], rowCount: 0 };
    }
    if (q.startsWith('insert into attendance_qr_tokens')) {
      const [eventId, token, validMinutes, createdBy] = values;
      const expiresAt = new Date(Date.now() + Number(validMinutes) * 60_000);
      this.qrTokens.set(token, { event_id: Number(eventId), expires_at: expiresAt, created_by: Number(createdBy), revoked_at: null });
      return { rows: [{ expires_at: expiresAt }], rowCount: 1 };
    }
    if (q.startsWith('select q.event_id')) {
      const record = this.qrTokens.get(values[0]);
      const event = record && this.events.get(record.event_id);
      const valid = record && record.revoked_at == null && record.expires_at > new Date();
      return { rows: valid && event ? [{ event_id: event.id, title: event.title, is_cancelled: event.is_cancelled }] : [], rowCount: valid && event ? 1 : 0 };
    }
    if (q.startsWith('select id, checked_in_at from event_registrations')) {
      const registration = this.registrations.get(`${Number(values[0])}:${Number(values[1])}`);
      return { rows: registration ? [{ ...registration }] : [], rowCount: registration ? 1 : 0 };
    }
    if (q.startsWith('update event_registrations set checked_in_at')) {
      const registration = [...this.registrations.values()].find(row => row.id === Number(values[0]));
      if (!registration || registration.checked_in_at) return { rows: [], rowCount: 0 };
      registration.checked_in_at = new Date();
      registration.check_in_method = q.includes("'manual'") ? 'manual' : 'qr';
      return { rows: [{ checked_in_at: registration.checked_in_at }], rowCount: 1 };
    }
    if (q.startsWith('select id from events')) {
      const event = this.events.get(Number(values[0]));
      return { rows: event ? [{ id: event.id }] : [], rowCount: event ? 1 : 0 };
    }
    if (q.includes('count(*)::int as registered')) {
      const rows = [...this.registrations.values()].filter(row => row.event_id === Number(values[0]));
      const present = rows.filter(row => row.checked_in_at).length;
      return { rows: [{ registered: rows.length, present, absent: rows.length - present }], rowCount: 1 };
    }
    if (q.includes('from event_registrations r') && q.includes('where r.event_id = $1 and r.checked_in_at is not null')) {
      const rows = [...this.registrations.values()].filter(row => row.event_id === Number(values[0]) && row.checked_in_at)
        .map(row => ({ user_id: row.user_id, full_name: `Thành viên #${row.user_id}`, student_id: String(row.user_id), checked_in_at: row.checked_in_at, method: row.check_in_method ?? 'qr' }));
      return { rows, rowCount: rows.length };
    }
    if (q.includes('from event_registrations r') && q.includes('where r.event_id = $1 and r.checked_in_at is null')) {
      const rows = [...this.registrations.values()].filter(row => row.event_id === Number(values[0]) && !row.checked_in_at)
        .map(row => ({ user_id: row.user_id, full_name: `Thành viên #${row.user_id}`, student_id: String(row.user_id) }));
      return { rows, rowCount: rows.length };
    }
    if (q.startsWith('select count(*)::int as total from event_registrations')) {
      const total = [...this.registrations.values()].filter(row => row.user_id === Number(values[0])).length;
      return { rows: [{ total }], rowCount: 1 };
    }
    if (q.includes('join events e') && q.includes('where r.user_id = $1')) {
      const rows = [...this.registrations.values()].filter(row => row.user_id === Number(values[0])).map(row => ({
        event_id: row.event_id, title: this.events.get(row.event_id)?.title, start_time: this.events.get(row.event_id)?.start_time,
        registered: true, attended: Boolean(row.checked_in_at), checked_in_at: row.checked_in_at,
      }));
      return { rows, rowCount: rows.length };
    }
    if (q.includes('left join event_registrations')) {
      const registrations = [...this.registrations.values()].filter(row => row.event_id === 10);
      const attended = registrations.filter(row => row.checked_in_at).length;
      return { rows: [{ event_id: 10, title: 'Test event', start_time: new Date(), capacity: 60, registered: registrations.length, attended }], rowCount: 1 };
    }
    if (q.includes('group by r.user_id')) {
      const rows = [...this.users.values()].filter(user => [7, 9].includes(user.id)).map(user => {
        const registrations = [...this.registrations.values()].filter(row => row.user_id === user.id);
        const attended = registrations.filter(row => row.checked_in_at).length;
        return { user_id: user.id, full_name: `Thành viên #${user.id}`, student_id: String(user.id), registered: registrations.length, attended };
      });
      return { rows, rowCount: rows.length };
    }
    throw new Error(`FakePool did not handle query: ${q}`);
  }
}

const pool = new FakePool();
const app = express();
app.use(express.json());
const authenticate = createAuthMiddleware({ pool, jwtSecret: secret });
app.use('/api/v1', createAttendanceRouter({ pool, authenticate }));
const server = createServer(app);
let baseUrl;

before(async () => {
  await new Promise(resolve => server.listen(0, '127.0.0.1', resolve));
  baseUrl = `http://127.0.0.1:${server.address().port}/api/v1`;
});
beforeEach(() => pool.reset());
after(async () => new Promise((resolve, reject) => server.close(error => error ? reject(error) : resolve())));

function bearer(userId) {
  return jwt.sign({ sub: String(userId), ver: 0 }, secret, { expiresIn: '5m' });
}

async function request(method, path, userId, body) {
  const headers = { 'content-type': 'application/json' };
  if (userId != null) headers.authorization = `Bearer ${bearer(userId)}`;
  const response = await fetch(`${baseUrl}${path}`, { method, headers, body: body == null ? undefined : JSON.stringify(body) });
  return { status: response.status, body: await response.json() };
}

test('QR check-in succeeds once, duplicate returns 409, and roster counts refresh', async () => {
  const started = performance.now();
  const generated = await request('POST', '/events/10/qr', 1, { valid_minutes: 0.75 });
  assert.equal(generated.status, 201);
  assert.match(generated.body.data.token, /^[a-f0-9]{48}$/);

  const checked = await request('POST', '/attendance', 7, { token: generated.body.data.token });
  assert.equal(checked.status, 201);
  assert.equal(checked.body.data.event_title, 'Test event');
  assert.equal(pool.registrations.get('10:7').check_in_method, 'qr');
  assert.equal((await request('POST', '/attendance', 7, { token: generated.body.data.token })).status, 409);

  const roster = await request('GET', '/events/10/attendance', 1);
  assert.equal(roster.status, 200);
  assert.deepEqual(roster.body.data.summary, { registered: 2, present: 1, absent: 1 });
  assert.ok(performance.now() - started < 10_000, 'mock API round trip should complete within 10 seconds');
});

test('expired and revoked QR tokens are rejected', async () => {
  const expiring = await request('POST', '/events/10/qr', 1, { valid_minutes: 0.001 });
  assert.equal(expiring.status, 201);
  await new Promise(resolve => setTimeout(resolve, 100));
  const expired = await request('POST', '/attendance', 7, { token: expiring.body.data.token });
  assert.equal(expired.status, 400);
  assert.equal(expired.body.error.code, 'QR_EXPIRED');

  const first = await request('POST', '/events/10/qr', 1, { valid_minutes: 1 });
  const second = await request('POST', '/events/10/qr', 1, { valid_minutes: 1 });
  assert.equal((await request('POST', '/attendance', 9, { token: first.body.data.token })).body.error.code, 'QR_EXPIRED');
  assert.equal((await request('POST', '/attendance', 9, { token: second.body.data.token })).status, 201);
});

test('auth, role, registration, and event state are enforced', async () => {
  const noAuth = await request('POST', '/events/10/qr', null, { valid_minutes: 1 });
  assert.equal(noAuth.status, 401);
  assert.equal((await request('POST', '/events/10/qr', 7, { valid_minutes: 1 })).status, 403);

  const qr = await request('POST', '/events/10/qr', 1, { valid_minutes: 1 });
  const notRegistered = await request('POST', '/attendance', 8, { token: qr.body.data.token });
  assert.equal(notRegistered.status, 403);
  assert.equal(notRegistered.body.error.code, 'NOT_REGISTERED');
  assert.equal((await request('POST', '/attendance', 11, { token: qr.body.data.token })).body.error.code, 'ACCOUNT_DISABLED');

  pool.events.get(10).is_cancelled = true;
  const cancelled = await request('POST', '/events/10/qr', 1, { valid_minutes: 1 });
  assert.equal(cancelled.status, 409);
  assert.equal(cancelled.body.error.code, 'EVENT_CANCELLED');
  pool.events.get(10).is_cancelled = false;
});

test('manual attendance, member history, and event/member statistics work', async () => {
  const manual = await request('POST', '/events/10/attendance/manual', 1, { user_id: 7 });
  assert.equal(manual.status, 201);
  assert.equal(manual.body.data.method, 'manual');
  assert.equal((await request('POST', '/events/10/attendance/manual', 1, { user_id: 7 })).status, 409);

  const history = await request('GET', '/me/history?page=1&limit=100', 7);
  assert.equal(history.status, 200);
  assert.equal(history.body.data[0].attended, true);

  const eventStats = await request('GET', '/stats/events?page=1&limit=100', 1);
  assert.equal(eventStats.status, 200);
  assert.equal(eventStats.body.data[0].attended, 1);
  const memberStats = await request('GET', '/stats/members?page=1&limit=100', 1);
  assert.equal(memberStats.status, 200);
  assert.equal(memberStats.body.data.find(row => row.user_id === 7).attendance_rate, 1);
  assert.equal((await request('GET', '/stats/events?from=bad', 1)).status, 400);
});
