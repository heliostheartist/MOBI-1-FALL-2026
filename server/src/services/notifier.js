// V5: ghi thông báo vào bảng notifications BÊN TRONG transaction của tạo / sửa / hủy sự kiện,
// nên sự kiện đã đổi thì thông báo chắc chắn có (và ngược lại).
const TZ = process.env.DISPLAY_TZ || 'Asia/Ho_Chi_Minh';

function parts(d) {
  const o = {};
  for (const p of new Intl.DateTimeFormat('en-GB', {
    timeZone: TZ, year: 'numeric', month: '2-digit', day: '2-digit',
    hour: '2-digit', minute: '2-digit', hourCycle: 'h23',
  }).formatToParts(d)) o[p.type] = p.value;
  return o;
}
const hm = (d) => { const p = parts(d); return `${p.hour}:${p.minute}`; };
const dmy = (d) => { const p = parts(d); return `${p.day}/${p.month}/${p.year}`; };
const range = (s, e) => `${hm(s)}–${hm(e)} ${dmy(s)}`;
const short = (s, n = 80) => (s.length > n ? `${s.slice(0, n - 1)}…` : s);

async function insertMany(conn, type, eventId, memberIds, title, body) {
  if (!memberIds.length) return 0;
  const now = new Date();
  await conn.query(
    'INSERT INTO notifications (user_id, type, event_id, title, body, created_at) VALUES ?',
    [memberIds.map((id) => [id, type, eventId, title.slice(0, 200), body.slice(0, 500), now])],
  );
  return memberIds.length;
}

/** Sự kiện mới -> toàn bộ thành viên đang hoạt động (đúng thẻ "Thông báo đến toàn CLB" ở form tạo). */
async function notifyCreated(conn, ev) {
  const [users] = await conn.query("SELECT id FROM users WHERE role = 'MEMBER' AND is_active = 1");
  return insertMany(conn, 'event_created', ev.id, users.map((u) => u.id),
    'Sự kiện mới',
    `"${short(ev.name)}" · ${range(ev.start_at, ev.end_at)} · ${short(ev.location, 60)}`);
}

/** Sửa tên / địa điểm / giờ -> người đang đăng ký. */
async function notifyUpdated(conn, ev, changes, memberIds) {
  const what = [];
  if (changes.includes('name')) what.push(`tên mới "${short(ev.name, 60)}"`);
  if (changes.includes('location')) what.push(`địa điểm mới: ${short(ev.location, 60)}`);
  if (changes.includes('start_at') || changes.includes('end_at')) what.push(`thời gian mới: ${range(ev.start_at, ev.end_at)}`);
  const text = what.join('; ');
  return insertMany(conn, 'event_updated', ev.id, memberIds,
    `Sự kiện "${short(ev.name, 60)}" có thay đổi`,
    `${text.charAt(0).toUpperCase()}${text.slice(1)}.`);
}

/** Hủy sự kiện -> người đang đăng ký (kèm lý do nếu có). */
async function notifyCancelled(conn, ev, reason, memberIds) {
  return insertMany(conn, 'event_cancelled', ev.id, memberIds,
    `Sự kiện "${short(ev.name, 60)}" đã bị hủy`,
    `Sự kiện diễn ra ngày ${dmy(ev.start_at)} đã bị hủy.${reason ? ` Lý do: ${reason}` : ''}`);
}

module.exports = { notifyCreated, notifyUpdated, notifyCancelled };
