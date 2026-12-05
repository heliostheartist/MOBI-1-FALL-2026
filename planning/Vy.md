# Kế hoạch công việc — Vy

**Dự án:** Blow Nexus  
**Kỳ kế hoạch:** 23/11–17/12/2026  
**Phạm vi cá nhân:** 14 dòng gồm việc chung và việc phối hợp  
**Tiến độ theo workbook ngày 05/12/2026:** 4 hoàn thành · 1 đang làm · 9 chưa bắt đầu  
**Ưu tiên:** 14 việc P1 · 0 việc P2 (P2 là phần cắt trước nếu trễ)

## Công việc

| Hạn | Mã · phân hệ / UC | Công việc & đối chiếu UI | Phụ thuộc | Hoàn tất khi | Tiến độ · ghi chú |
|---|---|---|---|---|---|
| 23/11/2026 | **C1** · Chung / - | Họp khởi động: chốt API.md, quy ước nhánh Git (feature/`<module>`), cách review PR | - | Mỗi người biết module và hạn của mình | Hoàn thành · P1 |
| 28/11/2026 | **Y1** · Thông báo / UC38 | Tạo project Firebase, cấu hình FCM, API lưu FCM token khi đăng nhập (bảng device_tokens) | L3 | Token của thiết bị được lưu ở server sau khi đăng nhập | Hoàn thành · P1 |
| 28/11/2026 | **Y2** · Thông báo / UC34-41 | Dựng UI XML (dữ liệu giả): bảng tin thông báo (Tất cả/Chưa đọc), soạn thông báo, lịch sử gửi, chi tiết, gửi thành công, trang chủ & tổng quan CLB<br>**UI:** TV-04, TV-09, QT-01, QT-07, QT-15, QT-16, QT-17<br>**Ghi chú:** Khớp màn 04, 09, 11, 17, 26, 27, 28 | L1 | UI khớp Figma | Hoàn thành · P1 |
| 03/12/2026 | **Y3** · Thông báo / UC34-35 | Service gửi FCM phía server: gửi toàn CLB (128 TV), theo ban, theo người (dùng chung cho Vân Anh) | Y1 | Gọi được hàm gửi từ module khác | Hoàn thành · P1 |
| 05/12/2026 | **Y4** · Thông báo / UC34-37 | API thông báo: tạo, chọn nhóm nhận, tùy chọn gửi thông báo đẩy, danh sách mới nhất trước, đánh dấu tất cả đã đọc | L4, Y3 | Test Postman đạt | Đang làm · P1 |
| 07/12/2026 | **Y13** · Thành viên / UC12-13 | Dựng UI XML (dữ liệu giả) các màn mới: TV-12 Đơn đang chờ duyệt, QT-19 Rời CLB và khóa tài khoản<br>**UI:** TV-12, QT-19<br>**Ghi chú:** Màn TV-12, QT-19 (2 màn) | L1 | UI khớp Figma; TV-11 sang TV-12, QT-19 mở được QT-20 và QT-21 | Chưa bắt đầu · P1 |
| 07/12/2026 | **Y5** · Thông báo / UC34-37 | Nối app: soạn và gửi, bảng tin, đánh dấu đã đọc từng cái hoặc tất cả | Y2, Y4 | Luồng soạn, gửi, đọc chạy trên app | Chưa bắt đầu · P1 |
| 08/12/2026 | **Y6** · Thông báo / UC38 | Nhận thông báo đẩy: FirebaseMessagingService, kênh thông báo, bấm mở đúng màn hình | Y3 | Thông báo đến thiết bị trong dưới 30 giây khi có mạng | Chưa bắt đầu · P1 |
| 10/12/2026 | **Y7** · Trang chủ / UC41 | Trang chủ tổng quan: sự kiện sắp tới, thông báo mới, lối tắt điểm danh<br>**UI:** TV-04, QT-01 | V4, Y5 | Hiển thị đúng dữ liệu thật | Chưa bắt đầu · P1 |
| 11/12/2026 | **Y8** · Kiểm thử / - | Lập kế hoạch test case theo use case (ưu tiên P1) và mẫu ghi lỗi trên GitHub Issues | - | Có bảng test case cả nhóm dùng chung | Chưa bắt đầu · P1 |
| 12/12/2026 | **Y11** · Báo cáo / - | Viết báo cáo kiểm thử | Y10 | Báo cáo có số liệu đo và danh sách lỗi đã sửa | Chưa bắt đầu · P1 |
| 12/12/2026 | **Y12** · Báo cáo / - | Tổng hợp báo cáo cuối: ghép phần từng người, thống nhất định dạng | T11, V11, D10, L14, Y11 | Báo cáo đầy đủ, đúng định dạng | Chưa bắt đầu · P1 |
| 13/12/2026 | **C3** · Demo / - | Tập demo cả nhóm theo kịch bản và slide | V9, V10 | Chạy trôi chảy không lỗi | Chưa bắt đầu · P1 |
| 17/12/2026 | **C4** · Nộp / - | Báo cáo ngày 17/12 | Y12, C3 | Hoàn thành | Chưa bắt đầu · P1 |

