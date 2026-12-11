# Blow Nexus: Tài liệu API (v1)

Tài liệu này là **hợp đồng chung** giữa app Android và server Node.js. Mọi người code theo đúng tài liệu này; muốn đổi thì sửa file, báo trong nhóm và ghi vào mục "Nhật ký thay đổi" ở cuối.

## 1. Quy ước chung

| Mục | Quy ước |
|---|---|
| Base URL | `https://<domain-server>/api/v1` |
| Định dạng | JSON (`Content-Type: application/json`), riêng upload ảnh dùng `multipart/form-data` |
| Xác thực | Header `Authorization: Bearer <token>` cho mọi API **trừ** `/auth/login`, `/auth/forgot-password`, `/auth/reset-password` |
| Tên trường | `snake_case` |
| Thời gian | ISO 8601 UTC, ví dụ `2026-12-05T13:00:00Z`. App tự đổi sang giờ Việt Nam khi hiển thị |
| ID | Số nguyên |
| Phân trang | Query `?page=1&limit=20` (mặc định page=1, limit=20, tối đa 100) |

### 1.1 Vai trò và trạng thái

| `role` | Ý nghĩa | Viết tắt trong tài liệu |
|---|---|---|
| `owner` | Chủ nhiệm: có mọi quyền của BĐH | **CN** |
| `exec` | Ban điều hành | **BĐH** |
| `member` | Thành viên | **TV** |

| `status` (thành viên) | Ý nghĩa |
|---|---|
| `pending` | Chờ duyệt: chỉ đăng nhập, xem hồ sơ, đổi mật khẩu |
| `active` | Đang hoạt động |
| `left` | Đã rời CLB (giữ lịch sử, không đăng nhập) |
| `locked` | Bị khóa (giữ lịch sử, không đăng nhập) |

Cột "Quyền" ở các bảng bên dưới: **CN** = chủ nhiệm, **BĐH** = BĐH và CN, **TV** = mọi thành viên đã duyệt (`active`), **Mọi người** = kể cả `pending`. Nếu viết "BĐH" thì CN cũng gọi được.

### 1.2 Cấu trúc phản hồi

**Thành công, một đối tượng:**
```json
{ "data": { "id": 1, "name": "..." } }
```

**Thành công, danh sách có phân trang:**
```json
{
  "data": [ { "id": 1 }, { "id": 2 } ],
  "pagination": { "page": 1, "limit": 20, "total": 134, "total_pages": 7 }
}
```

**Lỗi:**
```json
{ "error": { "code": "EVENT_FULL", "message": "Sự kiện đã hết chỗ" } }
```
App dựa vào `code` để xử lý, `message` là tiếng Việt để hiển thị cho người dùng.

### 1.3 Mã lỗi

| HTTP | `code` | Khi nào |
|---|---|---|
| 400 | `VALIDATION_ERROR` | Thiếu hoặc sai dữ liệu (kèm `details` liệt kê trường lỗi) |
| 400 | `QR_EXPIRED` | Token QR hết hạn hoặc không hợp lệ |
| 400 | `EVENT_STARTED` | Hủy đăng ký khi sự kiện đã bắt đầu |
| 401 | `UNAUTHORIZED` | Thiếu token, token sai, sai email/mật khẩu |
| 401 | `TOKEN_EXPIRED` | Token hết hạn **hoặc mật khẩu đã đổi**: app chuyển về màn đăng nhập |
| 403 | `FORBIDDEN` | Không đủ quyền |
| 403 | `ACCOUNT_NOT_APPROVED` | Tài khoản `pending` gọi API nhóm sự kiện, điểm danh, thông báo, thống kê |
| 403 | `ACCOUNT_DISABLED` | Tài khoản `left` hoặc `locked` |
| 403 | `NOT_REGISTERED` | Điểm danh nhưng chưa đăng ký sự kiện |
| 404 | `NOT_FOUND` | Không tìm thấy |
| 409 | `EMAIL_EXISTS`, `STUDENT_ID_EXISTS` | Trùng email, MSSV |
| 409 | `ALREADY_REGISTERED` | Đã đăng ký sự kiện này |
| 409 | `EVENT_FULL` | Hết chỗ |
| 409 | `EVENT_CANCELLED` | Sự kiện đã hủy |
| 409 | `ALREADY_CHECKED_IN` | **Điểm danh trùng** |
| 409 | `DEPARTMENT_NOT_EMPTY` | Xóa ban còn thành viên |
| 429 | `TOO_MANY_REQUESTS` | Đăng nhập/quên mật khẩu quá nhiều lần: báo người dùng đợi 15 phút |

