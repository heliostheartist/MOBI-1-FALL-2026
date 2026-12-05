# Kế hoạch công việc — Cả nhóm

**Dự án:** Blow Nexus  
**Kỳ kế hoạch:** 23/11–17/12/2026  
**Nguồn:** hai sheet “Công việc” và “Đối chiếu màn hình UI” trong `plan_v3.xlsx`  
**Ảnh chụp tiến độ workbook:** 05/12/2026

## Tóm tắt

Workbook ghi nhận **66 đầu việc**, trong đó 61 P1 và 5 P2. Trạng thái: 19 hoàn thành, 10 đang làm, 37 chưa bắt đầu, 0 chậm.
| Thành viên | Việc được giao* | Vai trò chính |
|---|---:|---|
| Long | 16 | Nền tảng, tài khoản, tích hợp, phát hành |
| Thiên | 13 | Thành viên, ban, phân quyền |
| Vân Anh | 13 | Sự kiện, thành viên rời CLB/khóa, demo |
| Đạt | 12 | Điểm danh QR, thống kê |
| Vy | 9 | FCM, thông báo, trang chủ, kiểm thử |

*Việc đồng giao được tính cho từng người; việc “Cả nhóm” được liệt kê riêng trong bảng công việc và không cộng vào số cá nhân.

