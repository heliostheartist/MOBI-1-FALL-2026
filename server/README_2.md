# clb-api — module Sự kiện: V2 (UC21–25) · V3 (UC26–28) · V5 (thông báo)

Node.js (>= 18) + Express + MySQL/MariaDB.

## Chạy
```bash
npm install
cp .env.example .env        # sửa DB_USER / DB_PASSWORD / JWT_SECRET
npm run db:init             # tạo DB + bảng + dữ liệu mẫu (--reset: xóa làm lại)
npm start                   # http://localhost:3000
npm run token -- 1 BDH      # in JWT của Ban điều hành (user 1)
npm run token -- 2 MEMBER   # in JWT của thành viên (user 2)
npm run smoke               # XÓA và nạp lại dữ liệu mẫu, rồi chạy toàn bộ test (V2 + V3 + V5) vào API đang bật
```
Không dùng được npm script thì chạy tay: `CREATE DATABASE clb;` rồi `mysql clb < sql/schema.sql`.

## Xác thực
Mọi API cần header `Authorization: Bearer <JWT>`. JWT do module đăng nhập ký bằng cùng `JWT_SECRET`, gồm `sub` (id người dùng) và `role` (`BDH` hoặc `MEMBER`).
Nếu module đăng nhập đặt tên claim khác, sửa 2 dòng trong `src/middleware/auth.js`.

## Endpoint
| Use case | Method + đường dẫn | Ai dùng |
|---|---|---|
| UC24 Danh sách | `GET /api/events?status=upcoming\|ongoing\|ended&q=&page=&limit=` | BĐH, thành viên |
| UC25 Chi tiết | `GET /api/events/:id` | BĐH, thành viên |
| UC21 Tạo (tự báo toàn CLB) | `POST /api/events` | chỉ BĐH |
| UC22 Sửa | `PUT /api/events/:id` (gửi trường nào sửa trường đó) | chỉ BĐH |
| UC23 Hủy | `POST /api/events/:id/cancel` body `{ "reason": "..." }` (tùy chọn) | chỉ BĐH |
| UC26 Đăng ký tham gia | `POST /api/events/:id/registrations` | chỉ thành viên |
| UC27 Hủy đăng ký | `DELETE /api/events/:id/registrations/me` | chỉ thành viên |
| UC28 Danh sách đăng ký | `GET /api/events/:id/registrations?status=registered\|cancelled\|all&page=&limit=` | chỉ BĐH |
| V5 Thông báo của tôi | `GET /api/notifications?unread=true&page=&limit=` | mọi người dùng |
| V5 Đánh dấu đã đọc | `POST /api/notifications/:id/read`, `POST /api/notifications/read-all` | mọi người dùng |
| Đăng nhập thử | `POST /api/dev/login` body `{ "user_id": 1 }` (chỉ khi `DEV_LOGIN=true`) | — |

Sai vai trò sẽ nhận `403 FORBIDDEN` (BĐH không đăng ký được, thành viên không tạo / sửa / hủy / xem danh sách đăng ký được).

### Trạng thái
`upcoming` (chưa bắt đầu) · `ongoing` (đang diễn ra) · `ended` (đã qua) · `cancelled` (đã hủy).
Tab "Đã kết thúc" của app = `status=ended`, gồm cả `ended` và `cancelled`. Trạng thái tính bằng giờ DB nên luôn khớp giữa các máy.

### Body tạo / sửa
```json
{
  "name": "Workshop kỹ năng làm việc nhóm",
  "description": "Thực hành giao tiếp ...",
  "location": "Phòng A.301 · Khu A",
  "start_at": "2026-12-21T08:00:00+07:00",
  "end_at": "2026-12-21T11:00:00+07:00",
  "register_deadline": "2026-12-20T18:00:00+07:00",
  "capacity": 60
}
```
Giờ phải là ISO 8601 **có múi giờ**. `register_deadline` không bắt buộc (bỏ trống = giờ bắt đầu).

### Kết quả một sự kiện
```json
{ "event": {
  "id": 1, "name": "...", "description": "...", "location": "...",
  "start_at": "2026-12-04T07:00:00.000Z", "end_at": "...", "register_deadline": "...",
  "capacity": 50, "registered_count": 1, "available_slots": 49, "is_full": false,
  "status": "upcoming", "is_registration_open": true,
  "my_registered": true, "my_registration_status": "registered",
  "cancelled_at": null, "cancel_reason": null, "created_at": "...", "updated_at": "..." } }
```
Danh sách trả `{ "items": [...], "page": 1, "limit": 20, "total": 7 }`. Sửa và hủy trả thêm `notified_count` (số người đã đăng ký sẽ được báo, dùng cho V5).
`is_registration_open` = còn chỗ + chưa quá hạn + chưa bắt đầu → app dùng để bật/tắt nút "Đăng ký".

