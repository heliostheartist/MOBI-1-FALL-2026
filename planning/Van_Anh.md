# Kế hoạch công việc cá nhân — Vân Anh

**Dự án:** Blow Nexus    
**Thời gian:** 23/11–17/12/2026    
**Số việc trong danh sách:** 17 (gồm việc giao chung và việc đồng giao nếu có)

## Công việc

| Mã | Hạn | Ưu tiên | Module / UC | Công việc | Phụ thuộc | Tiêu chí hoàn thành | Trạng thái | Ghi chú |
|---|---|---|---|---|---|---|---|---|
| C1 | 23/11/2026 | P1 | Chung / - | Họp khởi động: chốt API.md, quy ước nhánh Git (feature/&lt;module&gt;), cách review PR<br>**Phân công:** Cả nhóm | - | Mỗi người biết module và hạn của mình | Hoàn thành | — |
| V1 | 28/11/2026 | P1 | Sự kiện / UC21-28 | Dựng UI XML (dữ liệu giả): danh sách có lọc, chi tiết, form tạo/sửa, danh sách đăng ký | L1 | UI khớp Figma | Chưa bắt đầu | — |
| V2 | 02/12/2026 | P1 | Sự kiện / UC21-25 | API sự kiện: tạo, sửa, hủy, danh sách (sắp diễn ra, đang diễn ra, đã kết thúc), chi tiết | L3, L4 | Tạo sự kiện trong dưới 2 phút | Chưa bắt đầu | — |
| V3 | 04/12/2026 | P1 | Sự kiện / UC26-28 | API đăng ký, hủy đăng ký, giới hạn sức chứa, danh sách đăng ký | V2 | Hết chỗ hoặc đăng ký trùng trả 409; chỉ hủy được trước giờ bắt đầu | Chưa bắt đầu | — |
| V4 | 05/12/2026 | P1 | Sự kiện / UC21-28 | Nối app với API sự kiện (ViewModel, Repository) | V1, V2, V3 | Thành viên đăng ký trong tối đa 3 thao tác | Chưa bắt đầu | — |
| V5 | 08/12/2026 | P1 | Sự kiện / UC22-23 | Gửi thông báo cho người đã đăng ký khi sự kiện bị sửa hoặc hủy | V2, Y3 | Người đã đăng ký nhận được thông báo | Chưa bắt đầu | — |
| V6 | 08/12/2026 | P1 | Thành viên / UC13 | Cho thành viên rời CLB hoặc khóa tài khoản, giữ lại lịch sử tham gia | T3 | Tài khoản khóa không đăng nhập được, lịch sử vẫn còn | Chưa bắt đầu | — |
| V7 | 10/12/2026 | P2 | Thành viên / UC12 | Đơn xin rời CLB: gửi đơn kèm lý do, trạng thái chờ duyệt | T3, V6 | Chủ nhiệm thấy và xử lý được đơn | Chưa bắt đầu | — |
| V8 | 11/12/2026 | P1 | Kiểm thử / - | Tự test module Sự kiện và sửa lỗi | V4 | Không còn lỗi nghiêm trọng | Chưa bắt đầu | — |
| Y8 | 11/12/2026 | P1 | Kiểm thử / - | Lập kế hoạch test case theo use case (ưu tiên P1) và mẫu ghi lỗi trên GitHub Issues<br>**Phân công:** Vy, Vân Anh | - | Có bảng test case cả nhóm dùng chung | Chưa bắt đầu | — |
| Y11 | 12/12/2026 | P1 | Báo cáo / - | Viết báo cáo kiểm thử<br>**Phân công:** Cả nhóm | Y10 | Báo cáo có số liệu đo và danh sách lỗi đã sửa | Chưa bắt đầu | — |
| Y12 | 12/12/2026 | P1 | Báo cáo / - | Tổng hợp báo cáo cuối: ghép phần từng người, thống nhất định dạng<br>**Phân công:** Cả nhóm | T11, V11, D10, L14, Y11 | Báo cáo đầy đủ, đúng định dạng | Chưa bắt đầu | — |
| C3 | 13/12/2026 | P1 | Demo / - | Tập demo cả nhóm theo kịch bản và slide<br>**Phân công:** Cả nhóm | V9, V10 | Chạy trôi chảy không lỗi | Chưa bắt đầu | — |
| V11 | 14/12/2026 | P1 | Báo cáo / - | Viết phần báo cáo module Sự kiện | V8 | Nộp cho Vy trước hạn | Chưa bắt đầu | — |
| V9 | 15/12/2026 | P1 | Demo / - | Làm slide thuyết trình và kịch bản demo | M5 (11/12) | Slide và kịch bản được cả nhóm duyệt | Chưa bắt đầu | — |
| V10 | 16/12/2026 | P1 | Demo / - | Quay video demo trên điện thoại thật | L13 | Video chạy đủ các tính năng chính | Chưa bắt đầu | — |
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