## Màn hình UI phụ trách

Danh sách dưới đây ghép theo sheet **Đối chiếu màn hình UI**; việc dùng chung có thể xuất hiện ở nhiều kế hoạch cá nhân.

| ID / màn | Module · liên quan | Đối chiếu & luồng | Trạng thái UI |
|---|---|---|---|
| **TV-04** · 04 · Trang chủ thành viên.png | Trang chủ · UC41 / Y2, Y7 | Trang chủ Thành viên<br>Lối tắt Điểm danh, Lịch sự kiện, Lịch sử; Sự kiện sắp diễn ra; Bảng tin mới<br>**Luồng:** Lối tắt mở đúng TV-05 danh sách sự kiện, TV-09 bảng tin, TV-10 hồ sơ và TV-07 quét QR. | Đã có UI |
| **TV-09** · 09 · Thông báo.png | Thông báo · UC36-37 / Y2 | Bảng tin thông báo (Thành viên)<br>Lọc Tất cả / Chưa đọc, nút Đánh dấu tất cả đã đọc<br>**Luồng:** Khi mở thông báo, đánh dấu đã đọc và cập nhật bộ lọc Chưa đọc; hiển thị mới nhất trước. | Đã có UI |
| **QT-01** · 1 · Tổng quan quản trị.png | Trang chủ / Quản trị · UC41 / Y2, Y7 | Tổng quan CLB (Dashboard BCN)<br>KPI: 128 thành viên, 03 sắp diễn ra, 81% tham gia TB; Quản lý nhanh | Đã có UI |
| **QT-07** · 7 · Soạn thông báo.png | Thông báo · UC34-35, UC38 / Y2 | Soạn & Gửi thông báo<br>Tiêu đề, Nhóm nhận (Toàn CLB 128 TV / theo ban), nội dung, checkbox Gửi thông báo đẩy<br>**Luồng:** Sau gửi chuyển sang QT-17; nhóm nhận và tùy chọn push khớp nội dung ở QT-16. | Đã có UI |
| **QT-15** · 15 · Thông báo ban chủ nhiệm.png | Thông báo · UC34-36 / Y2 | Quản lý thông báo (BCN)<br>Nút + Soạn thông báo mới, tìm kiếm thông báo đã gửi, lịch sử gửi<br>**Luồng:** Sau soạn ở QT-07 gửi về lịch sử; chọn thông báo mở QT-16. Giữ thứ tự mới nhất trước. | Đã có UI |
| **QT-16** · 16 · Chi tiết thông báo đã gửi.png | Thông báo · UC36 / Y2 | Chi tiết thông báo đã gửi<br>Trạng thái đã gửi thành công, nội dung và ghi chú lưu bảng tin nội bộ<br>**Luồng:** Có đường quay lại QT-15; nội dung/nhóm nhận/trạng thái gửi khớp QT-07. | Đã có UI |
| **QT-17** · 17 · Gửi thông báo thành công.png | Thông báo · UC34 / Y2 | Xác nhận gửi thông báo thành công<br>Xác nhận gửi đến 128 thành viên, điều hướng Xem lịch sử / Soạn thông báo khác<br>**Luồng:** Hai lựa chọn rõ ràng: Xem lịch sử QT-15/QT-16 hoặc Soạn thông báo khác QT-07. | Đã có UI |
| **TV-12** · 12 · Đơn đang chờ duyệt.png | Thành viên · UC12 / V7, Y13 | Trạng thái đơn xin rời CLB<br>Thông báo đơn đã gửi và đang chờ BCN duyệt.<br>**Luồng:** Có đường về TV-10; cập nhật trạng thái sau khi BCN duyệt/từ chối. UI hỗ trợ: Vy dựng trạng thái chờ duyệt; thống nhất nội dung và trạng thái với Vân Anh (V7). | Đã có UI |
| **QT-19** · 19 · Rời CLB và khóa tài khoản.png | Thành viên · UC12-13 / V6, V7, Y13 | Quản lý yêu cầu rời CLB/khóa tài khoản<br>BCN xem yêu cầu rời CLB và thao tác khóa tài khoản.<br>**Luồng:** Tách rõ Duyệt rời CLB (QT-20) và Khóa tài khoản (QT-21); giữ lịch sử thành viên theo yêu cầu task. UI hỗ trợ: Vy dựng màn quản trị yêu cầu; phối hợp với Vân Anh, người giữ logic V6/V7. | Đã có UI |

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
