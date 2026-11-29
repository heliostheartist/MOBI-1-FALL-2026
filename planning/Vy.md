# Kế hoạch công việc cá nhân — Vy

**Dự án:** Blow Nexus    
**Thời gian:** 23/11–17/12/2026    
**Số việc trong danh sách:** 13 (gồm việc giao chung và việc đồng giao nếu có)

## Công việc

| Mã | Hạn | Ưu tiên | Module / UC | Công việc | Phụ thuộc | Tiêu chí hoàn thành | Trạng thái | Ghi chú |
|---|---|---|---|---|---|---|---|---|
| C1 | 23/11/2026 | P1 | Chung / - | Họp khởi động: chốt API.md, quy ước nhánh Git (feature/&lt;module&gt;), cách review PR<br>**Phân công:** Cả nhóm | - | Mỗi người biết module và hạn của mình | Hoàn thành | — |
| Y1 | 28/11/2026 | P1 | Thông báo / UC38 | Tạo project Firebase, cấu hình FCM, API lưu FCM token khi đăng nhập (bảng device_tokens) | L3 | Token của thiết bị được lưu ở server sau khi đăng nhập | Chưa bắt đầu | — |
| Y2 | 28/11/2026 | P1 | Thông báo / UC34-41 | Dựng UI XML (dữ liệu giả): bảng tin, soạn thông báo, chọn nhóm nhận, trang chủ | L1 | UI khớp Figma | Chưa bắt đầu | — |
| Y3 | 03/12/2026 | P1 | Thông báo / UC34-35 | Service gửi FCM phía server: gửi theo người, theo ban, toàn CLB (dùng chung cho Vân Anh) | Y1 | Gọi được hàm gửi từ module khác | Chưa bắt đầu | — |
| Y4 | 05/12/2026 | P1 | Thông báo / UC34-37 | API thông báo: tạo, chọn nhóm nhận, danh sách mới nhất trước, đánh dấu đã đọc | L4, Y3 | Test Postman đạt | Chưa bắt đầu | — |
| Y5 | 07/12/2026 | P1 | Thông báo / UC34-37 | Nối app: soạn và gửi, bảng tin, đánh dấu đã đọc từng cái hoặc tất cả | Y2, Y4 | Luồng soạn, gửi, đọc chạy trên app | Chưa bắt đầu | — |
| Y6 | 08/12/2026 | P1 | Thông báo / UC38 | Nhận thông báo đẩy: FirebaseMessagingService, kênh thông báo, bấm mở đúng màn hình | Y3 | Thông báo đến thiết bị trong dưới 30 giây khi có mạng | Chưa bắt đầu | — |
| Y7 | 10/12/2026 | P1 | Trang chủ / UC41 | Trang chủ tổng quan: sự kiện sắp tới, thông báo mới, lối tắt điểm danh | V4, Y5 | Hiển thị đúng dữ liệu thật | Chưa bắt đầu | — |
| Y8 | 11/12/2026 | P1 | Kiểm thử / - | Lập kế hoạch test case theo use case (ưu tiên P1) và mẫu ghi lỗi trên GitHub Issues<br>**Phân công:** Vy, Vân Anh | - | Có bảng test case cả nhóm dùng chung | Chưa bắt đầu | — |
| Y11 | 12/12/2026 | P1 | Báo cáo / - | Viết báo cáo kiểm thử<br>**Phân công:** Cả nhóm | Y10 | Báo cáo có số liệu đo và danh sách lỗi đã sửa | Chưa bắt đầu | — |
| Y12 | 12/12/2026 | P1 | Báo cáo / - | Tổng hợp báo cáo cuối: ghép phần từng người, thống nhất định dạng<br>**Phân công:** Cả nhóm | T11, V11, D10, L14, Y11 | Báo cáo đầy đủ, đúng định dạng | Chưa bắt đầu | — |
| C3 | 13/12/2026 | P1 | Demo / - | Tập demo cả nhóm theo kịch bản và slide<br>**Phân công:** Cả nhóm | V9, V10 | Chạy trôi chảy không lỗi | Chưa bắt đầu | — |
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
