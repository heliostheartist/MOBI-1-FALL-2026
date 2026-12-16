# MOBI-1-FALL-2026

## Quy ước đặt tên file giao diện XML

- Giao diện thành viên: thêm tiền tố `tv_` vào đầu tên file, ví dụ `tv_screen.xml`.
- Giao diện quản trị: thêm tiền tố `qt_` vào đầu tên file, ví dụ `qt_screen.xml`.

## Quy ước Git

### Đặt tên nhánh

Dùng chữ thường, `kebab-case`, theo dạng `<loại>/<mô-tả-ngắn>`:

- `feat/<mo-ta>`: thêm tính năng
- `fix/<mo-ta>`: sửa lỗi
- `docs/<mo-ta>`: cập nhật tài liệu
- `refactor/<mo-ta>`: chỉnh cấu trúc mã, không đổi hành vi
- `chore/<mo-ta>`: việc bảo trì khác

Ví dụ: `feat/receipt-upload`, `docs/branch-commit-rules`.

### Nội dung commit

Theo dạng `<loại>(<mã>): <mô tả ngắn>`, dùng cùng các loại ở trên. `<mã>` là mã công việc liên quan. Mô tả bằng động từ, nêu đúng thay đổi và không kết thúc bằng dấu chấm.

Ví dụ: `feat(t1): adding UI xml`, `fix(d4): reject duplicate check-ins`, `docs(readme): update commit convention`.

## Chạy ứng dụng Android với backend local

Để app đăng nhập và gọi API được, khởi động PostgreSQL, backend rồi mới chạy Android.

### 1. Tạo database và cấu hình backend

Cài và khởi động PostgreSQL, tạo database `blownexus`, rồi tạo `server/.env`:

```dotenv
DATABASE_URL=postgresql://TEN_NGUOI_DUNG:MAT_KHAU@localhost:5432/blownexus
JWT_SECRET=chuoi-bi-mat-ngau-nhien-cua-ban
PORT=3000
```

Thay tên người dùng/mật khẩu cho đúng máy của bạn. Từ thư mục gốc repo, tạo các bảng theo thứ tự:

```bash
psql "postgresql://TEN_NGUOI_DUNG:MAT_KHAU@localhost:5432/blownexus" -f server/sql/base_schema.sql
psql "postgresql://TEN_NGUOI_DUNG:MAT_KHAU@localhost:5432/blownexus" -f server/sql/auth_schema.sql
psql "postgresql://TEN_NGUOI_DUNG:MAT_KHAU@localhost:5432/blownexus" -f server/sql/member_indexes.sql
```

### 2. Seed dữ liệu mẫu và chạy backend

```bash
cd server
npm install
npm run db:seed:demo   # tạo tài khoản demo để đăng nhập
npm run dev
```

Backend chạy ở `http://localhost:3000`. Mở `http://localhost:3000/health`; phản hồi `{"data":{"status":"ok"}}` nghĩa là API đã kết nối PostgreSQL.

Ở những lần sau khi chạy dự án, chỉ cần khởi động backend bằng 2 dòng sau:
```bash
cd server
npm run dev
```

Tài khoản demo mặc định:

| Vai trò | Email | Mật khẩu |
|---|---|---|
| Thành viên | `member@blownexus.test` | `MemberDemo123!` |
| Ban điều hành | `bcn@blownexus.test` | `BcnDemo123!` |
| Chủ nhiệm | `owner@blownexus.test` | `OwnerDemo123!` |

### 3. Chạy ứng dụng Android

Mở thư mục `android` bằng Android Studio, đợi Gradle sync, chọn Android Emulator rồi chạy app. URL debug mặc định trong `android/gradle.properties` là `http://10.0.2.2:3000/api/v1/`; `10.0.2.2` giúp emulator gọi backend đang chạy trên máy tính.

Trên điện thoại thật, kết nối điện thoại và máy tính vào cùng Wi-Fi. Đổi `API_BASE_URL_DEBUG` trong `android/gradle.properties` thành `http://<IP-LAN-máy-chạy-backend>:3000/api/v1/`. Không dùng `localhost` trong URL của app vì nó sẽ trỏ vào chính điện thoại/emulator. Đặt thêm `PUBLIC_URL=http://<IP-LAN-máy-chạy-backend>:3000` trong `server/.env` nếu cần tải ảnh đại diện.

Xem hướng dẫn cấu hình đầy đủ, endpoint, email đặt lại mật khẩu và xử lý lỗi kết nối tại [server/README.md](server/README.md#chạy-backend-rồi-kết-nối-ứng-dụng-android-local).
