// Điểm cắm đẩy thông báo ra điện thoại (FCM) — việc của Y3 hoặc làm sau khi có Firebase.
// Gọi SAU khi transaction đã commit; lỗi ở đây không làm hỏng request. Hiện chỉ ghi log.
async function send(memberIds, { title, body, eventId }) {
  if (!memberIds.length) return;
  console.log(`[push] -> ${memberIds.length} người: ${title} (sự kiện #${eventId})`);
}
module.exports = { send };
