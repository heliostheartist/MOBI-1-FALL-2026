# Kế hoạch công việc — Long

**Dự án:** Blow Nexus  
**Kỳ kế hoạch:** 23/11–17/12/2026  
**Phạm vi cá nhân:** 21 dòng gồm việc chung và việc phối hợp  
**Tiến độ theo workbook ngày 05/12/2026:** 7 hoàn thành · 4 đang làm · 10 chưa bắt đầu  
**Ưu tiên:** 18 việc P1 · 3 việc P2 (P2 là phần cắt trước nếu trễ)

## Công việc

| Hạn | Mã · phân hệ / UC | Công việc & đối chiếu UI | Phụ thuộc | Hoàn tất khi | Tiến độ · ghi chú |
|---|---|---|---|---|---|
| 23/11/2026 | **C1** · Chung / - | Họp khởi động: chốt API.md, quy ước nhánh Git (feature/`<module>`), cách review PR | - | Mỗi người biết module và hạn của mình | Hoàn thành · P1 |
| 24/11/2026 | **L2** · Nền tảng / - | Viết API.md: endpoint, JSON, mã lỗi 400/401/403/404/409 cho cả nhóm<br>**Ghi chú:** Chậm 2 ngày | C1 | Cả nhóm đã đọc và đồng ý; thay đổi phải báo trong nhóm | Hoàn thành · P1 |
| 25/11/2026 | **L1** · Nền tảng / - | Khởi tạo project Android: XML Layout, ViewBinding, Navigation Component, Material Components<br>**UI:** TV-01 | - | App chạy, điều hướng được giữa các màn mẫu, đã push GitHub | Hoàn thành · P1 |
| 25/11/2026 | **L3** · Nền tảng / - | Backend Express + PostgreSQL: vẽ ERD, tạo bảng users, departments, events, registrations, attendance, notifications, device_tokens | - | Chạy được script tạo DB trên máy mọi người; có file ERD | Hoàn thành · P1 |
| 26/11/2026 | **L4** · Tài khoản / UC01 | API đăng nhập, JWT, bcrypt, middleware xác thực và phân quyền theo vai trò | L3 | Có token trả 200, không token 401, sai quyền 403 | Hoàn thành · P1 |
| 28/11/2026 | **L5** · Nền tảng / - | Deploy server có HTTPS để cả nhóm gọi chung | L4 | Cả nhóm gọi được API từ emulator và điện thoại thật | Hoàn thành · P1 |
| 28/11/2026 | **L6** · Tài khoản / UC01-02 | Màn đăng nhập, đăng xuất, lưu token an toàn trên thiết bị<br>**UI:** TV-01, TV-02, QT-09 | L1, L4 | Đăng nhập/đăng xuất đúng; đăng xuất xóa token và dữ liệu phiên | Hoàn thành · P1 |
| 02/12/2026 | **L7** · Tài khoản / UC04-05 | Xem hồ sơ cá nhân và đổi mật khẩu (UI + API)<br>**UI:** TV-10<br>**Ghi chú:** Màn Hồ sơ cá nhân & Đổi mật khẩu đã chốt UI (màn 10) | L6 | Đổi mật khẩu cần nhập đúng mật khẩu cũ | Đang làm · P1 |
| 04/12/2026 | **L8** · Tài khoản / UC06 | Cập nhật số điện thoại và ảnh đại diện<br>**UI:** TV-10<br>**Ghi chú:** Đã có nút "Chỉnh sửa hồ sơ" trên màn 10; đang nối API | L7 | Sửa và lưu thành công, ảnh hiển thị lại sau khi mở app | Đang làm · P2 |
| 06/12/2026 | **L9** · Tài khoản / UC03 | Quên mật khẩu qua email<br>**UI:** TV-03<br>**Ghi chú:** Đã hoàn thiện UI Quên mật khẩu (màn 03); đang ghép gửi mail | L7 | Nhận email và đặt lại được mật khẩu | Đang làm · P2 |
| 07/12/2026 | **L15** · Tài khoản / UC13, UC19-20 | Dựng UI XML (dữ liệu giả) các màn mới: QT-18 Tài khoản Chủ nhiệm, QT-21 Xác nhận khóa tài khoản<br>**UI:** QT-18, QT-21<br>**Ghi chú:** Màn QT-18, QT-21 (2 màn). Chia đều 11 màn mới: Long 2, Thiên 2, Vân Anh 2, Vy 2, Đạt 3 | L1 | UI khớp Figma; QT-18 mở được QT-23, QT-21 quay lại QT-19 | Chưa bắt đầu · P1 |
| 08/12/2026 | **L10** · Offline / UC42 | Cache Room cho danh sách sự kiện và thông báo, xem được khi mất mạng<br>**Ghi chú:** Tùy chọn P2 (không bắt buộc trên UI chính) | V4, Y5 | Tắt mạng vẫn xem được dữ liệu đã tải; có mạng lại thì đồng bộ | Chưa bắt đầu · P2 |
| 11/12/2026 | **L12** · Tích hợp / - | Ghép luồng 1 (QR điểm danh) và luồng 2 (tạo sự kiện, thông báo, đăng ký), sửa lỗi tích hợp | V3, Y6, D5 | Hai luồng chạy từ đầu đến cuối trên điện thoại thật | Chưa bắt đầu · P1 |
| 11/12/2026 | **Y10** · Kiểm thử / - | Chạy 10 lượt kịch bản chính không crash; cho CLB thật dùng thử; khảo sát từ 10 người | Y9 | Không crash; điểm hài lòng ghi nhận | Chưa bắt đầu · P1 |
| 12/12/2026 | **Y11** · Báo cáo / - | Viết báo cáo kiểm thử | Y10 | Báo cáo có số liệu đo và danh sách lỗi đã sửa | Chưa bắt đầu · P1 |
| 12/12/2026 | **Y12** · Báo cáo / - | Tổng hợp báo cáo cuối: ghép phần từng người, thống nhất định dạng | T11, V11, D10, L14, Y11 | Báo cáo đầy đủ, đúng định dạng | Chưa bắt đầu · P1 |
| 13/12/2026 | **C3** · Demo / - | Tập demo cả nhóm theo kịch bản và slide | V9, V10 | Chạy trôi chảy không lỗi | Chưa bắt đầu · P1 |
| 14/12/2026 | **L14** · Báo cáo / - | Viết phần kiến trúc, ERD, bảo mật cho báo cáo; README GitHub | L3 | Có README hướng dẫn cài và chạy; phần báo cáo nộp cho Vy | Chưa bắt đầu · P1 |
| 15/12/2026 | **L11** · Quản lý / - | Review và merge PR hằng ngày, xử lý xung đột | - | PR không tồn đọng quá 1 ngày | Đang làm · P1 |
| 15/12/2026 | **L13** · Phát hành / - | Build APK ký, thử trên Android 8.0 và màn hình 5"–6.7" | Y9 | APK cài và chạy ổn định, mở app dưới 10 giây | Chưa bắt đầu · P1 |
| 17/12/2026 | **C4** · Nộp / - | Báo cáo ngày 17/12 | Y12, C3 | Hoàn thành | Chưa bắt đầu · P1 |

