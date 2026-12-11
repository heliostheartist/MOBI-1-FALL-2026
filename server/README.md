# Blow Nexus API · Members

Express API for Blow Nexus, configured to use PostgreSQL:

- `GET /`: API status landing page and endpoint hints.
- `GET /health`: machine-readable health check.
- `POST /api/v1/auth/login`, `/logout`, `/forgot-password`, `/reset-password` and `PUT /api/v1/auth/change-password`.
- `GET /api/v1/me`, `PUT /api/v1/me` and `POST /api/v1/me/avatar`.

- `GET /api/v1/members`: page/limit, text search (`q` on name or student ID), department, role and status filters.
- `GET /api/v1/members/:id`: member profile, departments and attendance summary.

The API uses the PostgreSQL tables `users`, `departments`, `department_members`, `events`, `event_registrations`, `notifications`, and `device_tokens`. For a new database, run `sql/base_schema.sql`, `sql/auth_schema.sql`, then `sql/member_indexes.sql`, in that order. Existing users need a bcrypt `password_hash` populated before login is available. The reset-email endpoint requires SMTP settings. Avatar files are stored under `UPLOAD_DIR` and served from `/uploads`; configure persistent storage and `PUBLIC_URL` for deployment. The member router maps the database's Vietnamese role and MSSV column names to the API response format.

## Chạy backend rồi kết nối ứng dụng Android (local)

Thực hiện theo thứ tự dưới đây để app gọi được API. Các lệnh giả định PostgreSQL đã được cài và đang chạy trên máy phát triển.

### 1. Tạo database và cấu hình backend

Tạo database PostgreSQL `blownexus` (ví dụ bằng `createdb blownexus`), rồi tạo `server/.env`:

```dotenv
DATABASE_URL=postgresql://TEN_NGUOI_DUNG:MAT_KHAU@localhost:5432/blownexus
JWT_SECRET=thay-bang-chuoi-bi-mat-ngau-nhien
PORT=3000
```

Thay thông tin kết nối cho đúng máy của bạn; URL-encode các ký tự đặc biệt trong mật khẩu. Dùng cùng connection string để áp dụng schema. Từ thư mục gốc repo:

```bash
psql "postgresql://TEN_NGUOI_DUNG:MAT_KHAU@localhost:5432/blownexus" -f server/sql/base_schema.sql
psql "postgresql://TEN_NGUOI_DUNG:MAT_KHAU@localhost:5432/blownexus" -f server/sql/auth_schema.sql
psql "postgresql://TEN_NGUOI_DUNG:MAT_KHAU@localhost:5432/blownexus" -f server/sql/member_indexes.sql
```

Chạy ba file đúng thứ tự. Nếu dùng database hiện có, kiểm tra dữ liệu email trùng không phân biệt hoa thường trước khi áp dụng `auth_schema.sql`.

### 2. Seed tài khoản demo và khởi động backend

```bash
cd server
npm install
npm run db:seed:demo
npm run dev
```

`npm run db:seed:demo` dùng `DATABASE_URL` trong `server/.env`. Khi thành công, server chạy ở cổng `3000`. Mở `http://localhost:3000/health`; nếu nhận được `{"data":{"status":"ok"}}` thì backend và PostgreSQL đã kết nối. Tài khoản demo mặc định là `member@blownexus.test` / `MemberDemo123!` và `bcn@blownexus.test` / `BcnDemo123!`.

### 3. Chạy Android Emulator

Mở thư mục `android` của repo trong Android Studio, đợi Gradle sync hoàn tất, rồi chạy app trên Android Emulator. `android/gradle.properties` đã đặt `API_BASE_URL_DEBUG=http://10.0.2.2:3000/api/v1/`; địa chỉ `10.0.2.2` cho phép emulator truy cập máy tính đang chạy backend. Để tải ảnh đại diện trên emulator, thêm `PUBLIC_URL=http://10.0.2.2:3000` vào `server/.env`, rồi khởi động lại backend.

### 4. Chạy trên điện thoại thật

Đảm bảo điện thoại và máy chạy backend cùng mạng Wi-Fi, lấy địa chỉ LAN của máy tính, ví dụ `192.168.1.20`, rồi cập nhật `API_BASE_URL_DEBUG` trong `android/gradle.properties` thành `http://192.168.1.20:3000/api/v1/`. Đặt `PUBLIC_URL=http://192.168.1.20:3000` trong `server/.env` để URL ảnh đại diện cũng truy cập được. Cho phép kết nối vào cổng `3000` qua firewall nếu cần, sau đó chạy lại backend và app.

Nếu app không kết nối được, kiểm tra `/health` trước trên máy tính, xác nhận server đang chạy ở cổng `3000`, rồi kiểm tra lại địa chỉ API theo loại thiết bị. Android Emulator dùng `10.0.2.2`; điện thoại thật dùng IP LAN của máy chạy backend. Không dùng `localhost` làm host API trong app vì khi đó app sẽ trỏ vào chính emulator/điện thoại.

## Run standalone

1. Set `DATABASE_URL` in `.env` to the PostgreSQL connection string for your database. For local PostgreSQL, use `postgresql://hthien:YOUR_PASSWORD@localhost:5432/blownexus` and URL-encode reserved characters in the password.
2. Set `JWT_SECRET` to the same secret used by the auth service.
3. Run `sql/base_schema.sql`, `sql/auth_schema.sql`, then `sql/member_indexes.sql` in the target database.
4. Install dependencies with `npm install`.
5. Start with `npm start`.
6. To create local demo accounts, run `npm run db:seed:demo`. It creates/updates an active member and a Ban chủ nhiệm (`exec`) account in `Ban Demo`. Credentials default to `member@blownexus.test` / `MemberDemo123!` and `bcn@blownexus.test` / `BcnDemo123!`; set `DEMO_MEMBER_PASSWORD` and `DEMO_BCN_PASSWORD` to override. The command refuses to run with `NODE_ENV=production` unless explicitly overridden.
7. Configure SMTP to enable password reset email. Import `../docs/postman/members.postman_collection.json`, set `baseUrl` and an owner/exec `adminToken`, then run the collection against the shared database.

For Android Emulator avatar links, set `PUBLIC_URL=http://10.0.2.2:3000`; for a physical device, use the server machine's LAN address. Generate a unique random `JWT_SECRET` and keep it private.

The API server connects to PostgreSQL; Android must call the API server and must never receive the database URL/password. Passwords use bcrypt, reset codes are stored as HMAC-SHA-256 hashes with a 15-minute expiry and five-attempt limit, and password changes increment `token_version` to invalidate older JWTs. The login and forgot-password rate limits are in-memory per process; use a shared limiter before running multiple server instances. All database values are parameterized. Page size is capped at 100, and stable ordering by name and ID prevents members from shifting unpredictably between pages.