---

## 2. Tài khoản và xác thực (Long)

| UC | Method | Đường dẫn | Quyền |
|---|---|---|---|
| UC01 | POST | `/auth/login` | Công khai |
| UC02 | POST | `/auth/logout` | Mọi người |
| UC03 | POST | `/auth/forgot-password` | Công khai |
| UC03 | POST | `/auth/reset-password` | Công khai |
| UC04 | PUT | `/auth/change-password` | Mọi người |
| UC05 | GET | `/me` | Mọi người |
| UC06 | PUT | `/me` | Mọi người |
| UC06 | POST | `/me/avatar` | Mọi người |

### POST `/auth/login`
```json
// Request
{ "email": "an@example.com", "password": "12345678" }

// Response 200
{
  "data": {
    "token": "<jwt>",
    "expires_in": 604800,
    "user": {
      "id": 1, "full_name": "Nguyễn Văn An", "email": "an@example.com",
      "student_id": "2403700010", "phone": "0901234567", "avatar_url": null,
      "role": "member", "status": "active",
      "departments": [ { "id": 2, "name": "Ban Truyền thông", "position": "head" } ]
    }
  }
}
```
Lỗi: 401 `UNAUTHORIZED` (sai email hoặc mật khẩu), 403 `ACCOUNT_DISABLED`.

### POST `/auth/logout`
```json
// Request: gửi fcm_token của máy để server ngừng gửi thông báo tới máy này
{ "fcm_token": "<token>" }
// Response 200
{ "data": { "message": "Đã đăng xuất" } }
```
JWT không trạng thái nên app tự xóa token và dữ liệu phiên trên máy.

### POST `/auth/forgot-password`
```json
{ "email": "an@example.com" }
```
Luôn trả 200 (không tiết lộ email có tồn tại hay không). Server gửi email chứa mã đặt lại, hạn 15 phút.

### POST `/auth/reset-password`
```json
{ "email": "an@example.com", "code": "483920", "new_password": "matkhaumoi1" }
```
Lỗi: 400 `VALIDATION_ERROR` khi mã sai, hết hạn hoặc đã dùng; sai quá 5 lần thì mã bị khóa (phải xin mã mới). Đặt lại thành công thì mọi token cũ bị vô hiệu.

### PUT `/auth/change-password`
```json
// Request
{ "old_password": "12345678", "new_password": "matkhaumoi1" }

// Response 200
{ "data": { "message": "Đã đổi mật khẩu", "token": "<jwt mới>", "expires_in": 604800 } }
```
Lỗi: 400 `VALIDATION_ERROR` khi mật khẩu cũ sai, mật khẩu mới dưới 8 ký tự (tối đa 72) hoặc trùng mật khẩu cũ.
**Token cũ bị vô hiệu ngay** (các máy khác phải đăng nhập lại, nhận 401 `TOKEN_EXPIRED`). App **phải thay token đang lưu bằng `token` mới** trong phản hồi để không bị đăng xuất.

### GET `/me`
Trả về đối tượng `user` như trong phản hồi đăng nhập.

### PUT `/me`
```json
{ "phone": "0912345678" }
```
Số điện thoại bắt đầu bằng `0` hoặc `+84`, theo sau 8–10 chữ số; gửi `null` để xóa. Gửi thêm trường khác (ví dụ `role`) bị từ chối 400.

### POST `/me/avatar`
`multipart/form-data`, trường `file` (jpg/png, tối đa 2 MB). Trả `{ "data": { "avatar_url": "https://..." } }`.

---

## 3. Quản lý thành viên (Thiên, riêng UC12–13 là Vân Anh)

