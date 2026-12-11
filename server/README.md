# Blow Nexus API

Backend Express cho Blow Nexus, sử dụng PostgreSQL để lưu tài khoản, ban, sự kiện và dữ liệu liên quan. API hiện cung cấp xác thực, hồ sơ cá nhân, tải ảnh đại diện và tra cứu thành viên dành cho Ban chủ nhiệm/Ban điều hành.

## Chức năng và endpoint

| Phương thức | Endpoint | Mô tả | Quyền |
|---|---|---|---|
| `GET` | `/` | Trang giới thiệu và các endpoint chính | Công khai |
| `GET` | `/health` | Kiểm tra trạng thái API, trả về `data.status = "ok"` | Công khai |
| `POST` | `/api/v1/auth/login` | Đăng nhập bằng email và mật khẩu | Công khai |
| `POST` | `/api/v1/auth/logout` | Đăng xuất phiên hiện tại | Đã đăng nhập |
| `POST` | `/api/v1/auth/forgot-password` | Yêu cầu gửi mã đặt lại mật khẩu qua email | Công khai |
| `POST` | `/api/v1/auth/reset-password` | Đặt mật khẩu mới bằng mã 6 chữ số | Công khai |
| `PUT` | `/api/v1/auth/change-password` | Đổi mật khẩu sau khi xác thực mật khẩu hiện tại | Đã đăng nhập |
| `GET` | `/api/v1/me` | Lấy hồ sơ tài khoản đang đăng nhập | Đã đăng nhập |
| `GET` | `/api/v1/me/leave-request` | Lấy đơn rời CLB gần nhất của thành viên | Thành viên đang hoạt động |
| `POST` | `/api/v1/me/leave-request` | Gửi đơn rời CLB (`reason`, 10–2000 ký tự) | Thành viên đang hoạt động |
| `PUT` | `/api/v1/me` | Cập nhật số điện thoại | Đã đăng nhập |
| `POST` | `/api/v1/me/avatar` | Tải ảnh JPG/PNG lên làm ảnh đại diện | Đã đăng nhập |
| `GET` | `/api/v1/members` | Danh sách thành viên có phân trang, tìm kiếm và bộ lọc | `owner`, `exec` |
| `GET` | `/api/v1/members/:id` | Chi tiết thành viên và tóm tắt điểm danh | `owner`, `exec` |
| `GET` | `/api/v1/members/leave-requests?status=pending` | Danh sách đơn rời CLB, đơn mới trước | `owner`, `exec` |
| `POST` | `/api/v1/members/leave-requests/:id/approve` | Duyệt đơn, đổi tư cách thành viên sang `left` và vô hiệu hóa phiên đăng nhập | `owner`, `exec` |
| `PATCH` | `/api/v1/members/:id/status` | Cập nhật trạng thái; khi khóa cần gửi thêm `reason` | `owner`, `exec` |
| `GET` | `/api/v1/departments` | Danh sách ban kèm số lượng thành viên | Thành viên đang hoạt động |
| `POST` | `/api/v1/departments` | Tạo ban mới (UC14) | `owner` |
| `PUT` | `/api/v1/departments/:id` | Sửa tên/mô tả ban (UC15) | `owner` |
| `DELETE` | `/api/v1/departments/:id` | Xóa ban rỗng (UC16); trả `409 DEPARTMENT_NOT_EMPTY` nếu còn thành viên | `owner` |

Các request cần xác thực gửi header `Authorization: Bearer <token>`. API trả dữ liệu thành công trong thuộc tính `data`; lỗi có cấu trúc `error.code`, `error.message` và đôi khi có `error.details`.

### Danh sách thành viên

`GET /api/v1/members` hỗ trợ các query parameter:

- `page`: trang bắt đầu từ `1`, mặc định `1`.
- `limit`: số kết quả mỗi trang, mặc định `20`, tối đa `100`.
- `q`: tìm theo họ tên hoặc mã số sinh viên (`student_id`), tối đa 100 ký tự.
- `department_id`: lọc theo ID ban.
- `role`: `owner`, `exec` hoặc `member`.
- `status`: `pending`, `active`, `left` hoặc `locked`.

Kết quả có `data` và `pagination` (`page`, `limit`, `total`, `total_pages`). Danh sách được sắp xếp ổn định theo họ tên rồi ID. Chi tiết thành viên trả thêm các ban, chức vụ, ngày tạo tài khoản và `attendance_summary` gồm số sự kiện đã đăng ký và đã tham dự.

## Chạy server

Yêu cầu Node.js và một cơ sở dữ liệu PostgreSQL. Từ thư mục `server`, tạo file `.env` với cấu hình tối thiểu:

```dotenv
DATABASE_URL=postgresql://hthien:YOUR_PASSWORD@localhost:5432/blownexus
JWT_SECRET=thay-bang-chuoi-bi-mat-ngau-nhien-dai
PORT=3000
```

Hãy URL-encode các ký tự đặc biệt trong mật khẩu PostgreSQL. Tạo schema theo đúng thứ tự rồi cài dependency và chạy API:

```bash
psql "$DATABASE_URL" -f sql/base_schema.sql
psql "$DATABASE_URL" -f sql/auth_schema.sql
psql "$DATABASE_URL" -f sql/member_indexes.sql
npm install
npm run db:uc12-13
npm start
```

Migration UC12/UC13 tạo `member_leave_requests` (giữ đơn và trạng thái xử lý), `users.status_reason` (lý do khóa) và `users.updated_at`. Duyệt đơn đặt trạng thái thành viên là `left`, tăng `token_version` để token hiện hành hết hiệu lực, đồng thời giữ nguyên dữ liệu ban và lịch sử sự kiện/điểm danh.

Chế độ tự khởi động lại khi phát triển:

```bash
npm run dev
```

`base_schema.sql` tạo các bảng cốt lõi (`users`, `departments`, `department_members`, `events`, `event_registrations`, `notifications`, `device_tokens`). `auth_schema.sql` bổ sung trường phục vụ xác thực và bảng mã đặt lại mật khẩu. Email được chuẩn hóa khi đăng nhập và có unique index trên `lower(email)`, vì vậy email trùng khác chữ hoa/thường không được phép. Nếu cơ sở dữ liệu đã có email trùng theo cách này, cần xử lý dữ liệu trùng trước khi tạo index.

## Tài khoản demo

Sau khi đã áp dụng schema, có thể tạo/cập nhật ba tài khoản demo:

```bash
npm run db:seed:demo
```

Mặc định:

| Vai trò | Email | Mật khẩu |
|---|---|---|
| Thành viên | `member@blownexus.test` | `MemberDemo123!` |
| Ban điều hành | `bcn@blownexus.test` | `BcnDemo123!` |
| Chủ nhiệm | `owner@blownexus.test` | `OwnerDemo123!` |

Có thể đặt `DEMO_MEMBER_PASSWORD`, `DEMO_BCN_PASSWORD` và `DEMO_OWNER_PASSWORD` để thay mật khẩu mặc định. Seed gán role DB `THANH_VIEN`/`BDH`/`CHU_NHIEM` tương ứng. Lệnh không chạy khi `NODE_ENV=production`, trừ khi đặt rõ `DEMO_SEED_ALLOW_PRODUCTION=true`.

## Email đặt lại mật khẩu và ảnh đại diện

Đặt lại mật khẩu chỉ gửi email khi cấu hình SMTP. Các biến tùy chọn:

```dotenv
SMTP_HOST=smtp.example.com
SMTP_PORT=587
SMTP_SECURE=false
SMTP_USER=your-user
SMTP_PASSWORD=your-password
MAIL_FROM=Blow Nexus <noreply@example.com>
```

Nếu thiếu `SMTP_HOST` hoặc `MAIL_FROM`, endpoint quên mật khẩu vẫn trả thông báo chung nhưng email không được gửi. Mã gồm 6 chữ số, có hiệu lực 15 phút, lưu dưới dạng HMAC-SHA-256 và bị khóa sau 5 lần nhập sai.

Ảnh đại diện chỉ nhận JPG/PNG tối đa 2 MB, được lưu trong thư mục `UPLOAD_DIR` (mặc định `server/uploads`) và phục vụ tại `/uploads`. Với triển khai thật, hãy dùng ổ lưu trữ bền vững và đặt `PUBLIC_URL` thành URL công khai của API. Trên Android Emulator, có thể đặt `PUBLIC_URL=http://10.0.2.2:3000`; trên thiết bị thật, dùng địa chỉ LAN của máy chạy server.

## Tích hợp Android và bảo mật

Ứng dụng Android gọi API server; không nhúng `DATABASE_URL` hoặc mật khẩu PostgreSQL vào ứng dụng. Luồng admin hiện chuyển tài khoản có quyền Ban chủ nhiệm sang `MainActivity`, hiển thị tên/email/vai trò từ phiên đăng nhập và cung cấp thao tác đăng xuất. Phiên admin đã lưu cũng mở trực tiếp giao diện quản trị khi khởi chạy ứng dụng. `targetSdk` Android hiện đặt ở 36.

Mật khẩu được băm bằng bcrypt. Access token JWT hết hạn sau 7 ngày; đổi/đặt lại mật khẩu tăng `token_version` để làm mất hiệu lực token cũ. Endpoint đăng nhập và quên mật khẩu giới hạn số lần thử trong bộ nhớ của từng tiến trình, nên khi chạy nhiều instance cần dùng bộ giới hạn dùng chung. Truy vấn SQL dùng tham số hóa; tìm kiếm và phân trang có giới hạn để tránh truy vấn quá tải.

Để chạy bộ Postman, import `../docs/postman/members.postman_collection.json`, đặt `baseUrl` và `adminToken` của tài khoản `owner` hoặc `exec`, rồi chạy collection với cùng cơ sở dữ liệu.
The API server connects to PostgreSQL; Android must call the API server and must never receive the database URL/password. This change uses the existing API JWT authentication. All database values are parameterized. Page size is capped at 100, and stable ordering by name and ID prevents members from shifting unpredictably between pages.

## Attendance QR endpoints

