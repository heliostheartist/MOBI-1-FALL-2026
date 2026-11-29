# Kế hoạch công việc cá nhân — Thiên

**Dự án:** Blow Nexus    
**Thời gian:** 23/11–17/12/2026    
**Số việc trong danh sách:** 17 (gồm việc giao chung và việc đồng giao nếu có)

## Công việc

| Mã | Hạn | Ưu tiên | Module / UC | Công việc | Phụ thuộc | Tiêu chí hoàn thành | Trạng thái | Ghi chú |
|---|---|---|---|---|---|---|---|---|
| C1 | 23/11/2026 | P1 | Chung / - | Họp khởi động: chốt API.md, quy ước nhánh Git (feature/&lt;module&gt;), cách review PR<br>**Phân công:** Cả nhóm | - | Mỗi người biết module và hạn của mình | Hoàn thành | — |
| T1 | 27/11/2026 | P1 | Thành viên / UC07-11 | Dựng UI XML từ Figma (dữ liệu giả): danh sách, tìm kiếm, lọc, chi tiết, form thêm/sửa | L1 | UI khớp Figma, điều hướng đủ các màn | Chưa bắt đầu | — |
| T2 | 29/11/2026 | P1 | Ban / UC14-19 | Dựng UI XML (dữ liệu giả): danh sách ban, form ban, gán thành viên, đổi vai trò | L1 | UI khớp Figma | Chưa bắt đầu | — |
| T3 | 01/12/2026 | P1 | Thành viên / UC07-11 | API thành viên: danh sách phân trang, tìm theo tên/MSSV, lọc ban/vai trò/trạng thái, chi tiết, thêm, sửa | L3, L4 | Test Postman đạt; tìm kiếm nhanh với 500 bản ghi thử | Chưa bắt đầu | — |
| T4 | 03/12/2026 | P1 | Thành viên / UC07-11 | Nối app với API thành viên (Retrofit, ViewModel, Repository) | T1, T3 | Thêm một thành viên trong dưới 1 phút | Chưa bắt đầu | — |
| T5 | 04/12/2026 | P1 | Thành viên / UC11 | Trạng thái thành viên (chờ duyệt, hoạt động, đã rời) và chặn thành viên chưa duyệt dùng các nhóm tính năng 4–7 | T3, L4 | Thành viên chưa duyệt gọi API sự kiện/điểm danh nhận 403 | Chưa bắt đầu | — |
| T6 | 04/12/2026 | P1 | Ban / UC14-16 | API + app: tạo, sửa, xóa ban | T2, L4 | CRUD ban chạy trên app | Chưa bắt đầu | — |
| T7 | 07/12/2026 | P1 | Ban / UC17-18 | Thêm/bớt thành viên vào ban, gán chức vụ (trưởng ban, phó ban, thành viên) | T4, T6 | Một thành viên gán được vào nhiều ban | Chưa bắt đầu | — |
| T8 | 07/12/2026 | P1 | Phân quyền / UC19 | Phân quyền vai trò Chủ nhiệm, BĐH, Thành viên (không có "thủ quỹ" vì đã bỏ thu chi) | T4, L4 | Đổi vai trò có hiệu lực ngay ở lần gọi API sau | Chưa bắt đầu | — |
| T9 | 10/12/2026 | P2 | Phân quyền / UC20 | Chuyển giao chức chủ nhiệm | T8 | Quyền chuyển đúng người, chủ nhiệm cũ trở thành BĐH | Chưa bắt đầu | — |
| T10 | 11/12/2026 | P1 | Kiểm thử / - | Tự test module Thành viên, Ban, Phân quyền và sửa lỗi | T7, T8 | Không còn lỗi nghiêm trọng | Chưa bắt đầu | — |
| Y9 | 11/12/2026 | P1 | Kiểm thử / - | Test chức năng toàn app theo test case, ghi lỗi, đo chỉ tiêu (mở app, điểm danh, thông báo)<br>**Phân công:** Thiên, Đạt | Y8, M5 (11/12) | Đạt ít nhất 90% test case | Chưa bắt đầu | — |
| Y11 | 12/12/2026 | P1 | Báo cáo / - | Viết báo cáo kiểm thử<br>**Phân công:** Cả nhóm | Y10 | Báo cáo có số liệu đo và danh sách lỗi đã sửa | Chưa bắt đầu | — |
| Y12 | 12/12/2026 | P1 | Báo cáo / - | Tổng hợp báo cáo cuối: ghép phần từng người, thống nhất định dạng<br>**Phân công:** Cả nhóm | T11, V11, D10, L14, Y11 | Báo cáo đầy đủ, đúng định dạng | Chưa bắt đầu | — |
| C3 | 13/12/2026 | P1 | Demo / - | Tập demo cả nhóm theo kịch bản và slide<br>**Phân công:** Cả nhóm | V9, V10 | Chạy trôi chảy không lỗi | Chưa bắt đầu | — |
| T11 | 14/12/2026 | P1 | Báo cáo / - | Viết phần báo cáo module (mô tả, giao diện, API, kết quả test) | T10 | Nộp cho Vy trước hạn | Chưa bắt đầu | — |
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