| UC | Method | Đường dẫn | Quyền |
|---|---|---|---|
| UC07, 08, 09 | GET | `/members` | BĐH |
| UC10 | GET | `/members/{id}` | BĐH |
| UC11 | POST | `/members` | BĐH |
| UC11 | PUT | `/members/{id}` | BĐH |
| UC13 | PATCH | `/members/{id}/status` | CN |
| UC12 | POST | `/leave-requests` | TV |
| UC12–13 | GET | `/leave-requests` | CN |
| UC13 | PATCH | `/leave-requests/{id}` | CN |

### GET `/members`
Query (đều tùy chọn): `page`, `limit`, `q` (tìm theo tên hoặc MSSV), `department_id`, `role`, `status`.
```json
// Response 200
{
  "data": [
    { "id": 5, "full_name": "Trần Thị Bình", "student_id": "2403700099",
      "email": "binh@example.com", "avatar_url": null,
      "role": "member", "status": "active",
      "departments": [ { "id": 2, "name": "Ban Truyền thông", "position": "member" } ] }
  ],
  "pagination": { "page": 1, "limit": 20, "total": 134, "total_pages": 7 }
}
```

### GET `/members/{id}`
Hồ sơ đầy đủ (thêm `phone`, `created_at`) kèm `attendance_summary`:
```json
{ "data": { "id": 5, "...": "...", "attendance_summary": { "registered": 8, "attended": 6 } } }
```
Lịch sử chi tiết xem ở `GET /members/{id}/history` (mục 6).

### POST `/members`
```json
{
  "full_name": "Lê Văn Cường", "email": "cuong@example.com",
  "student_id": "2403700123", "phone": "0987654321",
  "password": "matkhautam1", "role": "member",
  "department_ids": [2]
}
```
Thành viên do BĐH nhập trực tiếp được `status = active`. Lỗi: 409 `EMAIL_EXISTS` hoặc `STUDENT_ID_EXISTS`.

### PUT `/members/{id}`
Gửi các trường cần sửa: `full_name`, `email`, `student_id`, `phone`. (Đổi vai trò dùng `/members/{id}/role`, đổi trạng thái dùng `/members/{id}/status`.)

### PATCH `/members/{id}/status` (UC13)
```json
{ "status": "locked" }
```
Giá trị: `active`, `locked`, `left`, `pending`. Không xóa dữ liệu; lịch sử tham gia được giữ.

### POST `/leave-requests` (UC12)
```json
{ "reason": "Bận học, không thể tham gia tiếp" }
```
Trả 201 với `status = pending`. Mỗi người chỉ có 1 đơn `pending`, trùng thì 409 `ALREADY_REGISTERED`.

### GET `/leave-requests`
Query: `status` (`pending`, `approved`, `rejected`), `page`, `limit`.

### PATCH `/leave-requests/{id}`
```json
{ "action": "approve" }
```
`action`: `approve` hoặc `reject`. Duyệt thì thành viên chuyển `status = left`.

---

## 4. Quản lý ban và phân quyền (Thiên)

| UC | Method | Đường dẫn | Quyền |
|---|---|---|---|
| — | GET | `/departments` | TV |
| UC14 | POST | `/departments` | CN |
| UC15 | PUT | `/departments/{id}` | CN |
| UC16 | DELETE | `/departments/{id}` | CN |
| UC17 | GET | `/departments/{id}/members` | BĐH |
| UC17 | POST | `/departments/{id}/members` | BĐH |
| UC17 | DELETE | `/departments/{id}/members/{user_id}` | BĐH |
| UC18 | PATCH | `/departments/{id}/members/{user_id}` | CN |
| UC19 | PATCH | `/members/{id}/role` | CN |
| UC20 | POST | `/club/transfer-ownership` | CN |

### Ban
```json
// POST /departments, PUT /departments/{id}
{ "name": "Ban Truyền thông", "description": "Phụ trách hình ảnh và nội dung" }

// GET /departments → 200
{ "data": [ { "id": 2, "name": "Ban Truyền thông", "description": "...", "member_count": 12 } ] }
```
`DELETE` trả 409 `DEPARTMENT_NOT_EMPTY` nếu ban còn thành viên (phải bớt hết thành viên trước).

