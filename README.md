# MOBI-1-FALL-2026

# Quy ước đặt tên file giao diện XML

- Giao diện thành viên: thêm tiền tố `tv_` vào đầu tên file, ví dụ `tv_screen.xml`.
- Giao diện quản trị: thêm tiền tố `qt_` vào đầu tên file, ví dụ `qt_screen.xml`.

# Quy ước Git

## Đặt tên nhánh

Dùng chữ thường, `kebab-case`, theo dạng `<loại>/<mô-tả-ngắn>`:

- `feat/<mo-ta>`: thêm tính năng
- `fix/<mo-ta>`: sửa lỗi
- `docs/<mo-ta>`: cập nhật tài liệu
- `refactor/<mo-ta>`: chỉnh cấu trúc mã, không đổi hành vi
- `chore/<mo-ta>`: việc bảo trì khác

Ví dụ: `feat/receipt-upload`, `docs/branch-commit-rules`.

## Nội dung commit

Theo dạng `<loại>(<mã>): <mô tả ngắn>`, dùng cùng các loại ở trên. `<mã>` là mã công việc liên quan. Mô tả bằng động từ, nêu đúng thay đổi và không kết thúc bằng dấu chấm.

Ví dụ: `feat(t1): adding UI xml`, `fix(d4): reject duplicate check-ins`, `docs(readme): update commit convention`.

## Chạy ứng dụng Android với backend local

Để đăng nhập và dùng các chức năng gọi API, cần chạy PostgreSQL, backend rồi mới chạy ứng dụng Android:

1. Tạo database PostgreSQL tên `blownexus`, rồi cấu hình `DATABASE_URL` và `JWT_SECRET` trong `server/.env` (xem hướng dẫn chi tiết tại [server/README.md](server/README.md)).
2. Khởi tạo bảng theo thứ tự `server/sql/base_schema.sql`, `server/sql/auth_schema.sql`, `server/sql/member_indexes.sql`; sau đó cài dependency, tạo tài khoản demo và khởi động backend.
3. Mở `http://localhost:3000/health` để kiểm tra backend trả trạng thái `ok`.
4. Mở thư mục `android` bằng Android Studio, chờ Gradle sync, rồi chạy cấu hình app trên emulator. Debug URL mặc định đã trỏ tới `http://10.0.2.2:3000/api/v1/` để emulator gọi backend trên máy tính.

Nếu chạy trên điện thoại thật, đặt `API_BASE_URL_DEBUG` trong `android/gradle.properties` thành `http://<IP-LAN-máy-chạy-backend>:3000/api/v1/`; điện thoại và máy chạy backend cần cùng mạng. Có thể đăng nhập bằng tài khoản demo sau khi seed database. Xem lệnh cụ thể, cách cấu hình thiết bị thật và xử lý sự cố ở [hướng dẫn backend](server/README.md#chạy-backend-rồi-kết-nối-ứng-dụng-android-local).
