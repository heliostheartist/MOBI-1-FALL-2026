# Kế hoạch công việc cá nhân — Long

**Dự án:** Blow Nexus  
**Thời gian:** 23/11–17/12/2026  
**Số việc trong danh sách:** 20 (gồm việc giao chung và việc đồng giao nếu có)

## Công việc

### C1 · Chung · hạn 23/11/2026
- **Công việc:** Họp khởi động: chốt API.md, quy ước nhánh Git (feature/<module>), cách review PR
- **Use case:** -
- **Ưu tiên:** P1
- **Phụ thuộc:** -
- **Tiêu chí hoàn thành:** Mỗi người biết module và hạn của mình
- **Trạng thái ban đầu:** Hoàn thành
- **Phân công:** Cả nhóm

### L2 · Nền tảng · hạn 24/11/2026
- **Công việc:** Viết API.md: endpoint, JSON, mã lỗi 400/401/403/404/409 cho cả nhóm
- **Use case:** -
- **Ưu tiên:** P1
- **Phụ thuộc:** C1
- **Tiêu chí hoàn thành:** Cả nhóm đã đọc và đồng ý; thay đổi phải báo trong nhóm
- **Trạng thái ban đầu:** Hoàn thành
- **Ghi chú:** Chậm 2 ngày

### L1 · Nền tảng · hạn 25/11/2026
- **Công việc:** Khởi tạo project Android: XML Layout, ViewBinding, Navigation Component, Material Components
- **Use case:** -
- **Ưu tiên:** P1
- **Phụ thuộc:** -
- **Tiêu chí hoàn thành:** App chạy, điều hướng được giữa các màn mẫu, đã push GitHub
- **Trạng thái ban đầu:** Hoàn thành

### L3 · Nền tảng · hạn 25/11/2026
- **Công việc:** Backend Express + PostgreSQL: vẽ ERD, tạo bảng users, departments, events, registrations, attendance, notifications, device_tokens
- **Use case:** -
- **Ưu tiên:** P1
- **Phụ thuộc:** -
- **Tiêu chí hoàn thành:** Chạy được script tạo DB trên máy mọi người; có file ERD
- **Trạng thái ban đầu:** Hoàn thành

### L4 · Tài khoản · hạn 26/11/2026
- **Công việc:** API đăng nhập, JWT, bcrypt, middleware xác thực và phân quyền theo vai trò
- **Use case:** UC01
- **Ưu tiên:** P1
- **Phụ thuộc:** L3
- **Tiêu chí hoàn thành:** Có token trả 200, không token 401, sai quyền 403
- **Trạng thái ban đầu:** Chưa bắt đầu

### L5 · Nền tảng · hạn 28/11/2026
- **Công việc:** Deploy server có HTTPS để cả nhóm gọi chung
- **Use case:** -
- **Ưu tiên:** P1
- **Phụ thuộc:** L4
- **Tiêu chí hoàn thành:** Cả nhóm gọi được API từ emulator và điện thoại thật
- **Trạng thái ban đầu:** Chưa bắt đầu

### L6 · Tài khoản · hạn 28/11/2026
- **Công việc:** Màn đăng nhập, đăng xuất, lưu token an toàn trên thiết bị
- **Use case:** UC01-02
- **Ưu tiên:** P1
- **Phụ thuộc:** L1, L4
- **Tiêu chí hoàn thành:** Đăng nhập/đăng xuất đúng; đăng xuất xóa token và dữ liệu phiên
- **Trạng thái ban đầu:** Chưa bắt đầu

### L7 · Tài khoản · hạn 02/12/2026
- **Công việc:** Xem hồ sơ cá nhân và đổi mật khẩu (UI + API)
- **Use case:** UC04-05
- **Ưu tiên:** P1
- **Phụ thuộc:** L6
- **Tiêu chí hoàn thành:** Đổi mật khẩu cần nhập đúng mật khẩu cũ
- **Trạng thái ban đầu:** Chưa bắt đầu

### L8 · Tài khoản · hạn 04/12/2026
- **Công việc:** Cập nhật số điện thoại và ảnh đại diện
- **Use case:** UC06
- **Ưu tiên:** P2
- **Phụ thuộc:** L7
- **Tiêu chí hoàn thành:** Sửa và lưu thành công, ảnh hiển thị lại sau khi mở app
- **Trạng thái ban đầu:** Chưa bắt đầu

### L9 · Tài khoản · hạn 06/12/2026
- **Công việc:** Quên mật khẩu qua email
- **Use case:** UC03
- **Ưu tiên:** P2
- **Phụ thuộc:** L7
- **Tiêu chí hoàn thành:** Nhận email và đặt lại được mật khẩu
- **Trạng thái ban đầu:** Chưa bắt đầu

### L10 · Offline · hạn 08/12/2026
- **Công việc:** Cache Room cho danh sách sự kiện và thông báo, xem được khi mất mạng
- **Use case:** UC42
- **Ưu tiên:** P2
- **Phụ thuộc:** V4, Y5
- **Tiêu chí hoàn thành:** Tắt mạng vẫn xem được dữ liệu đã tải; có mạng lại thì đồng bộ
- **Trạng thái ban đầu:** Chưa bắt đầu

### L12 · Tích hợp · hạn 11/12/2026
- **Công việc:** Ghép luồng 1 (QR điểm danh) và luồng 2 (tạo sự kiện, thông báo, đăng ký), sửa lỗi tích hợp
- **Use case:** -
- **Ưu tiên:** P1
- **Phụ thuộc:** V3, Y6, D5
- **Tiêu chí hoàn thành:** Hai luồng chạy từ đầu đến cuối trên điện thoại thật
- **Trạng thái ban đầu:** Chưa bắt đầu