### Thêm thành viên vào ban (UC17) và gán chức vụ (UC18)
```json
// POST /departments/{id}/members
{ "user_id": 5, "position": "member" }

// PATCH /departments/{id}/members/{user_id}
{ "position": "head" }
```
`position`: `head` (trưởng ban), `deputy` (phó ban), `member`. Một thành viên có thể thuộc nhiều ban. Mỗi ban chỉ có 1 `head`; gán người mới thì người cũ tự xuống `member`.

### PATCH `/members/{id}/role` (UC19)
```json
{ "role": "exec" }
```
Giá trị: `exec`, `member`. Không dùng API này để đổi sang `owner` (dùng UC20).

### POST `/club/transfer-ownership` (UC20)
```json
{ "new_owner_id": 7, "password": "<mật khẩu hiện tại của chủ nhiệm>" }
```
Người nhận thành `owner`, chủ nhiệm cũ thành `exec`. Phải nhập lại mật khẩu để xác nhận.

---

## 5. Quản lý sự kiện (Vân Anh)

`status` của sự kiện: `upcoming` (sắp diễn ra), `ongoing` (đang diễn ra), `ended` (đã kết thúc), `cancelled` (đã hủy). Ba trạng thái đầu server **tự tính** theo `start_time` và `end_time`, chỉ `cancelled` được lưu.

| UC | Method | Đường dẫn | Quyền |
|---|---|---|---|
| UC24 | GET | `/events` | TV |
| UC25 | GET | `/events/{id}` | TV |
| UC21 | POST | `/events` | BĐH |
| UC22 | PUT | `/events/{id}` | BĐH |
| UC23 | POST | `/events/{id}/cancel` | BĐH |
| UC26 | POST | `/events/{id}/register` | TV |
| UC27 | DELETE | `/events/{id}/register` | TV |
| UC28 | GET | `/events/{id}/registrations` | BĐH |

### GET `/events`
Query: `status` (`upcoming`, `ongoing`, `ended`, `cancelled`), `q`, `page`, `limit`. Mặc định sắp xếp `start_time` giảm dần với `ended`, tăng dần với `upcoming`.
```json
{
  "data": [
    { "id": 10, "title": "Workshop Kotlin", "location": "Phòng B1.02",
      "start_time": "2026-12-05T13:00:00Z", "end_time": "2026-12-05T15:00:00Z",
      "capacity": 50, "registered_count": 31, "status": "upcoming",
      "is_registered": true }
  ],
  "pagination": { "page": 1, "limit": 20, "total": 6, "total_pages": 1 }
}
```

### GET `/events/{id}`
```json
{
  "data": {
    "id": 10, "title": "Workshop Kotlin", "description": "...",
    "location": "Phòng B1.02",
    "start_time": "2026-12-05T13:00:00Z", "end_time": "2026-12-05T15:00:00Z",
    "capacity": 50, "registered_count": 31, "remaining": 19,
    "status": "upcoming",
    "my_registration": { "registered": true, "registered_at": "2026-11-30T08:00:00Z", "attended": false },
    "created_by": { "id": 1, "full_name": "Nguyễn Văn An" }
  }
}
```

### POST `/events` và PUT `/events/{id}`
```json
{
  "title": "Workshop Kotlin", "description": "...", "location": "Phòng B1.02",
  "start_time": "2026-12-05T13:00:00Z", "end_time": "2026-12-05T15:00:00Z",
  "capacity": 50,
  "notify_target": { "type": "all" }
}
```
- `capacity`: số nguyên > 0. Sửa xuống thấp hơn số đã đăng ký thì 400 `VALIDATION_ERROR`.
- `notify_target` (chỉ khi tạo): `{ "type": "all" }` hoặc `{ "type": "department", "department_ids": [2, 3] }`. Server **gửi thông báo đẩy ngay** sau khi lưu (xem mục 7.3).
- PUT: server gửi thông báo cho những người **đã đăng ký** (UC22).

### POST `/events/{id}/cancel`
```json
{ "reason": "Giảng viên bận đột xuất" }
```
Đổi `status = cancelled` và báo cho người đã đăng ký (UC23). Sự kiện đã hủy gọi `register` sẽ nhận 409 `EVENT_CANCELLED`.

