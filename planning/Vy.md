# Kế hoạch công việc cá nhân — Vy

**Dự án:** Blow Nexus  
**Thời gian:** 23/11–17/12/2026  
**Số việc trong danh sách:** 13 (gồm việc giao chung và việc đồng giao nếu có)

## Công việc

### C1 · Chung · hạn 23/11/2026
- **Công việc:** Họp khởi động: chốt API.md, quy ước nhánh Git (feature/<module>), cách review PR
- **Use case:** -
- **Ưu tiên:** P1
- **Phụ thuộc:** -
- **Tiêu chí hoàn thành:** Mỗi người biết module và hạn của mình
- **Trạng thái ban đầu:** Hoàn thành
- **Phân công:** Cả nhóm

### Y1 · Thông báo · hạn 28/11/2026
- **Công việc:** Tạo project Firebase, cấu hình FCM, API lưu FCM token khi đăng nhập (bảng device_tokens)
- **Use case:** UC38
- **Ưu tiên:** P1
- **Phụ thuộc:** L3
- **Tiêu chí hoàn thành:** Token của thiết bị được lưu ở server sau khi đăng nhập
- **Trạng thái ban đầu:** Chưa bắt đầu

### Y2 · Thông báo · hạn 28/11/2026
- **Công việc:** Dựng UI XML (dữ liệu giả): bảng tin, soạn thông báo, chọn nhóm nhận, trang chủ
- **Use case:** UC34-41
- **Ưu tiên:** P1
- **Phụ thuộc:** L1
- **Tiêu chí hoàn thành:** UI khớp Figma
- **Trạng thái ban đầu:** Chưa bắt đầu

### Y3 · Thông báo · hạn 03/12/2026
- **Công việc:** Service gửi FCM phía server: gửi theo người, theo ban, toàn CLB (dùng chung cho Vân Anh)
- **Use case:** UC34-35
- **Ưu tiên:** P1
- **Phụ thuộc:** Y1
- **Tiêu chí hoàn thành:** Gọi được hàm gửi từ module khác
- **Trạng thái ban đầu:** Chưa bắt đầu

### Y4 · Thông báo · hạn 05/12/2026
- **Công việc:** API thông báo: tạo, chọn nhóm nhận, danh sách mới nhất trước, đánh dấu đã đọc
- **Use case:** UC34-37
- **Ưu tiên:** P1
- **Phụ thuộc:** L4, Y3
- **Tiêu chí hoàn thành:** Test Postman đạt
- **Trạng thái ban đầu:** Chưa bắt đầu

### Y5 · Thông báo · hạn 07/12/2026
- **Công việc:** Nối app: soạn và gửi, bảng tin, đánh dấu đã đọc từng cái hoặc tất cả
- **Use case:** UC34-37
- **Ưu tiên:** P1
- **Phụ thuộc:** Y2, Y4
- **Tiêu chí hoàn thành:** Luồng soạn, gửi, đọc chạy trên app
- **Trạng thái ban đầu:** Chưa bắt đầu

### Y6 · Thông báo · hạn 08/12/2026
- **Công việc:** Nhận thông báo đẩy: FirebaseMessagingService, kênh thông báo, bấm mở đúng màn hình
- **Use case:** UC38
- **Ưu tiên:** P1
- **Phụ thuộc:** Y3
- **Tiêu chí hoàn thành:** Thông báo đến thiết bị trong dưới 30 giây khi có mạng
- **Trạng thái ban đầu:** Chưa bắt đầu

### Y7 · Trang chủ · hạn 10/12/2026
- **Công việc:** Trang chủ tổng quan: sự kiện sắp tới, thông báo mới, lối tắt điểm danh
- **Use case:** UC41
- **Ưu tiên:** P1
- **Phụ thuộc:** V4, Y5
- **Tiêu chí hoàn thành:** Hiển thị đúng dữ liệu thật
- **Trạng thái ban đầu:** Chưa bắt đầu

### Y8 · Kiểm thử · hạn 11/12/2026
- **Công việc:** Lập kế hoạch test case theo use case (ưu tiên P1) và mẫu ghi lỗi trên GitHub Issues
- **Use case:** -
- **Ưu tiên:** P1
- **Phụ thuộc:** -
- **Tiêu chí hoàn thành:** Có bảng test case cả nhóm dùng chung
- **Trạng thái ban đầu:** Chưa bắt đầu
- **Phân công:** Vy, Vân Anh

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
