# Kế hoạch công việc cá nhân — Long

**Dự án:** Blow Nexus    
**Thời gian:** 23/11–17/12/2026    
**Số việc trong danh sách:** 20 (gồm việc giao chung và việc đồng giao nếu có)

## Công việc

| Mã | Hạn | Ưu tiên | Module / UC | Công việc | Phụ thuộc | Tiêu chí hoàn thành | Trạng thái | Ghi chú |
|---|---|---|---|---|---|---|---|---|
| C1 | 23/11/2026 | P1 | Chung / - | Họp khởi động: chốt API.md, quy ước nhánh Git (feature/&lt;module&gt;), cách review PR<br>**Phân công:** Cả nhóm | - | Mỗi người biết module và hạn của mình | Hoàn thành | — |
| L2 | 24/11/2026 | P1 | Nền tảng / - | Viết API.md: endpoint, JSON, mã lỗi 400/401/403/404/409 cho cả nhóm | C1 | Cả nhóm đã đọc và đồng ý; thay đổi phải báo trong nhóm | Hoàn thành | Chậm 2 ngày |
| L1 | 25/11/2026 | P1 | Nền tảng / - | Khởi tạo project Android: XML Layout, ViewBinding, Navigation Component, Material Components | - | App chạy, điều hướng được giữa các màn mẫu, đã push GitHub | Hoàn thành | — |
| L3 | 25/11/2026 | P1 | Nền tảng / - | Backend Express + PostgreSQL: vẽ ERD, tạo bảng users, departments, events, registrations, attendance, notifications, device_tokens | - | Chạy được script tạo DB trên máy mọi người; có file ERD | Hoàn thành | — |
| L4 | 26/11/2026 | P1 | Tài khoản / UC01 | API đăng nhập, JWT, bcrypt, middleware xác thực và phân quyền theo vai trò | L3 | Có token trả 200, không token 401, sai quyền 403 | Chưa bắt đầu | — |
| L5 | 28/11/2026 | P1 | Nền tảng / - | Deploy server có HTTPS để cả nhóm gọi chung | L4 | Cả nhóm gọi được API từ emulator và điện thoại thật | Chưa bắt đầu | — |
| L6 | 28/11/2026 | P1 | Tài khoản / UC01-02 | Màn đăng nhập, đăng xuất, lưu token an toàn trên thiết bị | L1, L4 | Đăng nhập/đăng xuất đúng; đăng xuất xóa token và dữ liệu phiên | Chưa bắt đầu | — |
| L7 | 02/12/2026 | P1 | Tài khoản / UC04-05 | Xem hồ sơ cá nhân và đổi mật khẩu (UI + API) | L6 | Đổi mật khẩu cần nhập đúng mật khẩu cũ | Chưa bắt đầu | — |
| L8 | 04/12/2026 | P2 | Tài khoản / UC06 | Cập nhật số điện thoại và ảnh đại diện | L7 | Sửa và lưu thành công, ảnh hiển thị lại sau khi mở app | Chưa bắt đầu | — |
| L9 | 06/12/2026 | P2 | Tài khoản / UC03 | Quên mật khẩu qua email | L7 | Nhận email và đặt lại được mật khẩu | Chưa bắt đầu | — |
| L10 | 08/12/2026 | P2 | Offline / UC42 | Cache Room cho danh sách sự kiện và thông báo, xem được khi mất mạng | V4, Y5 | Tắt mạng vẫn xem được dữ liệu đã tải; có mạng lại thì đồng bộ | Chưa bắt đầu | — |
| L12 | 11/12/2026 | P1 | Tích hợp / - | Ghép luồng 1 (QR điểm danh) và luồng 2 (tạo sự kiện, thông báo, đăng ký), sửa lỗi tích hợp | V3, Y6, D5 | Hai luồng chạy từ đầu đến cuối trên điện thoại thật | Chưa bắt đầu | — |
| Y10 | 11/12/2026 | P1 | Kiểm thử / - | Chạy 10 lượt kịch bản chính không crash; cho CLB thật dùng thử; khảo sát từ 10 người | Y9 | Không crash; điểm hài lòng ghi nhận | Chưa bắt đầu | — |
| Y11 | 12/12/2026 | P1 | Báo cáo / - | Viết báo cáo kiểm thử<br>**Phân công:** Cả nhóm | Y10 | Báo cáo có số liệu đo và danh sách lỗi đã sửa | Chưa bắt đầu | — |
| Y12 | 12/12/2026 | P1 | Báo cáo / - | Tổng hợp báo cáo cuối: ghép phần từng người, thống nhất định dạng<br>**Phân công:** Cả nhóm | T11, V11, D10, L14, Y11 | Báo cáo đầy đủ, đúng định dạng | Chưa bắt đầu | — |
| C3 | 13/12/2026 | P1 | Demo / - | Tập demo cả nhóm theo kịch bản và slide<br>**Phân công:** Cả nhóm | V9, V10 | Chạy trôi chảy không lỗi | Chưa bắt đầu | — |
| L14 | 14/12/2026 | P1 | Báo cáo / - | Viết phần kiến trúc, ERD, bảo mật cho báo cáo; README GitHub | L3 | Có README hướng dẫn cài và chạy; phần báo cáo nộp cho Vy | Chưa bắt đầu | — |
| L11 | 15/12/2026 | P1 | Quản lý / - | Review và merge PR hằng ngày, xử lý xung đột | - | PR không tồn đọng quá 1 ngày | Chưa bắt đầu | — |
| L13 | 15/12/2026 | P1 | Phát hành / - | Build APK ký, thử trên Android 8.0 và màn hình 5"–6.7" | Y9 | APK cài và chạy ổn định, mở app dưới 10 giây | Chưa bắt đầu | — |
| C4 | 17/12/2026 | P1 | Nộp / - | Báo cáo ngày 17/12<br>**Phân công:** Cả nhóm | Y12, C3 | Hoàn thành | Chưa bắt đầu | — |