### POST `/events/{id}/register` (UC26)
Không có body. Trả 201:
```json
{ "data": { "event_id": 10, "registered_at": "2026-11-30T08:00:00Z" } }
```
Lỗi: 409 `ALREADY_REGISTERED`, 409 `EVENT_FULL`, 409 `EVENT_CANCELLED`, 400 `EVENT_STARTED` (sự kiện đã bắt đầu).

### DELETE `/events/{id}/register` (UC27)
Trả 200. Lỗi: 400 `EVENT_STARTED` (chỉ hủy được **trước** giờ bắt đầu), 404 nếu chưa đăng ký.

### GET `/events/{id}/registrations` (UC28)
Query: `page`, `limit`.
```json
{
  "data": [
    { "user_id": 5, "full_name": "Trần Thị Bình", "student_id": "2403700099",
      "registered_at": "2026-11-30T08:00:00Z" }
  ],
  "pagination": { "page": 1, "limit": 20, "total": 31, "total_pages": 2 }
}
```

---

## 6. Điểm danh (Đạt)

| UC | Method | Đường dẫn | Quyền |
|---|---|---|---|
| UC29 | POST | `/events/{id}/qr` | BĐH |
| UC30 | POST | `/attendance` | TV |
| UC31 | POST | `/events/{id}/attendance/manual` | BĐH |
| UC32 | GET | `/events/{id}/attendance` | BĐH |
| UC33 | GET | `/me/history` | TV |
| UC10 | GET | `/members/{id}/history` | BĐH |

### POST `/events/{id}/qr` (UC29)
```json
// Request (tùy chọn)
{ "valid_minutes": 15 }

// Response 201
{
  "data": {
    "token": "b7e2c1f0a9d84c3e8f5a6d2b1c0e9f77",
    "event_id": 10,
    "expires_at": "2026-12-05T13:15:00Z"
  }
}
```
- `valid_minutes` mặc định 15, tối đa 120; hỗ trợ số thập phân để app điểm danh gửi `0.75` (45 giây). Token là chuỗi ngẫu nhiên, **không** chứa thông tin cá nhân.
- **Nội dung mã QR** mà app mã hóa bằng ZXing chính là chuỗi `token` (không thêm tiền tố), để app quét lấy được ngay.
- Gọi lại sẽ tạo token mới và vô hiệu token cũ của sự kiện đó.
- Chỉ tạo được khi sự kiện chưa `cancelled`.

### POST `/attendance` (UC30)
```json
// Request
{ "token": "b7e2c1f0a9d84c3e8f5a6d2b1c0e9f77" }

// Response 201
{ "data": { "event_id": 10, "event_title": "Workshop Kotlin", "checked_in_at": "2026-12-05T13:02:11Z" } }
```
Server kiểm tra theo thứ tự: token tồn tại và còn hạn → thành viên đã đăng ký sự kiện → chưa điểm danh.

| Tình huống | Phản hồi |
|---|---|
| Hợp lệ | 201 |
| Token sai hoặc hết hạn | 400 `QR_EXPIRED` |
| Chưa đăng ký sự kiện | 403 `NOT_REGISTERED` |
| Đã điểm danh rồi | 409 `ALREADY_CHECKED_IN` |
| Sự kiện đã hủy | 409 `EVENT_CANCELLED` |

Server hiện khóa dòng đăng ký tương ứng trong transaction và cập nhật `event_registrations.checked_in_at`; migration `server/sql/attendance.sql` bổ sung cột này cùng `check_in_method` và unique index `(event_id, user_id)` để chặn đăng ký trùng.

### POST `/events/{id}/attendance/manual` (UC31)
```json
{ "user_id": 5 }
```
Trả 201, ghi nhận `method = "manual"`. Cùng quy tắc chống trùng (409 `ALREADY_CHECKED_IN`). Thành viên phải đã đăng ký (nếu chưa, 403 `NOT_REGISTERED`).