## Toàn bộ công việc
| Hạn | Mã · phân hệ / UC | Công việc & đối chiếu UI | Phụ thuộc | Hoàn tất khi | Tiến độ · ghi chú |
|---|---|---|---|---|---|
| 23/11/2026 | **C1** · Chung / - | Họp khởi động: chốt API.md, quy ước nhánh Git (feature/`<module>`), cách review PR | - | Mỗi người biết module và hạn của mình | Hoàn thành · P1 |
| 24/11/2026 | **L2** · Nền tảng / - | Viết API.md: endpoint, JSON, mã lỗi 400/401/403/404/409 cho cả nhóm<br>**Ghi chú:** Chậm 2 ngày | C1 | Cả nhóm đã đọc và đồng ý; thay đổi phải báo trong nhóm | Hoàn thành · P1 |
| 25/11/2026 | **L1** · Nền tảng / - | Khởi tạo project Android: XML Layout, ViewBinding, Navigation Component, Material Components<br>**UI:** TV-01 | - | App chạy, điều hướng được giữa các màn mẫu, đã push GitHub | Hoàn thành · P1 |
| 25/11/2026 | **L3** · Nền tảng / - | Backend Express + PostgreSQL: vẽ ERD, tạo bảng users, departments, events, registrations, attendance, notifications, device_tokens | - | Chạy được script tạo DB trên máy mọi người; có file ERD | Hoàn thành · P1 |
| 26/11/2026 | **L4** · Tài khoản / UC01 | API đăng nhập, JWT, bcrypt, middleware xác thực và phân quyền theo vai trò | L3 | Có token trả 200, không token 401, sai quyền 403 | Hoàn thành · P1 |
| 27/11/2026 | **D2** · Điểm danh / UC29-30 | Thử nghiệm kỹ thuật trên máy thật: CameraX + ML Kit quét QR (kèm đèn flash), ZXing tạo QR<br>**UI:** TV-07 | - | Quét được mã QR trên điện thoại thật, xin quyền camera đúng | Hoàn thành · P1 |
| 27/11/2026 | **T1** · Thành viên / UC07-11 | Dựng UI XML từ Figma (dữ liệu giả): danh sách thành viên theo ban, tìm kiếm theo tên/MSSV, xem chi tiết<br>**UI:** QT-02, QT-10, QT-11<br>**Ghi chú:** Khớp màn 12, 20, 21 (lưu ý: màn 20 tiêu đề Ban Nhân sự nhưng subtext ghi ban Kỹ thuật — cần sửa text) | L1 | UI khớp Figma, điều hướng đủ các màn | Hoàn thành · P1 |
| 28/11/2026 | **D1** · Điểm danh / UC29-40 | Dựng UI XML (dữ liệu giả): mở mã QR điểm danh (countdown 45s), quét QR + bật flash, điểm danh thành công, theo dõi điểm danh (Có mặt/Chưa có mặt), thống kê<br>**UI:** TV-07, TV-08, QT-05, QT-06, QT-08, QT-14<br>**Ghi chú:** Khớp màn 07, 08, 15, 16, 18 | L1 | UI khớp Figma | Hoàn thành · P1 |
| 28/11/2026 | **L5** · Nền tảng / - | Deploy server có HTTPS để cả nhóm gọi chung | L4 | Cả nhóm gọi được API từ emulator và điện thoại thật | Hoàn thành · P1 |
| 28/11/2026 | **L6** · Tài khoản / UC01-02 | Màn đăng nhập, đăng xuất, lưu token an toàn trên thiết bị<br>**UI:** TV-01, TV-02, QT-09 | L1, L4 | Đăng nhập/đăng xuất đúng; đăng xuất xóa token và dữ liệu phiên | Hoàn thành · P1 |
| 28/11/2026 | **V1** · Sự kiện / UC21-28 | Dựng UI XML (dữ liệu giả): danh sách sự kiện (Sắp diễn ra/Đang diễn ra/Đã kết thúc), tìm kiếm, chi tiết, form tạo sự kiện, màn quản lý sự kiện BCN<br>**UI:** TV-05, TV-06, QT-04, QT-13, QT-14<br>**Ghi chú:** Khớp màn 05, 06, 14, 24, 25 | L1 | UI khớp Figma | Hoàn thành · P1 |
| 28/11/2026 | **Y1** · Thông báo / UC38 | Tạo project Firebase, cấu hình FCM, API lưu FCM token khi đăng nhập (bảng device_tokens) | L3 | Token của thiết bị được lưu ở server sau khi đăng nhập | Hoàn thành · P1 |
| 28/11/2026 | **Y2** · Thông báo / UC34-41 | Dựng UI XML (dữ liệu giả): bảng tin thông báo (Tất cả/Chưa đọc), soạn thông báo, lịch sử gửi, chi tiết, gửi thành công, trang chủ & tổng quan CLB<br>**UI:** TV-04, TV-09, QT-01, QT-07, QT-15, QT-16, QT-17<br>**Ghi chú:** Khớp màn 04, 09, 11, 17, 26, 27, 28 | L1 | UI khớp Figma | Hoàn thành · P1 |
| 29/11/2026 | **T2** · Ban / UC14-19 | Dựng UI XML (dữ liệu giả): danh sách ban, nút + Tạo ban, phân quyền vai trò hệ thống (Thành viên, Trưởng ban, Ban điều hành)<br>**UI:** QT-03, QT-12<br>**Ghi chú:** Khớp màn 13, 23 (tổng 128 TV, 4 ban chuyên môn) | L1 | UI khớp Figma | Hoàn thành · P1 |
| 01/12/2026 | **T3** · Thành viên / UC07-11 | API thành viên: danh sách phân trang theo ban, tìm theo tên/MSSV, lọc vai trò/trạng thái, chi tiết<br>**Ghi chú:** Chậm 1 ngày so với 01/12 | L3, L4 | Test Postman đạt; tìm kiếm nhanh với 500 bản ghi thử | Hoàn thành · P1 |
| 02/12/2026 | **D3** · Điểm danh / UC29 | API tạo & tái tạo mã QR cho sự kiện: token ngẫu nhiên có hiệu lực ngắn (45s) (POST /events/{id}/qr)<br>**UI:** QT-05 | L3, V2 | Token hết hạn thì bị từ chối | Hoàn thành · P1 |
| 02/12/2026 | **L7** · Tài khoản / UC04-05 | Xem hồ sơ cá nhân và đổi mật khẩu (UI + API)<br>**UI:** TV-10<br>**Ghi chú:** Màn Hồ sơ cá nhân & Đổi mật khẩu đã chốt UI (màn 10) | L6 | Đổi mật khẩu cần nhập đúng mật khẩu cũ | Đang làm · P1 |
| 02/12/2026 | **V2** · Sự kiện / UC21-25 | API sự kiện: tạo, sửa, hủy, danh sách (sắp diễn ra, đang diễn ra, đã kết thúc), chi tiết<br>**UI:** QT-04 | L3, L4 | Tạo sự kiện trong dưới 2 phút | Hoàn thành · P1 |
| 03/12/2026 | **T4** · Thành viên / UC07-11 | Nối app với API thành viên (Retrofit, ViewModel, Repository) | T1, T3 | Thêm một thành viên trong dưới 1 phút | Đang làm · P1 |
| 03/12/2026 | **Y3** · Thông báo / UC34-35 | Service gửi FCM phía server: gửi toàn CLB (128 TV), theo ban, theo người (dùng chung cho Vân Anh) | Y1 | Gọi được hàm gửi từ module khác | Hoàn thành · P1 |
| 04/12/2026 | **L8** · Tài khoản / UC06 | Cập nhật số điện thoại và ảnh đại diện<br>**UI:** TV-10<br>**Ghi chú:** Đã có nút "Chỉnh sửa hồ sơ" trên màn 10; đang nối API | L7 | Sửa và lưu thành công, ảnh hiển thị lại sau khi mở app | Đang làm · P2 |
| 04/12/2026 | **T5** · Thành viên / UC11 | Trạng thái thành viên (Đang hoạt động, chờ duyệt, đã rời) và chặn quyền truy cập tính năng quản trị | T3, L4 | Thành viên chưa duyệt gọi API sự kiện/điểm danh nhận 403 | Đang làm · P1 |
| 04/12/2026 | **T6** · Ban / UC14-16 | API + app: tạo ban (+ Tạo ban), sửa thông tin ban | T2, L4 | CRUD ban chạy trên app | Đang làm · P1 |
| 04/12/2026 | **V3** · Sự kiện / UC26-28 | API đăng ký tham gia, hủy đăng ký, giới hạn sức chứa (VD: 42/60 chỗ), hạn đăng ký | V2 | Hết chỗ hoặc đăng ký trùng trả 409; chỉ hủy được trước giờ bắt đầu | Hoàn thành · P1 |
| 05/12/2026 | **D4** · Điểm danh / UC30 | API điểm danh: kiểm tra token, đã đăng ký trước, chống trùng (201 khi hợp lệ, 409 khi trùng) | D3, V3 | Điểm danh hai lần trả 409 | Đang làm · P1 |
| 05/12/2026 | **V4** · Sự kiện / UC21-28 | Nối app với API sự kiện (ViewModel, Repository) cho cả luồng Thành viên & BCN | V1, V2, V3 | Thành viên đăng ký trong tối đa 3 thao tác | Đang làm · P1 |
| 05/12/2026 | **Y4** · Thông báo / UC34-37 | API thông báo: tạo, chọn nhóm nhận, tùy chọn gửi thông báo đẩy, danh sách mới nhất trước, đánh dấu tất cả đã đọc | L4, Y3 | Test Postman đạt | Đang làm · P1 |
| 06/12/2026 | **L9** · Tài khoản / UC03 | Quên mật khẩu qua email<br>**UI:** TV-03<br>**Ghi chú:** Đã hoàn thiện UI Quên mật khẩu (màn 03); đang ghép gửi mail | L7 | Nhận email và đặt lại được mật khẩu | Đang làm · P2 |
| 07/12/2026 | **D11** · Phân quyền / UC12, UC20 | Dựng UI XML (dữ liệu giả) các màn mới: QT-24 Xác nhận chuyển giao, QT-25 Chuyển giao thành công, QT-20 Xác nhận duyệt rời CLB<br>**UI:** QT-20, QT-24, QT-25<br>**Ghi chú:** Màn QT-24, QT-25, QT-20 (3 màn) | L1 | UI khớp Figma; QT-23→QT-24→QT-25 liền mạch, QT-20 quay lại QT-19 | Chưa bắt đầu · P1 |
| 07/12/2026 | **D5** · Điểm danh / UC29-30 | Nối app: BĐH hiển thị QR, thành viên quét QR<br>**UI:** TV-08 | D2, D3, D4 | Điểm danh trong dưới 10 giây | Chưa bắt đầu · P1 |
| 07/12/2026 | **L15** · Tài khoản / UC13, UC19-20 | Dựng UI XML (dữ liệu giả) các màn mới: QT-18 Tài khoản Chủ nhiệm, QT-21 Xác nhận khóa tài khoản<br>**UI:** QT-18, QT-21<br>**Ghi chú:** Màn QT-18, QT-21 (2 màn). Chia đều 11 màn mới: Long 2, Thiên 2, Vân Anh 2, Vy 2, Đạt 3 | L1 | UI khớp Figma; QT-18 mở được QT-23, QT-21 quay lại QT-19 | Chưa bắt đầu · P1 |
| 07/12/2026 | **T12** · Phân quyền / UC13, UC20 | Dựng UI XML (dữ liệu giả) các màn mới: QT-23 Chuyển giao Chủ nhiệm, QT-22 Tài khoản đã khóa<br>**UI:** QT-22, QT-23<br>**Ghi chú:** Màn QT-23, QT-22 (2 màn) | L1 | UI khớp Figma; QT-23 sang được QT-24, QT-22 khớp kết quả QT-21 | Chưa bắt đầu · P1 |
| 07/12/2026 | **T7** · Ban / UC17-18 | Điều phối thành viên trong ban, gán chức vụ Trưởng ban | T4, T6 | Một thành viên gán được vào nhiều ban | Chưa bắt đầu · P1 |
| 07/12/2026 | **T8** · Phân quyền / UC19 | Phân quyền vai trò hệ thống: Thành viên, Trưởng ban, Ban điều hành, Chủ nhiệm (khớp màn 23)<br>**UI:** QT-12, QT-18 | T4, L4 | Đổi vai trò có hiệu lực ngay ở lần gọi API sau | Chưa bắt đầu · P1 |
| 07/12/2026 | **V12** · Thành viên / UC12-13 | Dựng UI XML (dữ liệu giả) các màn mới: TV-11 Đơn xin rời CLB, TV-13 Đã rời CLB<br>**UI:** TV-11, TV-13<br>**Ghi chú:** Màn TV-11, TV-13 (2 màn) | L1 | UI khớp Figma; TV-10 mở được TV-11, duyệt đơn xong ra TV-13 | Chưa bắt đầu · P1 |
| 07/12/2026 | **Y13** · Thành viên / UC12-13 | Dựng UI XML (dữ liệu giả) các màn mới: TV-12 Đơn đang chờ duyệt, QT-19 Rời CLB và khóa tài khoản<br>**UI:** TV-12, QT-19<br>**Ghi chú:** Màn TV-12, QT-19 (2 màn) | L1 | UI khớp Figma; TV-11 sang TV-12, QT-19 mở được QT-20 và QT-21 | Chưa bắt đầu · P1 |
| 07/12/2026 | **Y5** · Thông báo / UC34-37 | Nối app: soạn và gửi, bảng tin, đánh dấu đã đọc từng cái hoặc tất cả | Y2, Y4 | Luồng soạn, gửi, đọc chạy trên app | Chưa bắt đầu · P1 |
| 08/12/2026 | **D6** · Điểm danh / UC31-32 | Điểm danh thủ công và danh sách có mặt/vắng đối chiếu với danh sách đăng ký<br>**UI:** QT-06 | D4 | BĐH điểm danh được khi không quét được | Chưa bắt đầu · P1 |
| 08/12/2026 | **L10** · Offline / UC42 | Cache Room cho danh sách sự kiện và thông báo, xem được khi mất mạng<br>**Ghi chú:** Tùy chọn P2 (không bắt buộc trên UI chính) | V4, Y5 | Tắt mạng vẫn xem được dữ liệu đã tải; có mạng lại thì đồng bộ | Chưa bắt đầu · P2 |
| 08/12/2026 | **V5** · Sự kiện / UC22-23 | Gửi thông báo cho người đã đăng ký khi sự kiện bị sửa hoặc hủy | V2, Y3 | Người đã đăng ký nhận được thông báo | Chưa bắt đầu · P1 |
| 08/12/2026 | **V6** · Thành viên / UC13 | Quản lý thành viên rời CLB / khóa tài khoản, giữ lại lịch sử tham gia<br>**UI:** TV-13, QT-19, QT-21, QT-22<br>**Ghi chú:** UI chia hỗ trợ: Long phụ trách TV-13, QT-21, QT-22; Vy phụ trách QT-19. Vân Anh vẫn phụ trách nghiệp vụ/API của V6. | T3 | Tài khoản khóa không đăng nhập được, lịch sử vẫn còn | Chưa bắt đầu · P1 |
| 08/12/2026 | **Y6** · Thông báo / UC38 | Nhận thông báo đẩy: FirebaseMessagingService, kênh thông báo, bấm mở đúng màn hình | Y3 | Thông báo đến thiết bị trong dưới 30 giây khi có mạng | Chưa bắt đầu · P1 |
| 09/12/2026 | **D7** · Điểm danh / UC33 | Lịch sử tham gia cá nhân (đã đăng ký, đã có mặt)<br>**UI:** TV-10 | D4 | Danh sách khớp dữ liệu điểm danh | Chưa bắt đầu · P1 |
| 10/12/2026 | **T9** · Phân quyền / UC20 | Chuyển giao chức chủ nhiệm<br>**UI:** QT-18, QT-23, QT-24, QT-25<br>**Ghi chú:** UI chia hỗ trợ: Thiên phụ trách QT-23; Đạt phụ trách QT-24, QT-25. Thiên vẫn phụ trách nghiệp vụ/API của T9. | T8 | Quyền chuyển đúng người, chủ nhiệm cũ trở thành BĐH | Chưa bắt đầu · P2 |
| 10/12/2026 | **V7** · Thành viên / UC12 | Đơn xin rời CLB: gửi đơn kèm lý do, trạng thái chờ duyệt<br>**UI:** TV-11, TV-12, TV-13, QT-19, QT-20<br>**Ghi chú:** UI chia hỗ trợ: Vân Anh phụ trách TV-11; Vy phụ trách TV-12, QT-19, QT-20. Vân Anh vẫn phụ trách nghiệp vụ/API của V7. | T3, V6 | Chủ nhiệm thấy và xử lý được đơn | Chưa bắt đầu · P2 |
| 10/12/2026 | **Y7** · Trang chủ / UC41 | Trang chủ tổng quan: sự kiện sắp tới, thông báo mới, lối tắt điểm danh<br>**UI:** TV-04, QT-01 | V4, Y5 | Hiển thị đúng dữ liệu thật | Chưa bắt đầu · P1 |
| 11/12/2026 | **D8** · Thống kê / UC39-40 | API và màn thống kê theo sự kiện và theo thành viên<br>**UI:** QT-08 | D4 | Số liệu khớp dữ liệu thật | Chưa bắt đầu · P1 |
| 11/12/2026 | **L12** · Tích hợp / - | Ghép luồng 1 (QR điểm danh) và luồng 2 (tạo sự kiện, thông báo, đăng ký), sửa lỗi tích hợp | V3, Y6, D5 | Hai luồng chạy từ đầu đến cuối trên điện thoại thật | Chưa bắt đầu · P1 |
| 11/12/2026 | **T10** · Kiểm thử / - | Tự test module Thành viên, Ban, Phân quyền và sửa lỗi | T7, T8 | Không còn lỗi nghiêm trọng | Chưa bắt đầu · P1 |
| 11/12/2026 | **V8** · Kiểm thử / - | Tự test module Sự kiện và sửa lỗi | V4 | Không còn lỗi nghiêm trọng | Chưa bắt đầu · P1 |
| 11/12/2026 | **Y10** · Kiểm thử / - | Chạy 10 lượt kịch bản chính không crash; cho CLB thật dùng thử; khảo sát từ 10 người | Y9 | Không crash; điểm hài lòng ghi nhận | Chưa bắt đầu · P1 |
| 11/12/2026 | **Y8** · Kiểm thử / - | Lập kế hoạch test case theo use case (ưu tiên P1) và mẫu ghi lỗi trên GitHub Issues | - | Có bảng test case cả nhóm dùng chung | Chưa bắt đầu · P1 |
| 11/12/2026 | **Y9** · Kiểm thử / - | Test chức năng toàn app theo test case, ghi lỗi, đo chỉ tiêu (mở app, điểm danh, thông báo) | Y8, M5 (11/12) | Đạt ít nhất 90% test case | Chưa bắt đầu · P1 |
| 12/12/2026 | **D9** · Kiểm thử / - | Tự test: điểm danh dưới 10 giây, không trùng, QR hết hạn, mất mạng | D5, D6 | Không còn lỗi nghiêm trọng | Chưa bắt đầu · P1 |
| 12/12/2026 | **Y11** · Báo cáo / - | Viết báo cáo kiểm thử | Y10 | Báo cáo có số liệu đo và danh sách lỗi đã sửa | Chưa bắt đầu · P1 |
| 12/12/2026 | **Y12** · Báo cáo / - | Tổng hợp báo cáo cuối: ghép phần từng người, thống nhất định dạng | T11, V11, D10, L14, Y11 | Báo cáo đầy đủ, đúng định dạng | Chưa bắt đầu · P1 |
| 13/12/2026 | **C3** · Demo / - | Tập demo cả nhóm theo kịch bản và slide | V9, V10 | Chạy trôi chảy không lỗi | Chưa bắt đầu · P1 |
| 14/12/2026 | **D10** · Báo cáo / - | Viết phần báo cáo module Điểm danh và Thống kê | D9 | Nộp cho Vy trước hạn | Chưa bắt đầu · P1 |
| 14/12/2026 | **L14** · Báo cáo / - | Viết phần kiến trúc, ERD, bảo mật cho báo cáo; README GitHub | L3 | Có README hướng dẫn cài và chạy; phần báo cáo nộp cho Vy | Chưa bắt đầu · P1 |
| 14/12/2026 | **T11** · Báo cáo / - | Viết phần báo cáo module (mô tả, giao diện, API, kết quả test) | T10 | Nộp cho Vy trước hạn | Chưa bắt đầu · P1 |
| 14/12/2026 | **V11** · Báo cáo / - | Viết phần báo cáo module Sự kiện | V8 | Nộp cho Vy trước hạn | Chưa bắt đầu · P1 |
| 15/12/2026 | **L11** · Quản lý / - | Review và merge PR hằng ngày, xử lý xung đột | - | PR không tồn đọng quá 1 ngày | Đang làm · P1 |
| 15/12/2026 | **L13** · Phát hành / - | Build APK ký, thử trên Android 8.0 và màn hình 5"–6.7" | Y9 | APK cài và chạy ổn định, mở app dưới 10 giây | Chưa bắt đầu · P1 |
| 15/12/2026 | **V9** · Demo / - | Làm slide thuyết trình và kịch bản demo | M5 (11/12) | Slide và kịch bản được cả nhóm duyệt | Chưa bắt đầu · P1 |
| 16/12/2026 | **V10** · Demo / - | Quay video demo trên điện thoại thật | L13 | Video chạy đủ các tính năng chính | Chưa bắt đầu · P1 |
| 17/12/2026 | **C4** · Nộp / - | Báo cáo ngày 17/12 | Y12, C3 | Hoàn thành | Chưa bắt đầu · P1 |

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