## Mốc chung

| Mốc | Ngày | Nội dung | Điều kiện đạt |
|---|---|---|---|
| M1 | 23/11/2026 | Họp khởi động, chốt phạm vi. | Có API.md, quy ước Git, đã bỏ hoặc thêm hẳn chức năng thu chi. |
| M2 | 26/11/2026 | Khung app và API đăng nhập lên GitHub. | Cả nhóm clone về chạy được, gọi được API đăng nhập. |
| M3 | 29/11/2026 | Server deploy HTTPS và toàn bộ UI dữ liệu giả xong. | Mọi màn hình trong Figma đã có bản Compose. |
| M4 | 07/12/2026 | Nối API xong các chức năng P1 cốt lõi. | Từng module chạy với dữ liệu thật. |
| M5 | 11/12/2026 | Feature freeze, ghép xong luồng 1 và 2. | Từ ngày này chỉ sửa lỗi, không thêm tính năng; việc P2 chưa xong thì bỏ. |
| M6 | 11/12/2026 | Kiểm thử xong, báo cáo từng phần xong. | Không còn lỗi nghiêm trọng; mỗi người đã nộp phần báo cáo cho Vy. |
| M7 | 12/12/2026 | APK bản cuối và báo cáo kiểm thử. | APK ổn định trên Android 8.0 trở lên. |
| M8 | 13/12/2026 | Tập demo, video demo và báo cáo cuối ghép xong. | Chạy demo trôi chảy. |
| M9 | 17/12/2026 | Báo cáo. | Nộp/báo cáo đúng hạn. |

## Cập nhật tiến độ

Cập nhật cột **Trạng thái** theo một trong các giá trị: `Chưa bắt đầu`, `Đang làm`, `Hoàn thành` hoặc `Chậm`.