### GET `/events/{id}/attendance` (UC32)
```json
{
  "data": {
    "summary": { "registered": 31, "present": 24, "absent": 7 },
    "present": [
      { "user_id": 5, "full_name": "Trần Thị Bình", "student_id": "2403700099",
        "checked_in_at": "2026-12-05T13:02:11Z", "method": "qr" }
    ],
    "absent": [
      { "user_id": 8, "full_name": "Võ Minh Dũng", "student_id": "2403700150" }
    ]
  }
}
```
`absent` = đã đăng ký nhưng chưa điểm danh. App làm mới màn hình (kéo xuống) để thấy cập nhật.

### GET `/me/history` (UC33) và GET `/members/{id}/history`
Query: `page`, `limit`.
```json
{
  "data": [
    { "event_id": 10, "title": "Workshop Kotlin", "start_time": "2026-12-05T13:00:00Z",
      "registered": true, "attended": true, "checked_in_at": "2026-12-05T13:02:11Z" }
  ],
  "pagination": { "page": 1, "limit": 20, "total": 8, "total_pages": 1 }
}
```

---

## 7. Thông báo (Vy)

| UC | Method | Đường dẫn | Quyền |
|---|---|---|---|
| UC34, 35 | POST | `/notifications` | BĐH |
| UC36 | GET | `/notifications` | TV |
| UC36 | GET | `/notifications/unread-count` | TV |
| UC37 | PATCH | `/notifications/{id}/read` | TV |
| UC37 | POST | `/notifications/read-all` | TV |
| UC38 | POST | `/me/device-token` | Mọi người |
| UC38 | DELETE | `/me/device-token` | Mọi người |

### 7.1 Soạn và gửi (UC34, UC35)
```json
// POST /notifications
{
  "title": "Họp toàn CLB",
  "content": "Họp lúc 19h tối thứ Sáu tại phòng B1.02",
  "target": { "type": "department", "department_ids": [2, 3] }
}
```
`target.type`: `all` (toàn CLB) hoặc `department`. Trả 201 kèm `recipient_count`. Server lưu vào bảng tin rồi gửi FCM tới thiết bị của các người nhận.

### 7.2 Bảng tin
```json
// GET /notifications?page=1&limit=20&unread_only=false → 200
{
  "data": [
    { "id": 30, "title": "Họp toàn CLB", "content": "...", "type": "announcement",
      "ref_id": null, "is_read": false, "created_at": "2026-12-01T03:00:00Z" }
  ],
  "pagination": { "page": 1, "limit": 20, "total": 15, "total_pages": 1 }
}

// GET /notifications/unread-count → 200
{ "data": { "unread_count": 3 } }
```
Mới nhất trước. `PATCH /notifications/{id}/read` và `POST /notifications/read-all` trả 200, không cần body.

### 7.3 Thông báo đẩy FCM (UC38)
Lưu token khi đăng nhập và mỗi khi FCM cấp token mới (`onNewToken`):
```json
// POST /me/device-token
{ "fcm_token": "<token>" }
// DELETE /me/device-token   (khi đăng xuất)
{ "fcm_token": "<token>" }
```
Dữ liệu (`data`) kèm theo mỗi thông báo đẩy, để app mở đúng màn hình khi bấm:

| `type` | Khi nào | `ref_id` | App mở |
|---|---|---|---|
| `announcement` | BĐH gửi thông báo | id thông báo | Bảng tin |
| `event_created` | Tạo sự kiện | id sự kiện | Chi tiết sự kiện |
| `event_updated` | Sửa sự kiện (người đã đăng ký) | id sự kiện | Chi tiết sự kiện |
| `event_cancelled` | Hủy sự kiện (người đã đăng ký) | id sự kiện | Chi tiết sự kiện |

Server dùng chung một hàm nội bộ `sendNotification({ userIds, title, body, type, refId })` (do Vy viết) để module Sự kiện gọi, đồng thời lưu bản ghi vào bảng thông báo.

---

## 8. Thống kê và trang chủ (Đạt: UC39–40, Vy: UC41)

| UC | Method | Đường dẫn | Quyền |
|---|---|---|---|
| UC39 | GET | `/stats/events` | BĐH |
| UC40 | GET | `/stats/members` | BĐH |
| UC41 | GET | `/home` | TV |

