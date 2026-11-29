# Kế hoạch công việc cá nhân — Đạt

**Dự án:** Blow Nexus  
**Thời gian:** 23/11–17/12/2026  
**Số việc trong danh sách:** 16 (gồm việc giao chung và việc đồng giao nếu có)

## Công việc

### C1 · Chung · hạn 23/11/2026
- **Công việc:** Họp khởi động: chốt API.md, quy ước nhánh Git (feature/<module>), cách review PR
- **Use case:** -
- **Ưu tiên:** P1
- **Phụ thuộc:** -
- **Tiêu chí hoàn thành:** Mỗi người biết module và hạn của mình
- **Trạng thái ban đầu:** Hoàn thành
- **Phân công:** Cả nhóm

### D2 · Điểm danh · hạn 27/11/2026
- **Công việc:** Thử nghiệm kỹ thuật trên máy thật: CameraX + ML Kit quét QR, ZXing tạo QR (phần rủi ro nhất)
- **Use case:** UC29-30
- **Ưu tiên:** P1
- **Phụ thuộc:** -
- **Tiêu chí hoàn thành:** Quét được mã QR trên điện thoại thật, xin quyền camera đúng
- **Trạng thái ban đầu:** Chưa bắt đầu

### D1 · Điểm danh · hạn 28/11/2026
- **Công việc:** Dựng UI XML (dữ liệu giả): hiển thị QR, quét QR, điểm danh thủ công, có mặt/vắng, lịch sử, thống kê
- **Use case:** UC29-40
- **Ưu tiên:** P1
- **Phụ thuộc:** L1
- **Tiêu chí hoàn thành:** UI khớp Figma
- **Trạng thái ban đầu:** Chưa bắt đầu

### D3 · Điểm danh · hạn 02/12/2026
- **Công việc:** API tạo mã QR cho sự kiện: token ngẫu nhiên có thời hạn (POST /events/{id}/qr)
- **Use case:** UC29
- **Ưu tiên:** P1
- **Phụ thuộc:** L3, V2
- **Tiêu chí hoàn thành:** Token hết hạn thì bị từ chối
- **Trạng thái ban đầu:** Chưa bắt đầu

### D4 · Điểm danh · hạn 05/12/2026
- **Công việc:** API điểm danh: kiểm tra token, đã đăng ký, chống trùng (201 khi hợp lệ, 409 khi trùng)
- **Use case:** UC30
- **Ưu tiên:** P1
- **Phụ thuộc:** D3, V3
- **Tiêu chí hoàn thành:** Điểm danh hai lần trả 409
- **Trạng thái ban đầu:** Chưa bắt đầu

### D5 · Điểm danh · hạn 07/12/2026
- **Công việc:** Nối app: BĐH hiển thị QR, thành viên quét QR
- **Use case:** UC29-30
- **Ưu tiên:** P1
- **Phụ thuộc:** D2, D3, D4
- **Tiêu chí hoàn thành:** Điểm danh trong dưới 10 giây
- **Trạng thái ban đầu:** Chưa bắt đầu

### D6 · Điểm danh · hạn 08/12/2026
- **Công việc:** Điểm danh thủ công và danh sách có mặt/vắng đối chiếu với danh sách đăng ký
- **Use case:** UC31-32
- **Ưu tiên:** P1
- **Phụ thuộc:** D4
- **Tiêu chí hoàn thành:** BĐH điểm danh được khi không quét được
- **Trạng thái ban đầu:** Chưa bắt đầu

### D7 · Điểm danh · hạn 09/12/2026
- **Công việc:** Lịch sử tham gia cá nhân (đã đăng ký, đã có mặt)
- **Use case:** UC33
- **Ưu tiên:** P1
- **Phụ thuộc:** D4
- **Tiêu chí hoàn thành:** Danh sách khớp dữ liệu điểm danh
- **Trạng thái ban đầu:** Chưa bắt đầu

### D8 · Thống kê · hạn 11/12/2026
- **Công việc:** API và màn thống kê theo sự kiện và theo thành viên
- **Use case:** UC39-40
- **Ưu tiên:** P1
- **Phụ thuộc:** D4
- **Tiêu chí hoàn thành:** Số liệu khớp dữ liệu thật
- **Trạng thái ban đầu:** Chưa bắt đầu

### Y9 · Kiểm thử · hạn 11/12/2026
- **Công việc:** Test chức năng toàn app theo test case, ghi lỗi, đo chỉ tiêu (mở app, điểm danh, thông báo)
- **Use case:** -
- **Ưu tiên:** P1
- **Phụ thuộc:** Y8, M5 (11/12)
- **Tiêu chí hoàn thành:** Đạt ít nhất 90% test case
- **Trạng thái ban đầu:** Chưa bắt đầu
- **Phân công:** Thiên, Đạt

### D9 · Kiểm thử · hạn 12/12/2026
- **Công việc:** Tự test: điểm danh dưới 10 giây, không trùng, QR hết hạn, mất mạng
- **Use case:** -
- **Ưu tiên:** P1
- **Phụ thuộc:** D5, D6
- **Tiêu chí hoàn thành:** Không còn lỗi nghiêm trọng
- **Trạng thái ban đầu:** Chưa bắt đầu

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

### D10 · Báo cáo · hạn 14/12/2026
- **Công việc:** Viết phần báo cáo module Điểm danh và Thống kê
- **Use case:** -
- **Ưu tiên:** P1
- **Phụ thuộc:** D9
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