## Màn hình UI phụ trách

Danh sách dưới đây ghép theo sheet **Đối chiếu màn hình UI**; việc dùng chung có thể xuất hiện ở nhiều kế hoạch cá nhân.

| ID / màn | Module · liên quan | Đối chiếu & luồng | Trạng thái UI |
|---|---|---|---|
| **TV-01** · 01 · Chào mừng.png | Tài khoản · L1, L6 | Chào mừng (Splash / Onboarding)<br>Nút Đăng nhập điều hướng sang màn 02 | Đã có UI |
| **TV-02** · 02 · Đăng nhập.png | Tài khoản · UC01 / L6 | Đăng nhập Thành viên<br>Email, mật khẩu, Quên mật khẩu, chuyển sang Đăng nhập BCN (màn 19) | Đã có UI |
| **TV-03** · 03 · Quên mật khẩu.png | Tài khoản · UC03 / L9 | Quên mật khẩu<br>Nhập email nhận hướng dẫn, đếm ngược gửi lại 60s<br>**Luồng:** Sau gửi email hiển thị trạng thái đã gửi; có đường quay lại TV-02 đăng nhập. | Đã có UI |
| **TV-10** · 10 · Hồ sơ cá nhân.png | Tài khoản & Điểm danh · UC04-06, UC33 / L7, L8, D7 | Cá nhân & Lịch sử tham gia<br>Thẻ thành viên, số buổi tham gia, % chuyên cần, sửa hồ sơ, lịch sử, đổi MK, đăng xuất<br>**Luồng:** Nhóm thao tác Sửa hồ sơ, Đổi mật khẩu, Lịch sử và Đăng xuất; dùng mẫu form/nút Lưu-Hủy nhất quán. Từ hồ sơ mở TV-11 gửi đơn rời CLB; xem trạng thái ở TV-12. | Đã có UI |
| **QT-09** · 9 · Đăng nhập ban chủ nhiệm.png | Tài khoản · UC01 / L6 | Đăng nhập Ban chủ nhiệm<br>Cổng đăng nhập riêng cho tài khoản được cấp quyền BCN | Đã có UI |
| **QT-18** · 18 . Tài khoản Chủ nhiệm.png | Tài khoản / Phân quyền · UC19-20 / T8, T9, L15 | Tài khoản Chủ nhiệm<br>Khu vực tài khoản Chủ nhiệm và lối vào chức năng chuyển giao.<br>**Luồng:** Chỉ Chủ nhiệm hiện tại được bắt đầu flow QT-23; xác nhận danh tính/quyền trước khi tiếp tục. UI: Long phụ trách màn tài khoản; Thiên rà lại quyền Chủ nhiệm trước khi nối UC20. | Đã có UI |
| **QT-21** · 21 · Xác nhận khóa tài khoản.png | Thành viên · UC13 / V6, L15 | Xác nhận khóa tài khoản<br>Xác nhận trước khi khóa tài khoản thành viên.<br>**Luồng:** Từ QT-19 mở xác nhận; cảnh báo hệ quả và quay lại QT-19 sau khi xử lý. UI: Long dựng xác nhận khóa; kiểm tra cùng Vân Anh về quyền và lịch sử thành viên theo UC13. | Đã có UI |