### GET `/stats/events` (UC39)
Query: `from`, `to` (ngày `YYYY-MM-DD`, tùy chọn), `page`, `limit`.
```json
{
  "data": [
    { "event_id": 10, "title": "Workshop Kotlin", "start_time": "2026-12-05T13:00:00Z",
      "capacity": 50, "registered": 31, "attended": 24,
      "registration_rate": 0.62, "attendance_rate": 0.77 }
  ]
}
```
`registration_rate = registered / capacity`, `attendance_rate = attended / registered` (tỷ lệ từ 0 đến 1; chia cho 0 thì trả 0).

### GET `/stats/members` (UC40)
Query: `from`, `to`, `department_id`, `page`, `limit`.
```json
{
  "data": [
    { "user_id": 5, "full_name": "Trần Thị Bình", "student_id": "2403700099",
      "registered": 8, "attended": 6, "attendance_rate": 0.75 }
  ]
}
```

### GET `/home` (UC41)
```json
{
  "data": {
    "upcoming_events": [ { "id": 10, "title": "Workshop Kotlin", "start_time": "...", "location": "...", "is_registered": true } ],
    "latest_notifications": [ { "id": 30, "title": "...", "is_read": false, "created_at": "..." } ],
    "unread_count": 3,
    "checkin_events": [ { "id": 11, "title": "Họp ban" } ]
  }
}
```
- `upcoming_events`: tối đa 3 sự kiện sắp diễn ra.
- `latest_notifications`: tối đa 3 thông báo mới nhất.
- `checkin_events`: sự kiện `ongoing` mà người dùng đã đăng ký và chưa điểm danh. App dùng để hiển thị lối tắt "Quét điểm danh".

---

## 9. Offline (UC42)
Không có API riêng. App lưu bản sao các phản hồi `GET` (sự kiện, thông báo, hồ sơ, lịch sử) vào Room; khi mất mạng thì đọc từ Room, khi có mạng thì gọi lại API và cập nhật cache. Các thao tác ghi (đăng ký, điểm danh, gửi thông báo...) **yêu cầu có mạng**, nếu không app báo lỗi rõ ràng.

---

## 10. Phân công triển khai

| Module | Người | Nhóm API |
|---|---|---|
| Nền tảng, tài khoản, tích hợp | Long | Mục 2 |
| Thành viên, ban, phân quyền | Thiên | Mục 3 (trừ UC12–13), mục 4 |
| Sự kiện, rời CLB/khóa tài khoản | Vân Anh | Mục 5, UC12–13 ở mục 3 |
| Điểm danh, thống kê | Đạt | Mục 6, `/stats/*` ở mục 8 |
| Thông báo, trang chủ | Vy | Mục 7, `/home` ở mục 8 |

**Phụ thuộc cần chú ý:**
- Mọi module dùng middleware `auth` và `requireRole(...)` của Long.
- Vân Anh (sự kiện) gọi hàm `sendNotification` của Vy.
- Đạt (điểm danh) cần bảng `registrations` của Vân Anh.
- Vy (`/home`) cần dữ liệu sự kiện của Vân Anh.

## 11. Làm việc với API này

1. **Chưa có server thật?** Dùng dữ liệu giả có cùng cấu trúc JSON như các ví dụ trên, để khi nối API thật chỉ đổi nguồn dữ liệu.
2. **Muốn đổi hoặc thêm API?** Sửa file này trước, báo trong nhóm, rồi ghi vào nhật ký bên dưới. Không tự đổi cấu trúc JSON ở phía mình.
3. **Kiểm thử:** mỗi người lưu bộ Postman cho module của mình (đủ trường hợp thành công và các mã lỗi) và đưa vào thư mục `docs/postman/` trong repo.
4. **Bảo mật:** mật khẩu băm bằng bcrypt; không trả `password_hash` trong bất kỳ phản hồi nào; chỉ chạy qua HTTPS.

## Nhật ký thay đổi

| Ngày | Người sửa | Thay đổi |
|---|---|---|
| 26/11/2026 | Long | Bản đầu tiên |
| 30/11/2026 | Long | `change-password` trả thêm `token` mới và vô hiệu token cũ; thêm mã 429 `TOO_MANY_REQUESTS`; ghi rõ quy tắc số điện thoại; CSDL dùng PostgreSQL |
