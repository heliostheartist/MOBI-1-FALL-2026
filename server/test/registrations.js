// V3: đăng ký / hủy đăng ký / sức chứa / hạn đăng ký / danh sách đăng ký (UC26–28)
const { call, ADMIN, member, inHours, check, db, newEvent, finish } = require('./helpers');

(async () => {
  console.log('Đăng ký (UC26)');
  const ev = await newEvent({ capacity: 3 });
  const reg = `/api/events/${ev.id}/registrations`;

  let r = await call('POST', reg);
  check('không token -> 401', r.status === 401);
  r = await call('POST', reg, { token: ADMIN });
  check('BĐH đăng ký -> 403', r.status === 403 && r.json.error.code === 'FORBIDDEN');
  r = await call('POST', '/api/events/999999/registrations', { token: member(2) });
  check('sự kiện không tồn tại -> 404', r.status === 404);
  r = await call('POST', '/api/events/abc/registrations', { token: member(2) });
  check('id sai -> 400', r.status === 400);

  r = await call('POST', reg, { token: member(2) });
  check('đăng ký thành công -> 201', r.status === 201 && r.json.registration.status === 'registered', JSON.stringify(r.json));
  check(`phản hồi có sẵn sự kiện cập nhật (${r.ms} ms)`, r.json.event.registered_count === 1
    && r.json.event.available_slots === 2 && r.json.event.my_registered === true);
  r = await call('POST', reg, { token: member(2) });
  check('đăng ký trùng -> 409 ALREADY_REGISTERED', r.status === 409 && r.json.error.code === 'ALREADY_REGISTERED');

  console.log('Điều kiện đóng đăng ký');
  r = await call('POST', '/api/events/6/registrations', { token: member(3) });
  check('sự kiện đã hủy -> 409 EVENT_CANCELLED', r.status === 409 && r.json.error.code === 'EVENT_CANCELLED');
  r = await call('POST', '/api/events/5/registrations', { token: member(4) });
  check('sự kiện đã kết thúc -> 409 REGISTRATION_CLOSED', r.status === 409 && r.json.error.code === 'REGISTRATION_CLOSED');
  r = await call('POST', '/api/events/3/registrations', { token: member(5) });
  check('sự kiện đang diễn ra -> 409 REGISTRATION_CLOSED', r.status === 409 && r.json.error.code === 'REGISTRATION_CLOSED');
  const late = await newEvent({ register_deadline: inHours(-1) });
  r = await call('POST', `/api/events/${late.id}/registrations`, { token: member(3) });
  check('quá hạn đăng ký -> 409 REGISTRATION_CLOSED', r.status === 409 && /hạn/.test(r.json.error.message), JSON.stringify(r.json));
  check('chi tiết báo đóng đăng ký khi quá hạn',
    (await call('GET', `/api/events/${late.id}`, { token: member(3) })).json.event.is_registration_open === false);

  console.log('Sức chứa');
  r = await call('POST', '/api/events/4/registrations', { token: member(5) });
  check('sự kiện đã đầy (seed 3/3) -> 409 EVENT_FULL', r.status === 409 && r.json.error.code === 'EVENT_FULL' && /3\/3/.test(r.json.error.message));
  await call('POST', reg, { token: member(3) });
  r = await call('POST', reg, { token: member(4) });
  check('người thứ 3 vào được -> đầy 3/3', r.status === 201 && r.json.event.is_full === true && r.json.event.available_slots === 0);
  r = await call('POST', reg, { token: member(5) });
  check('người thứ 4 -> 409 EVENT_FULL', r.status === 409 && r.json.error.code === 'EVENT_FULL');
  r = await call('GET', `/api/events/${ev.id}`, { token: member(5) });
  check('chi tiết: đầy thì is_registration_open=false', r.json.event.is_full && r.json.event.is_registration_open === false);

  console.log('Hủy đăng ký (UC27)');
  r = await call('DELETE', `${reg}/me`, { token: member(6) });
  check('chưa đăng ký mà hủy -> 404 NOT_REGISTERED', r.status === 404 && r.json.error.code === 'NOT_REGISTERED');
  r = await call('DELETE', `${reg}/me`, { token: ADMIN });
  check('BĐH hủy đăng ký -> 403', r.status === 403);
  r = await call('DELETE', `${reg}/me`, { token: member(2) });
  check('hủy thành công, giải phóng 1 chỗ', r.status === 200 && r.json.event.registered_count === 2 && r.json.event.my_registered === false
    && r.json.event.my_registration_status === 'cancelled');
  r = await call('DELETE', `${reg}/me`, { token: member(2) });
  check('hủy lần 2 -> 404 NOT_REGISTERED', r.status === 404);
  r = await call('POST', reg, { token: member(5) });
  check('chỗ trống -> người khác đăng ký được', r.status === 201);
  r = await call('POST', reg, { token: member(2) });
  check('đầy lại -> người đã hủy đăng ký lại bị 409 EVENT_FULL', r.status === 409 && r.json.error.code === 'EVENT_FULL');
  await call('DELETE', `${reg}/me`, { token: member(3) });
  r = await call('POST', reg, { token: member(2) });
  check('đăng ký lại sau khi hủy -> 201', r.status === 201 && r.json.event.my_registered === true);
  const d = await db();
  const [[{ n }]] = await d.query('SELECT COUNT(*) n FROM registrations WHERE event_id = ? AND member_id = 2', [ev.id]);
  check('đăng ký lại dùng lại dòng cũ (không trùng)', n === 1);
  r = await call('DELETE', '/api/events/3/registrations/me', { token: member(2) });
  check('sự kiện đã bắt đầu -> 409 CANNOT_UNREGISTER', r.status === 409 && r.json.error.code === 'CANNOT_UNREGISTER', JSON.stringify(r.json));
  r = await call('DELETE', '/api/events/6/registrations/me', { token: member(2) });
  check('sự kiện đã hủy -> 409 EVENT_CANCELLED', r.status === 409 && r.json.error.code === 'EVENT_CANCELLED');

  console.log('Danh sách đăng ký (UC28)');
  r = await call('GET', reg, { token: member(2) });
  check('thành viên xem danh sách -> 403', r.status === 403);
  r = await call('GET', reg, { token: ADMIN });
  const names = (r.json.items || []).map((x) => x.member_id).sort();
  check('BĐH xem: chỉ người đang đăng ký, có họ tên / MSSV / email',
    r.status === 200 && r.json.total === 3 && JSON.stringify(names) === JSON.stringify([2, 4, 5])
    && r.json.items[0].full_name && r.json.items[0].student_id && r.json.items[0].email, JSON.stringify(r.json));
  check('kèm tóm tắt sức chứa', r.json.event.capacity === 3 && r.json.event.registered_count === 3 && r.json.event.is_full === true);
  r = await call('GET', `${reg}?status=cancelled`, { token: ADMIN });
  check('lọc đã hủy -> người 3 (lịch sử được giữ)', r.json.total === 1 && r.json.items[0].member_id === 3);
  r = await call('GET', `${reg}?status=all&limit=2&page=2`, { token: ADMIN });
  check('status=all + phân trang', r.json.total === 4 && r.json.items.length === 2);
  r = await call('GET', `${reg}?status=abc`, { token: ADMIN });
  check('status lạ -> 400', r.status === 400);
  r = await call('GET', '/api/events/999999/registrations', { token: ADMIN });
  check('sự kiện không tồn tại -> 404', r.status === 404);

  console.log('Nhiều người bấm cùng lúc');
  const race = await newEvent({ capacity: 5 });
  const results = await Promise.all(Array.from({ length: 12 }, (_, i) =>
    call('POST', `/api/events/${race.id}/registrations`, { token: member(4 + i) })));
  const ok = results.filter((x) => x.status === 201).length;
  const full = results.filter((x) => x.status === 409 && x.json.error.code === 'EVENT_FULL').length;
  check(`12 người cùng đăng ký sự kiện 5 chỗ -> đúng 5 thành công, 7 hết chỗ (thực tế ${ok}/${full})`, ok === 5 && full === 7);
  const [[{ c }]] = await d.query("SELECT COUNT(*) c FROM registrations WHERE event_id = ? AND status = 'registered'", [race.id]);
  check('DB không vượt sức chứa', c === 5);
  const dbl = await newEvent({ capacity: 5 });
  const dres = await Promise.all(Array.from({ length: 6 }, () =>
    call('POST', `/api/events/${dbl.id}/registrations`, { token: member(7) })));
  check('một người bấm 6 lần liên tiếp -> 1 thành công, 5 báo trùng',
    dres.filter((x) => x.status === 201).length === 1 && dres.filter((x) => x.json.error?.code === 'ALREADY_REGISTERED').length === 5);
  const [[{ k }]] = await d.query('SELECT COUNT(*) k FROM registrations WHERE event_id = ? AND member_id = 7', [dbl.id]);
  check('và chỉ có 1 dòng trong DB', k === 1);
  await d.query("UPDATE users SET is_active = 0 WHERE id = 15");
  r = await call('POST', reg.replace(String(ev.id), String(dbl.id)), { token: member(15) });
  check('tài khoản bị khóa không đăng ký được -> 403', r.status === 403 && r.json.error.code === 'ACCOUNT_LOCKED');
  await d.query("UPDATE users SET is_active = 1 WHERE id = 15");
  await d.end();
  finish();
})().catch((e) => { console.error(e); process.exit(1); });
