# Kế hoạch công việc cá nhân — Thiên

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

### T1 · Thành viên · hạn 27/11/2026
- **Công việc:** Dựng UI XML từ Figma (dữ liệu giả): danh sách, tìm kiếm, lọc, chi tiết, form thêm/sửa
- **Use case:** UC07-11
- **Ưu tiên:** P1
- **Phụ thuộc:** L1
- **Tiêu chí hoàn thành:** UI khớp Figma, điều hướng đủ các màn
- **Trạng thái ban đầu:** Chưa bắt đầu

### T2 · Ban · hạn 29/11/2026
- **Công việc:** Dựng UI XML (dữ liệu giả): danh sách ban, form ban, gán thành viên, đổi vai trò
- **Use case:** UC14-19
- **Ưu tiên:** P1
- **Phụ thuộc:** L1
- **Tiêu chí hoàn thành:** UI khớp Figma
- **Trạng thái ban đầu:** Chưa bắt đầu

### T3 · Thành viên · hạn 01/12/2026
- **Công việc:** API thành viên: danh sách phân trang, tìm theo tên/MSSV, lọc ban/vai trò/trạng thái, chi tiết, thêm, sửa
- **Use case:** UC07-11
- **Ưu tiên:** P1
- **Phụ thuộc:** L3, L4
- **Tiêu chí hoàn thành:** Test Postman đạt; tìm kiếm nhanh với 500 bản ghi thử
- **Trạng thái ban đầu:** Chưa bắt đầu

### T4 · Thành viên · hạn 03/12/2026
- **Công việc:** Nối app với API thành viên (Retrofit, ViewModel, Repository)
- **Use case:** UC07-11
- **Ưu tiên:** P1
- **Phụ thuộc:** T1, T3
- **Tiêu chí hoàn thành:** Thêm một thành viên trong dưới 1 phút
- **Trạng thái ban đầu:** Chưa bắt đầu

### T5 · Thành viên · hạn 04/12/2026
- **Công việc:** Trạng thái thành viên (chờ duyệt, hoạt động, đã rời) và chặn thành viên chưa duyệt dùng các nhóm tính năng 4–7
- **Use case:** UC11
- **Ưu tiên:** P1
- **Phụ thuộc:** T3, L4
- **Tiêu chí hoàn thành:** Thành viên chưa duyệt gọi API sự kiện/điểm danh nhận 403
- **Trạng thái ban đầu:** Chưa bắt đầu

### T6 · Ban · hạn 04/12/2026
- **Công việc:** API + app: tạo, sửa, xóa ban
- **Use case:** UC14-16
- **Ưu tiên:** P1
- **Phụ thuộc:** T2, L4
- **Tiêu chí hoàn thành:** CRUD ban chạy trên app
- **Trạng thái ban đầu:** Chưa bắt đầu

### T7 · Ban · hạn 07/12/2026
- **Công việc:** Thêm/bớt thành viên vào ban, gán chức vụ (trưởng ban, phó ban, thành viên)
- **Use case:** UC17-18
- **Ưu tiên:** P1
- **Phụ thuộc:** T4, T6
- **Tiêu chí hoàn thành:** Một thành viên gán được vào nhiều ban
- **Trạng thái ban đầu:** Chưa bắt đầu

### T8 · Phân quyền · hạn 07/12/2026
- **Công việc:** Phân quyền vai trò Chủ nhiệm, BĐH, Thành viên (không có "thủ quỹ" vì đã bỏ thu chi)
- **Use case:** UC19
- **Ưu tiên:** P1
- **Phụ thuộc:** T4, L4
- **Tiêu chí hoàn thành:** Đổi vai trò có hiệu lực ngay ở lần gọi API sau
- **Trạng thái ban đầu:** Chưa bắt đầu

### T9 · Phân quyền · hạn 10/12/2026
- **Công việc:** Chuyển giao chức chủ nhiệm
- **Use case:** UC20
- **Ưu tiên:** P2
- **Phụ thuộc:** T8
- **Tiêu chí hoàn thành:** Quyền chuyển đúng người, chủ nhiệm cũ trở thành BĐH
- **Trạng thái ban đầu:** Chưa bắt đầu

### T10 · Kiểm thử · hạn 11/12/2026
- **Công việc:** Tự test module Thành viên, Ban, Phân quyền và sửa lỗi
- **Use case:** -
- **Ưu tiên:** P1
- **Phụ thuộc:** T7, T8
- **Tiêu chí hoàn thành:** Không còn lỗi nghiêm trọng
- **Trạng thái ban đầu:** Chưa bắt đầu

### Y9 · Kiểm thử · hạn 11/12/2026
- **Công việc:** Test chức năng toàn app theo test case, ghi lỗi, đo chỉ tiêu (mở app, điểm danh, thông báo)
- **Use case:** -
- **Ưu tiên:** P1
- **Phụ thuộc:** Y8, M5 (11/12)
- **Tiêu chí hoàn thành:** Đạt ít nhất 90% test case
- **Trạng thái ban đầu:** Chưa bắt đầu
- **Phân công:** Thiên, Đạt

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

### T11 · Báo cáo · hạn 14/12/2026
- **Công việc:** Viết phần báo cáo module (mô tả, giao diện, API, kết quả test)
- **Use case:** -
- **Ưu tiên:** P1
- **Phụ thuộc:** T10
- **Tiêu chí hoàn thành:** Nộp cho Vy trước hạn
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