## Đối chiếu UI · 38 màn hình

Các cột đã được gộp để đọc nhanh: màn hình + module/liên quan + tiêu chí kiểm tra/luồng + trạng thái UI. Bản thiết kế gốc nằm trong `figma_mobileApp/ScreenMobile1`.
| ID / màn | Module · liên quan | Đối chiếu & luồng | Trạng thái UI |
|---|---|---|---|
| **TV-01** · 01 · Chào mừng.png | Tài khoản · L1, L6 | Chào mừng (Splash / Onboarding)<br>Nút Đăng nhập điều hướng sang màn 02 | Đã có UI |
| **TV-02** · 02 · Đăng nhập.png | Tài khoản · UC01 / L6 | Đăng nhập Thành viên<br>Email, mật khẩu, Quên mật khẩu, chuyển sang Đăng nhập BCN (màn 19) | Đã có UI |
| **TV-03** · 03 · Quên mật khẩu.png | Tài khoản · UC03 / L9 | Quên mật khẩu<br>Nhập email nhận hướng dẫn, đếm ngược gửi lại 60s<br>**Luồng:** Sau gửi email hiển thị trạng thái đã gửi; có đường quay lại TV-02 đăng nhập. | Đã có UI |
| **TV-04** · 04 · Trang chủ thành viên.png | Trang chủ · UC41 / Y2, Y7 | Trang chủ Thành viên<br>Lối tắt Điểm danh, Lịch sự kiện, Lịch sử; Sự kiện sắp diễn ra; Bảng tin mới<br>**Luồng:** Lối tắt mở đúng TV-05 danh sách sự kiện, TV-09 bảng tin, TV-10 hồ sơ và TV-07 quét QR. | Đã có UI |
| **TV-05** · 05 · Danh sách sự kiện.png | Sự kiện · UC21, UC24 / V1 | Danh sách sự kiện<br>Tìm kiếm, tab Sắp diễn ra / Đang diễn ra / Đã kết thúc, số lượng đăng ký | Đã có UI |
| **TV-06** · 06 · Chi tiết sự kiện.png | Sự kiện · UC25-27 / V1 | Chi tiết sự kiện (Thành viên)<br>Thời gian, địa điểm, số chỗ còn lại (42/60), hạn đăng ký, nút Đăng ký tham gia<br>**Luồng:** Sau đăng ký cập nhật trạng thái và sức chứa ngay; dùng cùng cách trình bày trạng thái như TV-05. | Đã có UI |
| **TV-07** · 07 · Quét điểm danh.png | Điểm danh · UC30 / D1, D2 | Quét QR điểm danh<br>Khung camera quét QR, nút Bật đèn flash, hướng dẫn điểm danh thủ công<br>**Luồng:** Đặt quyền camera/flash và hướng dẫn lỗi trong cùng khung quét; quét thành công chuyển sang TV-08. | Đã có UI |
| **TV-08** · 08 · Điểm danh thành công.png | Điểm danh · UC30 / D1, D5 | Xác nhận điểm danh thành công<br>Hiển thị tên sự kiện, họ tên, MSSV, thời gian check-in, trạng thái Đúng giờ<br>**Luồng:** Có CTA quay về TV-04 Trang chủ hoặc TV-05 danh sách sự kiện; thống nhất mẫu xác nhận thành công. | Đã có UI |
| **TV-09** · 09 · Thông báo.png | Thông báo · UC36-37 / Y2 | Bảng tin thông báo (Thành viên)<br>Lọc Tất cả / Chưa đọc, nút Đánh dấu tất cả đã đọc<br>**Luồng:** Khi mở thông báo, đánh dấu đã đọc và cập nhật bộ lọc Chưa đọc; hiển thị mới nhất trước. | Đã có UI |
| **TV-10** · 10 · Hồ sơ cá nhân.png | Tài khoản & Điểm danh · UC04-06, UC33 / L7, L8, D7 | Cá nhân & Lịch sử tham gia<br>Thẻ thành viên, số buổi tham gia, % chuyên cần, sửa hồ sơ, lịch sử, đổi MK, đăng xuất<br>**Luồng:** Nhóm thao tác Sửa hồ sơ, Đổi mật khẩu, Lịch sử và Đăng xuất; dùng mẫu form/nút Lưu-Hủy nhất quán. Từ hồ sơ mở TV-11 gửi đơn rời CLB; xem trạng thái ở TV-12. | Đã có UI |
| **QT-01** · 1 · Tổng quan quản trị.png | Trang chủ / Quản trị · UC41 / Y2, Y7 | Tổng quan CLB (Dashboard BCN)<br>KPI: 128 thành viên, 03 sắp diễn ra, 81% tham gia TB; Quản lý nhanh | Đã có UI |
| **QT-02** · 2 · Thành viên ban Truyền thông.png | Thành viên & Ban · UC07-10 / T1 | Danh sách thành viên Ban Truyền thông<br>Hiển thị 48 TV, Trưởng ban, tìm theo họ tên/MSSV, vai trò từng thành viên<br>**Luồng:** Dùng chung mẫu hàng thành viên, tìm kiếm, vai trò và trạng thái với QT-10/QT-11; thống nhất điều hướng vào chi tiết. | Đã có UI |
| **QT-03** · 3 · Ban và thành viên.png | Ban · UC14-18 / T2 | Ban & Phân quyền<br>Tổng 128 TV, 4 ban chuyên môn (Truyền thông, Kỹ thuật, Sự kiện, Hậu cần), nút + Tạo ban<br>**Luồng:** Nút Tạo ban theo mẫu CTA/form thống nhất; điều hướng phân quyền sang QT-12. | Đã có UI |
| **QT-04** · 4 · Tạo sự kiện.png | Sự kiện · UC21 / V1, V2 | Tạo sự kiện mới<br>Tên, mô tả, ngày, khung giờ, địa điểm, số lượng tối đa, hạn ĐK, checkbox gửi TB toàn CLB<br>**Luồng:** Dùng chung nhãn và quy tắc ngày giờ/số chỗ với TV-06; sau tạo về QT-13 hoặc mở QT-14. | Đã có UI |
| **QT-05** · 5 · Mã QR điểm danh.png | Điểm danh · UC29 / D1, D3 | Hiển thị mã QR điểm danh (BĐH)<br>Mã QR động hiệu lực 45s, đếm số đã có mặt (34/42), nút Tạo lại mã QR<br>**Luồng:** Từ QT-14 mở QR; bộ đếm 45 giây và nút tạo lại phải làm mới cùng lúc. | Đã có UI |
| **QT-06** · 6 · Danh sách điểm danh.png | Điểm danh · UC31-32 / D1, D6 | Theo dõi & Điểm danh thủ công<br>Thống kê ĐK/Có mặt/Chưa có mặt, tìm kiếm, nút Điểm danh thủ công<br>**Luồng:** Từ QT-14 mở danh sách; sau điểm danh thủ công cập nhật ngay số Có mặt/Chưa có mặt và xác nhận kết quả. | Đã có UI |
| **QT-07** · 7 · Soạn thông báo.png | Thông báo · UC34-35, UC38 / Y2 | Soạn & Gửi thông báo<br>Tiêu đề, Nhóm nhận (Toàn CLB 128 TV / theo ban), nội dung, checkbox Gửi thông báo đẩy<br>**Luồng:** Sau gửi chuyển sang QT-17; nhóm nhận và tùy chọn push khớp nội dung ở QT-16. | Đã có UI |
| **QT-08** · 8 · Thống kê hoạt động.png | Thống kê · UC39-40 / D1, D8 | Thống kê hoạt động CLB<br>Lọc theo tháng, biểu đồ cột tỷ lệ tham gia T8–T11, tỷ lệ theo từng sự kiện, TV tích cực<br>**Luồng:** Giữ cách gọi trạng thái/tỷ lệ thống nhất với dashboard QT-01; có đường quay lại tổng quan. | Đã có UI |
| **QT-09** · 9 · Đăng nhập ban chủ nhiệm.png | Tài khoản · UC01 / L6 | Đăng nhập Ban chủ nhiệm<br>Cổng đăng nhập riêng cho tài khoản được cấp quyền BCN | Đã có UI |
| **QT-10** · 10 · Thành viên ban Nhân sự.png | Thành viên & Ban · UC07-10 / T1 | Danh sách thành viên Ban Nhân sự<br>Lỗi UI nhỏ: Header ghi "Ban Nhân sự" nhưng bên dưới ghi "ban Kỹ thuật" (36 TV) — cần đồng bộ<br>**Luồng:** Sửa subtext ‘ban Kỹ thuật’ thành ‘Ban Nhân sự’; dùng chung mẫu danh sách/tìm kiếm/vai trò với QT-02/QT-11. | Cần chỉnh text |
| **QT-11** · 11 · Thành viên ban Sự kiện.png | Thành viên & Ban · UC07-10 / T1 | Danh sách thành viên Ban Sự kiện<br>Hiển thị 28 TV, Trưởng ban Trần Nguyễn Phương Vy, tìm kiếm theo tên/MSSV<br>**Luồng:** Đồng bộ mẫu danh sách, tìm kiếm và hành động thành viên với QT-02/QT-10. | Đã có UI |
| **QT-12** · 12 · Phân quyền thành viên.png | Phân quyền · UC19 / T2, T8 | Phân quyền vai trò hệ thống<br>Chọn vai trò: Thành viên / Trưởng ban / Ban điều hành (chỉ Chủ nhiệm được đổi)<br>**Luồng:** Sau đổi vai trò xác nhận và quay lại danh sách. Flow chuyển giao Chủ nhiệm đặt ở QT-23→QT-24→QT-25. | Đã có UI |
| **QT-13** · 13 · Sự kiện ban chủ nhiệm.png | Sự kiện · UC21-24 / V1 | Quản lý sự kiện (BCN)<br>Nút + Tạo sự kiện mới, tìm kiếm, danh sách sự kiện quản lý<br>**Luồng:** Sau tạo sự kiện từ QT-04 quay lại danh sách; dùng cùng trạng thái/tìm kiếm với TV-05; chọn sự kiện mở QT-14. | Đã có UI |
| **QT-14** · 14 · Chi tiết sự kiện quản trị.png | Sự kiện & Điểm danh · UC22-23, UC29 / V1, D1 | Chi tiết sự kiện (Chế độ quản lý)<br>Thống kê 42 ĐK · 60 chỗ · 34 điểm danh; nút Mở mã QR điểm danh & Xem danh sách điểm danh<br>**Luồng:** Thông tin khớp TV-06; CTA QR và danh sách điểm danh mở QT-05/QT-06. Đặt rõ Sửa/Hủy và quay lại đúng chi tiết sau thao tác. | Đã có UI |
| **QT-15** · 15 · Thông báo ban chủ nhiệm.png | Thông báo · UC34-36 / Y2 | Quản lý thông báo (BCN)<br>Nút + Soạn thông báo mới, tìm kiếm thông báo đã gửi, lịch sử gửi<br>**Luồng:** Sau soạn ở QT-07 gửi về lịch sử; chọn thông báo mở QT-16. Giữ thứ tự mới nhất trước. | Đã có UI |
| **QT-16** · 16 · Chi tiết thông báo đã gửi.png | Thông báo · UC36 / Y2 | Chi tiết thông báo đã gửi<br>Trạng thái đã gửi thành công, nội dung và ghi chú lưu bảng tin nội bộ<br>**Luồng:** Có đường quay lại QT-15; nội dung/nhóm nhận/trạng thái gửi khớp QT-07. | Đã có UI |
| **QT-17** · 17 · Gửi thông báo thành công.png | Thông báo · UC34 / Y2 | Xác nhận gửi thông báo thành công<br>Xác nhận gửi đến 128 thành viên, điều hướng Xem lịch sử / Soạn thông báo khác<br>**Luồng:** Hai lựa chọn rõ ràng: Xem lịch sử QT-15/QT-16 hoặc Soạn thông báo khác QT-07. | Đã có UI |
| **TV-11** · 11 · Đơn xin rời CLB.png | Thành viên · UC12 / V7, V12 | Gửi đơn xin rời CLB<br>Form gửi đơn kèm lý do để BCN xem xét.<br>**Luồng:** Từ TV-10 mở form; sau gửi chuyển sang TV-12 xem trạng thái chờ duyệt. UI: Vân Anh giữ màn gửi đơn vì đang phụ trách flow nghiệp vụ UC12 (V7). | Đã có UI |
| **TV-12** · 12 · Đơn đang chờ duyệt.png | Thành viên · UC12 / V7, Y13 | Trạng thái đơn xin rời CLB<br>Thông báo đơn đã gửi và đang chờ BCN duyệt.<br>**Luồng:** Có đường về TV-10; cập nhật trạng thái sau khi BCN duyệt/từ chối. UI hỗ trợ: Vy dựng trạng thái chờ duyệt; thống nhất nội dung và trạng thái với Vân Anh (V7). | Đã có UI |
| **TV-13** · 13 · Đã rời CLB.png | Thành viên · UC12-13 / V6, V7, V12 | Xác nhận đã rời CLB<br>Trạng thái tài khoản sau khi yêu cầu rời CLB được duyệt.<br>**Luồng:** Nêu rõ trạng thái và lối thoát/đăng nhập phù hợp; thống nhất với QT-22 khi tài khoản bị khóa. UI: Vân Anh dựng trạng thái rời CLB (giữ logic V6/V7); đồng bộ quyền/tài khoản với Long (L15). | Đã có UI |
| **QT-18** · 18 . Tài khoản Chủ nhiệm.png | Tài khoản / Phân quyền · UC19-20 / T8, T9, L15 | Tài khoản Chủ nhiệm<br>Khu vực tài khoản Chủ nhiệm và lối vào chức năng chuyển giao.<br>**Luồng:** Chỉ Chủ nhiệm hiện tại được bắt đầu flow QT-23; xác nhận danh tính/quyền trước khi tiếp tục. UI: Long phụ trách màn tài khoản; Thiên rà lại quyền Chủ nhiệm trước khi nối UC20. | Đã có UI |
| **QT-19** · 19 · Rời CLB và khóa tài khoản.png | Thành viên · UC12-13 / V6, V7, Y13 | Quản lý yêu cầu rời CLB/khóa tài khoản<br>BCN xem yêu cầu rời CLB và thao tác khóa tài khoản.<br>**Luồng:** Tách rõ Duyệt rời CLB (QT-20) và Khóa tài khoản (QT-21); giữ lịch sử thành viên theo yêu cầu task. UI hỗ trợ: Vy dựng màn quản trị yêu cầu; phối hợp với Vân Anh, người giữ logic V6/V7. | Đã có UI |
| **QT-20** · 20 · Xác nhận duyệt rời CLB.png | Thành viên · UC12 / V7, D11 | Xác nhận duyệt đơn rời CLB<br>Xác nhận thao tác duyệt đơn xin rời CLB.<br>**Luồng:** Từ QT-19 mở xác nhận; hoàn tất cập nhật trạng thái ở TV-13 và quay lại QT-19. UI hỗ trợ: Đạt dựng xác nhận duyệt theo mẫu xác nhận QT-24; Vân Anh xác nhận quy tắc UC12 và trạng thái trả về TV-13. | Đã có UI |
| **QT-21** · 21 · Xác nhận khóa tài khoản.png | Thành viên · UC13 / V6, L15 | Xác nhận khóa tài khoản<br>Xác nhận trước khi khóa tài khoản thành viên.<br>**Luồng:** Từ QT-19 mở xác nhận; cảnh báo hệ quả và quay lại QT-19 sau khi xử lý. UI: Long dựng xác nhận khóa; kiểm tra cùng Vân Anh về quyền và lịch sử thành viên theo UC13. | Đã có UI |
| **QT-22** · 22 · Tài khoản đã khóa.png | Tài khoản · UC13 / V6, T12 | Trạng thái tài khoản đã khóa<br>Thông báo tài khoản đã bị khóa.<br>**Luồng:** Khớp kết quả thao tác QT-21; giữ nguyên lịch sử tham gia như tiêu chí task. UI: Thiên dựng trạng thái tài khoản khóa; khớp kết quả QT-21 (Long) và yêu cầu giữ lịch sử. | Đã có UI |
| **QT-23** · 23 · Chuyển giao Chủ nhiệm.png | Phân quyền · UC20 / T9, T12 | Chọn người nhận chuyển giao Chủ nhiệm<br>Khởi tạo chuyển giao chức Chủ nhiệm cho thành viên đủ điều kiện.<br>**Luồng:** Từ QT-18 mở; nêu rõ người nhận và vai trò sau chuyển giao; tiếp tục QT-24. UI: Thiên giữ màn khởi tạo chuyển giao theo nghiệp vụ T9; Đạt phụ trách hai màn xác nhận/kết quả tiếp theo. | Đã có UI |
| **QT-24** · 24 · Xác nhận chuyển giao.png | Phân quyền · UC20 / T9, D11 | Xác nhận chuyển giao Chủ nhiệm<br>Xác nhận người nhận và hệ quả đổi quyền.<br>**Luồng:** Hiển thị rõ Chủ nhiệm mới/cũ và quyền sau chuyển giao; xác nhận xong sang QT-25. UI hỗ trợ: Đạt dựng xác nhận theo mẫu trạng thái đã dùng; Thiên rà lại vai trò trước/sau chuyển giao. | Đã có UI |
| **QT-25** · 25 · Chuyển giao thành công.png | Phân quyền · UC20 / T9, D11 | Xác nhận chuyển giao thành công<br>Thông báo chuyển giao Chủ nhiệm đã hoàn tất.<br>**Luồng:** Xác nhận Chủ nhiệm mới là người nhận; Chủ nhiệm cũ thành BĐH theo tiêu chí task. UI hỗ trợ: Đạt dựng kết quả thành công; Thiên xác nhận Chủ nhiệm cũ/mới và quyền sau chuyển giao. | Đã có UI |

## Việc cần chốt khi rà UI

- **QT-10:** đổi subtext “ban Kỹ thuật” thành “Ban Nhân sự” như ghi chú trong workbook.
- **QT-14 → QT-05/QT-06:** CTA QR và danh sách điểm danh phải mở đúng màn; thao tác sửa/hủy quay lại chi tiết sự kiện.
- **QT-18 → QT-23 → QT-24 → QT-25:** chỉ Chủ nhiệm hiện tại bắt đầu; sau chuyển giao Chủ nhiệm cũ thành Ban điều hành.
- **TV-10 → TV-11 → TV-12 → TV-13:** đường đi gửi đơn, chờ duyệt và trạng thái đã rời phải nhất quán với QT-19/QT-20.
- **QR:** bộ đếm 45 giây, tạo lại mã, quyền camera/flash và xác nhận thành công cần cùng một luồng giữa QT-05, TV-07 và TV-08.

## Quy ước tiến độ

Giữ trạng thái `Chưa bắt đầu`, `Đang làm`, `Hoàn thành` hoặc `Chậm`. P1 là phạm vi bắt buộc; P2 cắt trước nếu tiến độ trễ. Sau mốc feature freeze 11/12 chỉ sửa lỗi, không thêm tính năng.
