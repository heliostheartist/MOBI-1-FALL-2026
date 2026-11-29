# Kế hoạch công việc cá nhân — Vân Anh

**Dự án:** Blow Nexus  
**Thời gian:** 23/11–17/12/2026  
**Số việc trong danh sách:** 17 (gồm việc giao chung và việc đồng giao nếu có)

## Công việc

### C1 · Chung · hạn 23/11/2026
- **Công việc:** Họp khởi động: chốt API.md, quy ước nhánh Git (feature/<module>), cách review PR
- **Use case:** -
- **Ưu tiên:** P1
- **Phụ thuộc:** -
- **Tiêu chí hoàn thành:** Mỗi người biết module và hạn của mình
- **Trạng thái ban đầu:** Hoàn thành
- **Phân công:** Cả nhóm

### V1 · Sự kiện · hạn 28/11/2026
- **Công việc:** Dựng UI XML (dữ liệu giả): danh sách có lọc, chi tiết, form tạo/sửa, danh sách đăng ký
- **Use case:** UC21-28
- **Ưu tiên:** P1
- **Phụ thuộc:** L1
- **Tiêu chí hoàn thành:** UI khớp Figma
- **Trạng thái ban đầu:** Chưa bắt đầu

### V2 · Sự kiện · hạn 02/12/2026
- **Công việc:** API sự kiện: tạo, sửa, hủy, danh sách (sắp diễn ra, đang diễn ra, đã kết thúc), chi tiết
- **Use case:** UC21-25
- **Ưu tiên:** P1
- **Phụ thuộc:** L3, L4
- **Tiêu chí hoàn thành:** Tạo sự kiện trong dưới 2 phút
- **Trạng thái ban đầu:** Chưa bắt đầu

### V3 · Sự kiện · hạn 04/12/2026
- **Công việc:** API đăng ký, hủy đăng ký, giới hạn sức chứa, danh sách đăng ký
- **Use case:** UC26-28
- **Ưu tiên:** P1
- **Phụ thuộc:** V2
- **Tiêu chí hoàn thành:** Hết chỗ hoặc đăng ký trùng trả 409; chỉ hủy được trước giờ bắt đầu
- **Trạng thái ban đầu:** Chưa bắt đầu

### V4 · Sự kiện · hạn 05/12/2026
- **Công việc:** Nối app với API sự kiện (ViewModel, Repository)
- **Use case:** UC21-28
- **Ưu tiên:** P1
- **Phụ thuộc:** V1, V2, V3
- **Tiêu chí hoàn thành:** Thành viên đăng ký trong tối đa 3 thao tác
- **Trạng thái ban đầu:** Chưa bắt đầu

### V5 · Sự kiện · hạn 08/12/2026
- **Công việc:** Gửi thông báo cho người đã đăng ký khi sự kiện bị sửa hoặc hủy
- **Use case:** UC22-23
- **Ưu tiên:** P1
- **Phụ thuộc:** V2, Y3
- **Tiêu chí hoàn thành:** Người đã đăng ký nhận được thông báo
- **Trạng thái ban đầu:** Chưa bắt đầu

### V6 · Thành viên · hạn 08/12/2026
- **Công việc:** Cho thành viên rời CLB hoặc khóa tài khoản, giữ lại lịch sử tham gia
- **Use case:** UC13
- **Ưu tiên:** P1
- **Phụ thuộc:** T3
- **Tiêu chí hoàn thành:** Tài khoản khóa không đăng nhập được, lịch sử vẫn còn
- **Trạng thái ban đầu:** Chưa bắt đầu

### V7 · Thành viên · hạn 10/12/2026
- **Công việc:** Đơn xin rời CLB: gửi đơn kèm lý do, trạng thái chờ duyệt
- **Use case:** UC12
- **Ưu tiên:** P2
- **Phụ thuộc:** T3, V6
- **Tiêu chí hoàn thành:** Chủ nhiệm thấy và xử lý được đơn
- **Trạng thái ban đầu:** Chưa bắt đầu

### V8 · Kiểm thử · hạn 11/12/2026
- **Công việc:** Tự test module Sự kiện và sửa lỗi
- **Use case:** -
- **Ưu tiên:** P1
- **Phụ thuộc:** V4
- **Tiêu chí hoàn thành:** Không còn lỗi nghiêm trọng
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

### V11 · Báo cáo · hạn 14/12/2026
- **Công việc:** Viết phần báo cáo module Sự kiện
- **Use case:** -
- **Ưu tiên:** P1
- **Phụ thuộc:** V8
- **Tiêu chí hoàn thành:** Nộp cho Vy trước hạn
- **Trạng thái ban đầu:** Chưa bắt đầu

### V9 · Demo · hạn 15/12/2026
- **Công việc:** Làm slide thuyết trình và kịch bản demo
- **Use case:** -
- **Ưu tiên:** P1
- **Phụ thuộc:** M5 (11/12)
- **Tiêu chí hoàn thành:** Slide và kịch bản được cả nhóm duyệt
- **Trạng thái ban đầu:** Chưa bắt đầu

### V10 · Demo · hạn 16/12/2026
- **Công việc:** Quay video demo trên điện thoại thật
- **Use case:** -
- **Ưu tiên:** P1
- **Phụ thuộc:** L13
- **Tiêu chí hoàn thành:** Video chạy đủ các tính năng chính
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
