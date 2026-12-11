// Chạy: npm run db:init && npm start (cửa sổ khác) && npm run smoke
// Dùng dữ liệu mẫu trong sql/seed.sql (sự kiện #1..#6, user 1 = BĐH, 2..5 = thành viên).
require('dotenv').config();
const jwt = require('jsonwebtoken');
const mysql = require('mysql2/promise');

const BASE = process.env.API_URL || `http://localhost:${process.env.PORT || 3000}`;
const tok = (sub, role) => jwt.sign({ sub, role }, process.env.JWT_SECRET, { expiresIn: '1h' });
const ADMIN = tok(1, 'BDH');
const MEMBER = tok(2, 'MEMBER');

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
const inHours = (h) => new Date(Date.now() + h * 3600e3).toISOString();
const names = (r) => (r.json?.items || []).map((e) => e.name);

(async () => {
  console.log('Xác thực & phân quyền');
  let r = await call('GET', '/health');
  check('health 200', r.status === 200);
  r = await call('GET', '/api/events');
  check('không token -> 401', r.status === 401 && r.json.error.code === 'UNAUTHORIZED');
  r = await call('GET', '/api/events', { token: 'abc.def.ghi' });
  check('token sai -> 401', r.status === 401);
  const good = { name: 'Sự kiện test', location: 'Phòng 1', start_at: inHours(48), end_at: inHours(50), capacity: 10 };
  r = await call('POST', '/api/events', { token: MEMBER, body: good });
  check('thành viên tạo -> 403', r.status === 403 && r.json.error.code === 'FORBIDDEN');
  r = await call('PUT', '/api/events/1', { token: MEMBER, body: { name: 'x' } });
  check('thành viên sửa -> 403', r.status === 403);
  r = await call('POST', '/api/events/1/cancel', { token: MEMBER, body: {} });
  check('thành viên hủy sự kiện -> 403', r.status === 403);

  console.log('Tạo sự kiện (UC21)');
  r = await call('POST', '/api/events', { token: ADMIN, body: {} });
  check('body rỗng -> 400 + lỗi từng ô', r.status === 400 && r.json.error.fields.name && r.json.error.fields.location
    && r.json.error.fields.start_at && r.json.error.fields.end_at && r.json.error.fields.capacity, JSON.stringify(r.json));
  r = await call('POST', '/api/events', { token: ADMIN, body: { ...good, end_at: inHours(47) } });
  check('kết thúc trước bắt đầu -> 400 end_at', r.status === 400 && !!r.json.error.fields.end_at);
  r = await call('POST', '/api/events', { token: ADMIN, body: { ...good, start_at: inHours(-2), end_at: inHours(1) } });
  check('bắt đầu ở quá khứ -> 400 start_at', r.status === 400 && !!r.json.error.fields.start_at);
  r = await call('POST', '/api/events', { token: ADMIN, body: { ...good, capacity: 0 } });
  check('sức chứa 0 -> 400', r.status === 400 && !!r.json.error.fields.capacity);
  r = await call('POST', '/api/events', { token: ADMIN, body: { ...good, start_at: '2026-12-20 14:00' } });
  check('ngày không có múi giờ -> 400', r.status === 400 && !!r.json.error.fields.start_at);
  r = await call('POST', '/api/events', { token: ADMIN, body: { ...good, register_deadline: inHours(49) } });
  check('hạn đăng ký sau giờ bắt đầu -> 400', r.status === 400 && !!r.json.error.fields.register_deadline);
  const bad = await fetch(BASE + '/api/events', { method: 'POST',
    headers: { 'Content-Type': 'application/json', Authorization: `Bearer ${ADMIN}` }, body: '{oops' });
  check('JSON hỏng -> 400', bad.status === 400);

  r = await call('POST', '/api/events', { token: ADMIN, body: { ...good, register_deadline: inHours(40) } });
  const created = r.json?.event;
  check('tạo hợp lệ -> 201', r.status === 201 && created?.id > 6, JSON.stringify(r.json));
  check('mặc định upcoming, 0 người, còn mở đăng ký', created?.status === 'upcoming' && created.registered_count === 0
    && created.available_slots === 10 && created.is_registration_open === true);
  check(`tạo nhanh (${r.ms} ms, mục tiêu < 500 ms)`, r.ms < 500);
  r = await call('POST', '/api/events', { token: ADMIN, body: { ...good, name: 'Không hạn', description: '  mô tả  ' } });
  check('bỏ trống hạn đăng ký = giờ bắt đầu', r.json?.event?.register_deadline === r.json?.event?.start_at
    && r.json.event.description === 'mô tả');
  const noDeadlineId = r.json?.event?.id;

  console.log('Danh sách (UC24)');
  const up = await call('GET', '/api/events?status=upcoming', { token: MEMBER });
  const on = await call('GET', '/api/events?status=ongoing', { token: MEMBER });
  const en = await call('GET', '/api/events?status=ended', { token: MEMBER });
  check('sắp diễn ra có sự kiện vừa tạo', names(up).includes('Sự kiện test') && names(up).includes('Workshop Kotlin cơ bản'));
  check('sắp diễn ra xếp theo giờ bắt đầu tăng dần',
    up.json.items.every((e, i, a) => i === 0 || new Date(a[i - 1].start_at) <= new Date(e.start_at)));
  check('đang diễn ra = Họp CLB', JSON.stringify(names(on)) === JSON.stringify(['Họp CLB tháng 12']), JSON.stringify(names(on)));
  check('đã kết thúc gồm cả sự kiện đã hủy', names(en).includes('Buổi chia sẻ Git & GitHub') && names(en).includes('Hackathon mini'));
  check('đã kết thúc xếp mới nhất trước',
    en.json.items.every((e, i, a) => i === 0 || new Date(a[i - 1].start_at) >= new Date(e.start_at)));
  const all = [...up.json.items, ...on.json.items, ...en.json.items].map((e) => e.id);
  const total = (await call('GET', '/api/events?limit=50', { token: MEMBER })).json.total;
  check('3 tab không trùng nhau và đủ tất cả', new Set(all).size === all.length && all.length === total, `${all.length}/${total}`);
  check('trạng thái đúng từng tab', up.json.items.every((e) => e.status === 'upcoming')
    && on.json.items.every((e) => e.status === 'ongoing') && en.json.items.every((e) => ['ended', 'cancelled'].includes(e.status)));
  r = await call('GET', '/api/events?q=kotlin', { token: MEMBER });
  check('tìm theo tên (không phân biệt hoa thường)', names(r).length === 1 && names(r)[0] === 'Workshop Kotlin cơ bản');
  r = await call('GET', '/api/events?q=%25', { token: MEMBER });
  check('ký tự % trong tìm kiếm không khớp mọi thứ', r.json.total === 0);
  r = await call('GET', '/api/events?limit=2&page=2', { token: MEMBER });
  check('phân trang', r.status === 200 && r.json.items.length === 2 && r.json.page === 2 && r.json.total >= 8);
  r = await call('GET', '/api/events?status=abc', { token: MEMBER });
  check('status lạ -> 400', r.status === 400 && !!r.json.error.fields.status);
  r = await call('GET', '/api/events?limit=999', { token: MEMBER });
  check('limit quá lớn -> 400', r.status === 400);

  console.log('Chi tiết (UC25)');
  r = await call('GET', '/api/events/1', { token: MEMBER });
  check('thành viên 2 thấy mình đã đăng ký #1', r.status === 200 && r.json.event.my_registered === true
    && r.json.event.my_registration_status === 'registered' && r.json.event.registered_count === 1);
  r = await call('GET', '/api/events/1', { token: tok(3, 'MEMBER') });
  check('thành viên 3 chưa đăng ký #1', r.json.event.my_registered === false && r.json.event.my_registration_status === null);
  r = await call('GET', '/api/events/4', { token: tok(5, 'MEMBER') });
  check('#4 đã đầy: is_full, hết chỗ, đóng đăng ký', r.json.event.is_full === true && r.json.event.available_slots === 0
    && r.json.event.is_registration_open === false);
  r = await call('GET', '/api/events/3', { token: MEMBER });
  check('#3 đang diễn ra: đóng đăng ký', r.json.event.status === 'ongoing' && r.json.event.is_registration_open === false);
  r = await call('GET', '/api/events/999999', { token: MEMBER });
  check('không tồn tại -> 404', r.status === 404 && r.json.error.code === 'EVENT_NOT_FOUND');
  r = await call('GET', '/api/events/abc', { token: MEMBER });
  check('id không hợp lệ -> 400', r.status === 400);

  console.log('Sửa sự kiện (UC22)');
  r = await call('PUT', '/api/events/1', { token: ADMIN, body: { location: 'Hội trường B' } });
  check('sửa một phần: đổi địa điểm, báo 1 người đã đăng ký',
    r.status === 200 && r.json.event.location === 'Hội trường B' && r.json.notified_count === 1
    && r.json.event.name === 'Hội thảo AI trong Android', JSON.stringify(r.json));
  r = await call('PUT', '/api/events/1', { token: ADMIN, body: { description: 'Mô tả mới' } });
  check('chỉ đổi mô tả -> không báo ai', r.status === 200 && r.json.notified_count === 0);
  r = await call('PUT', '/api/events/4', { token: ADMIN, body: { capacity: 2 } });
  check('sức chứa < số đã đăng ký -> 409', r.status === 409 && r.json.error.code === 'CAPACITY_BELOW_REGISTERED', JSON.stringify(r.json));
  r = await call('PUT', '/api/events/4', { token: ADMIN, body: { capacity: 3 } });
  check('sức chứa = số đã đăng ký -> được', r.status === 200);
  r = await call('PUT', '/api/events/1', { token: ADMIN, body: { start_at: inHours(-5) } });
  check('dời giờ bắt đầu về quá khứ -> 400', r.status === 400 && !!r.json.error.fields.start_at);
  r = await call('PUT', '/api/events/1', { token: ADMIN, body: { end_at: inHours(1) } });
  check('kết thúc trước bắt đầu -> 400', r.status === 400 && !!r.json.error.fields.end_at);
  r = await call('PUT', '/api/events/3', { token: ADMIN, body: { start_at: inHours(5), end_at: inHours(7) } });
  check('đang diễn ra: không đổi giờ bắt đầu', r.status === 400 && !!r.json.error.fields.start_at);
  r = await call('PUT', '/api/events/3', { token: ADMIN, body: { end_at: inHours(3) } });
  check('đang diễn ra: kéo dài giờ kết thúc được', r.status === 200);
  r = await call('PUT', '/api/events/5', { token: ADMIN, body: { name: 'x' } });
  check('đã kết thúc -> 409', r.status === 409 && r.json.error.code === 'EVENT_ENDED');
  r = await call('PUT', '/api/events/6', { token: ADMIN, body: { name: 'x' } });
  check('đã hủy -> 409', r.status === 409 && r.json.error.code === 'EVENT_CANCELLED');
  r = await call('PUT', '/api/events/999999', { token: ADMIN, body: { name: 'x' } });
  check('sửa sự kiện không tồn tại -> 404', r.status === 404);
  r = await call('PUT', `/api/events/${noDeadlineId}`, { token: ADMIN, body: { start_at: inHours(72), end_at: inHours(74) } });
  check('dời giờ: hạn mặc định đi theo giờ bắt đầu mới', r.status === 200 && r.json.event.register_deadline === r.json.event.start_at, JSON.stringify(r.json));

  console.log('Hủy sự kiện (UC23)');
  const db = await mysql.createConnection({ host: process.env.DB_HOST || '127.0.0.1', port: Number(process.env.DB_PORT || 3306),
    user: process.env.DB_USER, password: process.env.DB_PASSWORD, database: process.env.DB_NAME || 'clb' });
  await db.query(`INSERT INTO registrations (event_id, member_id, status, registered_at) VALUES
    (?, 2, 'registered', UTC_TIMESTAMP()), (?, 3, 'registered', UTC_TIMESTAMP()), (?, 4, 'cancelled', UTC_TIMESTAMP())`,
    [created.id, created.id, created.id]);
  r = await call('POST', `/api/events/${created.id}/cancel`, { token: ADMIN, body: { reason: 'Trùng lịch thi' } });
  check('hủy: status cancelled + lý do, báo 2 người (bỏ qua người đã tự hủy)',
    r.status === 200 && r.json.event.status === 'cancelled' && r.json.event.cancel_reason === 'Trùng lịch thi'
    && r.json.notified_count === 2, JSON.stringify(r.json));
  const [[{ n }]] = await db.query('SELECT COUNT(*) n FROM registrations WHERE event_id = ?', [created.id]);
  check('giữ nguyên lịch sử đăng ký sau khi hủy sự kiện', n === 3);
  await db.end();
  r = await call('GET', '/api/events?status=ended', { token: MEMBER });
  check('sự kiện đã hủy chuyển sang tab đã kết thúc', names(r).includes('Sự kiện test'));
  r = await call('GET', '/api/events?status=upcoming', { token: MEMBER });
  check('và biến mất khỏi tab sắp diễn ra', !names(r).includes('Sự kiện test'));
  r = await call('POST', `/api/events/${created.id}/cancel`, { token: ADMIN, body: {} });
  check('hủy lần 2 -> 409', r.status === 409 && r.json.error.code === 'EVENT_CANCELLED');
  r = await call('PUT', `/api/events/${created.id}`, { token: ADMIN, body: { name: 'sửa sau khi hủy' } });
  check('sửa sau khi hủy -> 409', r.status === 409);
  r = await call('POST', '/api/events/5/cancel', { token: ADMIN, body: {} });
  check('hủy sự kiện đã kết thúc -> 409', r.status === 409 && r.json.error.code === 'EVENT_ENDED');
  r = await call('POST', '/api/events/999999/cancel', { token: ADMIN, body: {} });
  check('hủy sự kiện không tồn tại -> 404', r.status === 404);
  r = await call('GET', '/api/khong-co', { token: ADMIN });
  check('đường dẫn lạ -> 404 JSON', r.status === 404 && r.json.error.code === 'NOT_FOUND');

  console.log(`\n${pass} đạt, ${failed} lỗi`);
  process.exit(failed ? 1 : 0);
})().catch((e) => { console.error(e); process.exit(1); });
