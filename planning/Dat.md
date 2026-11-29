# Kế hoạch công việc cá nhân — Đạt

**Dự án:** Blow Nexus    
**Thời gian:** 23/11–17/12/2026    
**Số việc trong danh sách:** 16 (gồm việc giao chung và việc đồng giao nếu có)

## Công việc

| Mã | Hạn | Ưu tiên | Module / UC | Công việc | Phụ thuộc | Tiêu chí hoàn thành | Trạng thái | Ghi chú |
|---|---|---|---|---|---|---|---|---|
| C1 | 23/11/2026 | P1 | Chung / - | Họp khởi động: chốt API.md, quy ước nhánh Git (feature/&lt;module&gt;), cách review PR<br>**Phân công:** Cả nhóm | - | Mỗi người biết module và hạn của mình | Hoàn thành | — |
| D2 | 27/11/2026 | P1 | Điểm danh / UC29-30 | Thử nghiệm kỹ thuật trên máy thật: CameraX + ML Kit quét QR, ZXing tạo QR (phần rủi ro nhất) | - | Quét được mã QR trên điện thoại thật, xin quyền camera đúng | Chưa bắt đầu | — |
| D1 | 28/11/2026 | P1 | Điểm danh / UC29-40 | Dựng UI XML (dữ liệu giả): hiển thị QR, quét QR, điểm danh thủ công, có mặt/vắng, lịch sử, thống kê | L1 | UI khớp Figma | Chưa bắt đầu | — |
| D3 | 02/12/2026 | P1 | Điểm danh / UC29 | API tạo mã QR cho sự kiện: token ngẫu nhiên có thời hạn (POST /events/{id}/qr) | L3, V2 | Token hết hạn thì bị từ chối | Chưa bắt đầu | — |
| D4 | 05/12/2026 | P1 | Điểm danh / UC30 | API điểm danh: kiểm tra token, đã đăng ký, chống trùng (201 khi hợp lệ, 409 khi trùng) | D3, V3 | Điểm danh hai lần trả 409 | Chưa bắt đầu | — |
| D5 | 07/12/2026 | P1 | Điểm danh / UC29-30 | Nối app: BĐH hiển thị QR, thành viên quét QR | D2, D3, D4 | Điểm danh trong dưới 10 giây | Chưa bắt đầu | — |
| D6 | 08/12/2026 | P1 | Điểm danh / UC31-32 | Điểm danh thủ công và danh sách có mặt/vắng đối chiếu với danh sách đăng ký | D4 | BĐH điểm danh được khi không quét được | Chưa bắt đầu | — |
| D7 | 09/12/2026 | P1 | Điểm danh / UC33 | Lịch sử tham gia cá nhân (đã đăng ký, đã có mặt) | D4 | Danh sách khớp dữ liệu điểm danh | Chưa bắt đầu | — |
| D8 | 11/12/2026 | P1 | Thống kê / UC39-40 | API và màn thống kê theo sự kiện và theo thành viên | D4 | Số liệu khớp dữ liệu thật | Chưa bắt đầu | — |
| Y9 | 11/12/2026 | P1 | Kiểm thử / - | Test chức năng toàn app theo test case, ghi lỗi, đo chỉ tiêu (mở app, điểm danh, thông báo)<br>**Phân công:** Thiên, Đạt | Y8, M5 (11/12) | Đạt ít nhất 90% test case | Chưa bắt đầu | — |
| D9 | 12/12/2026 | P1 | Kiểm thử / - | Tự test: điểm danh dưới 10 giây, không trùng, QR hết hạn, mất mạng | D5, D6 | Không còn lỗi nghiêm trọng | Chưa bắt đầu | — |
| Y11 | 12/12/2026 | P1 | Báo cáo / - | Viết báo cáo kiểm thử<br>**Phân công:** Cả nhóm | Y10 | Báo cáo có số liệu đo và danh sách lỗi đã sửa | Chưa bắt đầu | — |
| Y12 | 12/12/2026 | P1 | Báo cáo / - | Tổng hợp báo cáo cuối: ghép phần từng người, thống nhất định dạng<br>**Phân công:** Cả nhóm | T11, V11, D10, L14, Y11 | Báo cáo đầy đủ, đúng định dạng | Chưa bắt đầu | — |
| C3 | 13/12/2026 | P1 | Demo / - | Tập demo cả nhóm theo kịch bản và slide<br>**Phân công:** Cả nhóm | V9, V10 | Chạy trôi chảy không lỗi | Chưa bắt đầu | — |
| D10 | 14/12/2026 | P1 | Báo cáo / - | Viết phần báo cáo module Điểm danh và Thống kê | D9 | Nộp cho Vy trước hạn | Chưa bắt đầu | — |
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