Apply `sql/attendance.sql` once after the shared `events` and `event_registrations` tables exist. It creates the private QR token store, adds `checked_in_at` and `check_in_method` to registrations, and enforces one registration row per event/user. The API checks `events.is_cancelled`; registrations have no `status` column in this schema. Until the actual profile table is mapped, roster/statistics responses identify members by `user_id`.

- `POST /api/v1/events/:id/qr` (owner/exec): request a QR token; the Android admin screen requests `valid_minutes: 0.75` so it expires in 45 seconds. Creating another token revokes the previous token for that event.
- `POST /api/v1/attendance` (active member): redeem the raw QR token. The API checks validity, event cancellation, registration, and existing check-in in a transaction; duplicate attempts return `409 ALREADY_CHECKED_IN`.
- `POST /api/v1/events/:id/attendance/manual` and `GET /api/v1/events/:id/attendance` (owner/exec): record a manual check-in and return the registered roster with present/absent counts.
- `GET /api/v1/me/history` (active member): return the authenticated member's registered events and attendance status.
- `GET /api/v1/stats/events` and `GET /api/v1/stats/members` (owner/exec): return attendance totals and rates, optionally filtered by date.

The Android build defaults to `http://10.0.2.2:3000/api/v1` and event ID `10`. Override them with Gradle properties `API_BASE_URL_DEBUG` or `API_BASE_URL_RELEASE`, and `ATTENDANCE_EVENT_ID` for another device or event. `AuthInterceptor` adds the JWT saved in the encrypted `SessionManager` preferences to authenticated requests.

## Chạy backend rồi kết nối ứng dụng Android (local)

Thực hiện theo thứ tự PostgreSQL → backend → ứng dụng Android. Các bước giả định PostgreSQL đã được cài và đang chạy trên máy phát triển.

### 1. Tạo database và cấu hình backend

Tạo database PostgreSQL tên `blownexus` (ví dụ bằng `createdb blownexus`), rồi tạo `server/.env`:

```dotenv
DATABASE_URL=postgresql://TEN_NGUOI_DUNG:MAT_KHAU@localhost:5432/blownexus
JWT_SECRET=thay-bang-chuoi-bi-mat-ngau-nhien
PORT=3000
```

Thay thông tin kết nối theo cấu hình PostgreSQL trên máy bạn; URL-encode các ký tự đặc biệt trong mật khẩu. Từ thư mục gốc repo, áp dụng schema bằng cùng connection string:

```bash
psql "postgresql://TEN_NGUOI_DUNG:MAT_KHAU@localhost:5432/blownexus" -f server/sql/base_schema.sql
psql "postgresql://TEN_NGUOI_DUNG:MAT_KHAU@localhost:5432/blownexus" -f server/sql/auth_schema.sql
psql "postgresql://TEN_NGUOI_DUNG:MAT_KHAU@localhost:5432/blownexus" -f server/sql/member_indexes.sql
```

Chạy ba file đúng thứ tự. Nếu dùng database hiện có, xử lý các email trùng không phân biệt hoa thường trước khi áp dụng `auth_schema.sql`.

### 2. Tạo tài khoản demo và chạy backend

```bash
cd server
npm install
npm run db:attendance
npm run db:seed:demo
npm run dev
```

Seed và server tự đọc `DATABASE_URL` từ `server/.env`. Server chạy ở cổng `3000`. Mở `http://localhost:3000/health`; phản hồi `{"data":{"status":"ok"}}` xác nhận backend kết nối được PostgreSQL. Tài khoản demo mặc định xem ở bảng mục **Tài khoản demo** phía trên (`member@blownexus.test`, `bcn@blownexus.test`, `owner@blownexus.test`).

### 3. Chạy Android Emulator

Mở thư mục `android` trong Android Studio, chờ Gradle sync hoàn tất, rồi chạy app trên emulator. `android/gradle.properties` đã đặt `API_BASE_URL_DEBUG=http://10.0.2.2:3000/api/v1/`; `10.0.2.2` là địa chỉ để emulator gọi máy tính đang chạy backend. Để tải ảnh đại diện, thêm `PUBLIC_URL=http://10.0.2.2:3000` vào `server/.env` rồi khởi động lại server.

### 4. Chạy trên điện thoại thật

Cho điện thoại và máy tính chạy backend vào cùng mạng Wi-Fi. Lấy IP LAN của máy tính, ví dụ `192.168.1.20`, rồi đổi `API_BASE_URL_DEBUG` trong `android/gradle.properties` thành `http://192.168.1.20:3000/api/v1/`. Đặt `PUBLIC_URL=http://192.168.1.20:3000` trong `server/.env` để ảnh đại diện truy cập được. Mở cổng `3000` qua firewall nếu cần, rồi chạy lại backend và app.

Nếu app không kết nối được, mở `/health` trên máy tính trước, xác nhận server đang chạy ở cổng `3000`, rồi kiểm tra địa chỉ API theo thiết bị. Không dùng `localhost` trong URL API của app: trên app, địa chỉ đó trỏ về chính emulator hoặc điện thoại.
