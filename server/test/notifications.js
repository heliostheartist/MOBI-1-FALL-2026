// V5: thông báo khi tạo / sửa / hủy sự kiện
const { call, ADMIN, member, inHours, check, db, newEvent, finish } = require('./helpers');

const mine = async (id, q = '') => (await call('GET', `/api/notifications${q}`, { token: member(id) })).json;
const forEvent = (list, eventId, type) => list.items.filter((n) => n.event_id === eventId && (!type || n.type === type));

(async () => {
  const d = await db();
  const [[{ members }]] = await d.query("SELECT COUNT(*) members FROM users WHERE role='MEMBER' AND is_active=1");

  console.log('Tạo sự kiện -> báo toàn CLB');
  const created = await call('POST', '/api/events', { token: ADMIN, body: {
    name: 'Workshop thông báo', location: 'Phòng A.301 · Khu A',
    start_at: '2027-03-06T08:00:00+07:00', end_at: '2027-03-06T11:00:00+07:00', capacity: 30 } });
  const ev = created.json.event;
  check(`notified_count = số thành viên (${members})`, created.status === 201 && created.json.notified_count === members, JSON.stringify(created.json));
  let n = await mine(2);
  const c = forEvent(n, ev.id, 'event_created');
  check('thành viên nhận thông báo "Sự kiện mới"', c.length === 1 && c[0].title === 'Sự kiện mới' && c[0].is_read === false);
  check('nội dung có giờ theo múi giờ Việt Nam', /08:00–11:00 06\/03\/2027/.test(c[0].body) && /Workshop thông báo/.test(c[0].body), c[0].body);
  n = await call('GET', '/api/notifications', { token: ADMIN });
  check('BĐH không nhận thông báo sự kiện mới', n.json.items.every((x) => x.event_id !== ev.id));
  n = await call('GET', '/api/notifications');
  check('không token -> 401', n.status === 401);

  console.log('Sửa sự kiện -> chỉ báo người ĐANG đăng ký');
  for (const m of [2, 3, 4]) await call('POST', `/api/events/${ev.id}/registrations`, { token: member(m) });
  await call('DELETE', `/api/events/${ev.id}/registrations/me`, { token: member(4) });   // 4 đã hủy -> không được báo
  let r = await call('PUT', `/api/events/${ev.id}`, { token: ADMIN, body: { location: 'Hội trường B' } });
  check('sửa địa điểm: notified_count = 2', r.status === 200 && r.json.notified_count === 2, JSON.stringify(r.json));
  const u2 = forEvent(await mine(2), ev.id, 'event_updated');
  check('người đăng ký nhận thông báo, nêu rõ địa điểm mới', u2.length === 1 && /Địa điểm mới: Hội trường B/.test(u2[0].body), JSON.stringify(u2));
  check('người đã hủy đăng ký không nhận', forEvent(await mine(4), ev.id, 'event_updated').length === 0);
  check('người chưa đăng ký không nhận', forEvent(await mine(5), ev.id, 'event_updated').length === 0);

  r = await call('PUT', `/api/events/${ev.id}`, { token: ADMIN, body: { description: 'chỉ sửa mô tả', capacity: 40 } });
  check('chỉ đổi mô tả / sức chứa -> không báo', r.json.notified_count === 0 && forEvent(await mine(2), ev.id, 'event_updated').length === 1);
  r = await call('PUT', `/api/events/${ev.id}`, { token: ADMIN, body: { start_at: '2027-03-07T14:00:00+07:00', end_at: '2027-03-07T16:30:00+07:00' } });
  const u3 = forEvent(await mine(3), ev.id, 'event_updated');
  check('đổi giờ: báo thời gian mới (giờ Việt Nam)', r.json.notified_count === 2 && u3.length === 2 && u3.some((x) => /14:00–16:30 07\/03\/2027/.test(x.body)), JSON.stringify(u3));
  r = await call('PUT', `/api/events/${ev.id}`, { token: ADMIN, body: { name: 'Workshop đã đổi tên', capacity: 1 } });
  check('lỗi nghiệp vụ (sức chứa < số đăng ký) -> không có thông báo nào được ghi', r.status === 409
    && forEvent(await mine(2), ev.id, 'event_updated').length === 2);

  console.log('Hủy sự kiện -> báo người đang đăng ký, kèm lý do');
  r = await call('POST', `/api/events/${ev.id}/cancel`, { token: ADMIN, body: { reason: 'Trùng lịch thi' } });
  check('hủy: notified_count = 2', r.status === 200 && r.json.notified_count === 2);
  const x2 = forEvent(await mine(2), ev.id, 'event_cancelled');
  check('có thông báo hủy kèm lý do', x2.length === 1 && /Trùng lịch thi/.test(x2[0].body) && /đã bị hủy/.test(x2[0].title), JSON.stringify(x2));
  check('người đã hủy đăng ký / chưa đăng ký không nhận', forEvent(await mine(4), ev.id, 'event_cancelled').length === 0
    && forEvent(await mine(5), ev.id, 'event_cancelled').length === 0);
  const ev2 = await newEvent();
  r = await call('POST', `/api/events/${ev2.id}/cancel`, { token: ADMIN, body: {} });
  check('hủy sự kiện chưa ai đăng ký -> 0 thông báo, không lỗi', r.status === 200 && r.json.notified_count === 0);

  console.log('Đọc thông báo');
  n = await mine(2, '?unread=true');
  const before = n.unread_count;
  check('có thông báo chưa đọc, mới nhất xếp trước', before >= 4 && n.items.every((x) => !x.is_read)
    && n.items.every((x, i, a) => i === 0 || new Date(a[i - 1].created_at) >= new Date(x.created_at)));
  r = await call('POST', `/api/notifications/${n.items[0].id}/read`, { token: member(2) });
  check('đánh dấu đã đọc 1 thông báo', r.status === 200 && (await mine(2)).unread_count === before - 1);
  r = await call('POST', `/api/notifications/${n.items[1].id}/read`, { token: member(3) });
  check('đọc thông báo của người khác -> 404', r.status === 404);
  r = await call('POST', '/api/notifications/abc/read', { token: member(2) });
  check('id sai -> 400', r.status === 400);
  r = await call('POST', '/api/notifications/read-all', { token: member(2) });
  check('đánh dấu đọc tất cả', r.status === 200 && (await mine(2)).unread_count === 0 && (await mine(2, '?unread=true')).items.length === 0);
  check('thông báo của người khác không bị ảnh hưởng', (await mine(3)).unread_count > 0);
  r = await call('GET', '/api/notifications?limit=2&page=2', { token: member(3) });
  check('phân trang', r.status === 200 && r.json.items.length === 2 && r.json.page === 2);
  r = await call('GET', '/api/notifications?limit=500', { token: member(3) });
  check('limit quá lớn -> 400', r.status === 400);

  console.log('Đăng nhập thử (dev)');
  r = await call('POST', '/api/dev/login', { body: { user_id: 1 } });
  check('dev login BĐH', r.status === 200 && r.json.user.role === 'BDH' && !!r.json.token);
  const t = r.json.token;
  r = await call('GET', '/api/events?status=upcoming', { token: t });
  check('token dev dùng được ngay', r.status === 200);
  r = await call('POST', '/api/dev/login', { body: { user_id: 99999 } });
  check('user không có -> 404', r.status === 404);
  await d.end();
  finish();
})().catch((e) => { console.error(e); process.exit(1); });