### Lỗi (luôn cùng một dạng)
```json
{ "error": { "code": "VALIDATION_ERROR", "message": "Dữ liệu không hợp lệ",
             "fields": { "end_at": "Giờ kết thúc phải sau giờ bắt đầu" } } }
```
| HTTP | code | Khi nào |
|---|---|---|
| 400 | `VALIDATION_ERROR` | sai dữ liệu; `fields` có lỗi từng ô (name, location, start_at, end_at, capacity, register_deadline) |
| 401 | `UNAUTHORIZED` / `INVALID_TOKEN` | thiếu hoặc sai token |
| 403 | `FORBIDDEN` | thành viên gọi API của BĐH |
| 404 | `EVENT_NOT_FOUND` | không có sự kiện |
| 409 | `EVENT_ENDED` / `EVENT_CANCELLED` | sửa hoặc hủy sự kiện đã kết thúc / đã hủy |
| 409 | `CAPACITY_BELOW_REGISTERED` | giảm sức chứa xuống thấp hơn số người đã đăng ký |
| 409 | `EVENT_FULL` | đăng ký khi đã hết chỗ (message có dạng "60/60") |
| 409 | `ALREADY_REGISTERED` | đăng ký trùng |
| 409 | `REGISTRATION_CLOSED` | sự kiện đã bắt đầu / kết thúc, hoặc quá hạn đăng ký |
| 409 | `CANNOT_UNREGISTER` | hủy đăng ký khi sự kiện đã bắt đầu |
| 404 | `NOT_REGISTERED` | hủy đăng ký khi chưa đăng ký |
| 403 | `ACCOUNT_LOCKED` | tài khoản bị khóa (users.is_active = 0) |

### Quy tắc nghiệp vụ
- Tạo: giờ bắt đầu phải ở tương lai; kết thúc sau bắt đầu; hạn đăng ký ≤ giờ bắt đầu.
- Sửa: không sửa được sự kiện đã kết thúc hoặc đã hủy. Đang diễn ra thì không đổi giờ bắt đầu.
- Hủy: chỉ đổi trạng thái, **giữ nguyên bảng `registrations`** (lịch sử tham gia).

## Đăng ký & sức chứa (V3)
- Mọi thao tác đăng ký, hủy đăng ký, sửa, hủy của **cùng một sự kiện** xếp hàng qua khóa `SELECT ... FOR UPDATE` trên dòng sự kiện, nên không bao giờ vượt sức chứa dù nhiều người bấm cùng lúc.
  Đã thử: 30 người cùng đăng ký sự kiện 10 chỗ, lặp 5 lần, trộn cả hủy đăng ký: luôn đúng 10 người, không lỗi 5xx.
- Quy tắc: chỉ đăng ký khi sự kiện **chưa bắt đầu**, **chưa bị hủy**, **chưa quá hạn đăng ký**, **còn chỗ**. Chỉ hủy đăng ký **trước giờ bắt đầu**.
- Hủy đăng ký chỉ đổi `status` thành `cancelled` (giữ lịch sử). Đăng ký lại dùng lại đúng dòng cũ, không tạo dòng trùng.
- Lưu ý khi sửa code: transaction phải **khóa sự kiện trước tiên** và dùng `READ COMMITTED` (đã làm sẵn). Đọc bảng khác trước khi khóa sẽ làm đếm chỗ sai.

## Thông báo (V5)
- **Tạo sự kiện** → mọi thành viên đang hoạt động nhận "Sự kiện mới" (đúng thẻ "Thông báo đến toàn CLB" ở form).
- **Sửa** tên / địa điểm / giờ → chỉ người **đang** đăng ký nhận thông báo, nêu rõ cái gì đổi. Đổi mô tả hoặc sức chứa thì không báo.
- **Hủy** → người đang đăng ký nhận thông báo kèm lý do. Người đã tự hủy đăng ký thì không nhận.
- Thông báo được ghi **trong cùng transaction** với việc sửa / hủy: đã đổi thì chắc chắn có thông báo, lỗi giữa chừng thì không có gì được ghi.
- Giờ trong nội dung thông báo theo múi giờ Việt Nam (đổi bằng biến `DISPLAY_TZ`).
- Đẩy ra điện thoại (FCM) chưa làm: `src/services/push.js` là chỗ cắm, hiện chỉ ghi log. Nếu Y3 là hạ tầng thông báo thì nối vào đó; app hiện đọc thông báo qua `GET /api/notifications` (chuông trên màn danh sách).

## Nối với các việc khác
- **Đăng nhập (L3, L4):** token do module đăng nhập ký; tắt `DEV_LOGIN` khi đã nối. Nếu bảng người dùng của nhóm không tên `users` / không có cột `role`, `is_active`, sửa trong `src/services/registrations.js`, `notifier.js` và `schema.sql`.
- **V4 (app):** xem `SETUP_APP.md` trong gói app. Emulator gọi máy tính qua `http://10.0.2.2:3000/`.