## Mốc chung

| Mốc | Ngày | Nội dung | Điều kiện đạt |
|---|---|---|---|
| M1 | 23/11/2026 (Thứ Hai) | Họp khởi động | Có API.md, quy ước Git, phạm vi đã bỏ phần thu chi |
| M2 | 26/11/2026 (Thứ Năm) | Khung app và API đăng nhập lên GitHub | Cả nhóm clone về chạy được, gọi được API đăng nhập |
| M3 | 29/11/2026 (Chủ nhật) | Server deploy HTTPS và toàn bộ UI dữ liệu giả xong | 38/38 màn hình Figma đã xuất bản thiết kế (13 màn Thành viên, 25 màn Quản trị); kiểm tra XML khớp phiên bản mới; lưu ý đồng bộ nhãn Ban Nhân sự/Kỹ thuật ở QT-10. |
| M4 | 07/12/2026 (Thứ Hai) | Nối API xong các chức năng P1 cốt lõi | Từng module chạy với dữ liệu thật |
| M5 | 11/12/2026 (Thứ Sáu) | Feature freeze, ghép xong luồng 1 và 2 | Từ ngày này chỉ sửa lỗi, không thêm tính năng; việc P2 chưa xong thì bỏ |
| M6 | 11/12/2026 (Thứ Sáu) | Kiểm thử xong, báo cáo từng phần xong | Không còn lỗi nghiêm trọng; mỗi người đã nộp phần báo cáo cho Vy |
| M7 | 12/12/2026 (Thứ Bảy) | APK bản cuối và báo cáo kiểm thử | APK ổn định trên Android 8.0 trở lên |
| M8 | 13/12/2026 (Chủ nhật) | Tập demo, video demo và báo cáo cuối ghép xong | Chạy demo trôi chảy |
| M9 | 17/12/2026 (Thứ Năm) | Báo cáo | Nộp/báo cáo đúng hạn |

## Quy ước cập nhật

Trạng thái và ghi chú được lấy từ workbook. Khi cập nhật tiến độ, giữ các giá trị `Chưa bắt đầu`, `Đang làm`, `Hoàn thành` hoặc `Chậm`; trước khi đổi UI, đối chiếu màn hình Figma được ghi trong cột **UI** và bảng màn hình ở trên.