### Y10 · Kiểm thử · hạn 11/12/2026
- **Công việc:** Chạy 10 lượt kịch bản chính không crash; cho CLB thật dùng thử; khảo sát từ 10 người
- **Use case:** -
- **Ưu tiên:** P1
- **Phụ thuộc:** Y9
- **Tiêu chí hoàn thành:** Không crash; điểm hài lòng ghi nhận
- **Trạng thái ban đầu:** Chưa bắt đầu

### Y11 · Báo cáo · hạn 12/12/2026
- **Công việc:** Viết báo cáo kiểm thử
- **Use case:** -
- **Ưu tiên:** P1
- **Phụ thuộc:** Y10
- **Tiêu chí hoàn thành:** Báo cáo có số liệu đo và danh sách lỗi đã sửa
- **Trạng thái ban đầu:** Chưa bắt đầu
- **Phân công:** Cả nhóm

### Y12 · Báo cáo · hạn 12/12/2026
- **Công việc:** Tổng hợp báo cáo cuối: ghép phần từng người, thống nhất định dạng
- **Use case:** -
- **Ưu tiên:** P1
- **Phụ thuộc:** T11, V11, D10, L14, Y11
- **Tiêu chí hoàn thành:** Báo cáo đầy đủ, đúng định dạng
- **Trạng thái ban đầu:** Chưa bắt đầu
- **Phân công:** Cả nhóm

### C3 · Demo · hạn 13/12/2026
- **Công việc:** Tập demo cả nhóm theo kịch bản và slide
- **Use case:** -
- **Ưu tiên:** P1
- **Phụ thuộc:** V9, V10
- **Tiêu chí hoàn thành:** Chạy trôi chảy không lỗi
- **Trạng thái ban đầu:** Chưa bắt đầu
- **Phân công:** Cả nhóm

### L14 · Báo cáo · hạn 14/12/2026
- **Công việc:** Viết phần kiến trúc, ERD, bảo mật cho báo cáo; README GitHub
- **Use case:** -
- **Ưu tiên:** P1
- **Phụ thuộc:** L3
- **Tiêu chí hoàn thành:** Có README hướng dẫn cài và chạy; phần báo cáo nộp cho Vy
- **Trạng thái ban đầu:** Chưa bắt đầu

### L11 · Quản lý · hạn 15/12/2026
- **Công việc:** Review và merge PR hằng ngày, xử lý xung đột
- **Use case:** -
- **Ưu tiên:** P1
- **Phụ thuộc:** -
- **Tiêu chí hoàn thành:** PR không tồn đọng quá 1 ngày
- **Trạng thái ban đầu:** Chưa bắt đầu

### L13 · Phát hành · hạn 15/12/2026
- **Công việc:** Build APK ký, thử trên Android 8.0 và màn hình 5"–6.7"
- **Use case:** -
- **Ưu tiên:** P1
- **Phụ thuộc:** Y9
- **Tiêu chí hoàn thành:** APK cài và chạy ổn định, mở app dưới 10 giây
- **Trạng thái ban đầu:** Chưa bắt đầu

### C4 · Nộp · hạn 17/12/2026
- **Công việc:** Báo cáo ngày 17/12
- **Use case:** -
- **Ưu tiên:** P1
- **Phụ thuộc:** Y12, C3
- **Tiêu chí hoàn thành:** Hoàn thành
- **Trạng thái ban đầu:** Chưa bắt đầu
- **Phân công:** Cả nhóm

## Mốc chung

- **M1 · 23/11/2026:** Họp khởi động, chốt phạm vi. Điều kiện đạt: Có API.md, quy ước Git, đã bỏ hoặc thêm hẳn chức năng thu chi.
- **M2 · 26/11/2026:** Khung app và API đăng nhập lên GitHub. Điều kiện đạt: Cả nhóm clone về chạy được, gọi được API đăng nhập.
- **M3 · 29/11/2026:** Server deploy HTTPS và toàn bộ UI dữ liệu giả xong. Điều kiện đạt: Mọi màn hình trong Figma đã có bản Compose.
- **M4 · 07/12/2026:** Nối API xong các chức năng P1 cốt lõi. Điều kiện đạt: Từng module chạy với dữ liệu thật.
- **M5 · 11/12/2026:** Feature freeze, ghép xong luồng 1 và 2. Điều kiện đạt: Từ ngày này chỉ sửa lỗi, không thêm tính năng; việc P2 chưa xong thì bỏ.
- **M6 · 11/12/2026:** Kiểm thử xong, báo cáo từng phần xong. Điều kiện đạt: Không còn lỗi nghiêm trọng; mỗi người đã nộp phần báo cáo cho Vy.
- **M7 · 12/12/2026:** APK bản cuối và báo cáo kiểm thử. Điều kiện đạt: APK ổn định trên Android 8.0 trở lên.
- **M8 · 13/12/2026:** Tập demo, video demo và báo cáo cuối ghép xong. Điều kiện đạt: Chạy demo trôi chảy.
- **M9 · 17/12/2026:** Báo cáo. Điều kiện đạt: Nộp/báo cáo đúng hạn.

## Cập nhật tiến độ

Đổi trạng thái bên dưới từng việc khi cập nhật: `Chưa bắt đầu`, `Đang làm`, `Hoàn thành` hoặc `Chậm`.
