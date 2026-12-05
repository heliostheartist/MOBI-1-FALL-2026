# Kế hoạch công việc — Đạt

**Dự án:** Blow Nexus  
**Kỳ kế hoạch:** 23/11–17/12/2026  
**Phạm vi cá nhân:** 17 dòng gồm việc chung và việc phối hợp  
**Tiến độ theo workbook ngày 05/12/2026:** 4 hoàn thành · 1 đang làm · 12 chưa bắt đầu  
**Ưu tiên:** 17 việc P1 · 0 việc P2 (P2 là phần cắt trước nếu trễ)

## Công việc

| Hạn | Mã · phân hệ / UC | Công việc & đối chiếu UI | Phụ thuộc | Hoàn tất khi | Tiến độ · ghi chú |
|---|---|---|---|---|---|
| 23/11/2026 | **C1** · Chung / - | Họp khởi động: chốt API.md, quy ước nhánh Git (feature/`<module>`), cách review PR | - | Mỗi người biết module và hạn của mình | Hoàn thành · P1 |
| 27/11/2026 | **D2** · Điểm danh / UC29-30 | Thử nghiệm kỹ thuật trên máy thật: CameraX + ML Kit quét QR (kèm đèn flash), ZXing tạo QR<br>**UI:** TV-07 | - | Quét được mã QR trên điện thoại thật, xin quyền camera đúng | Hoàn thành · P1 |
| 28/11/2026 | **D1** · Điểm danh / UC29-40 | Dựng UI XML (dữ liệu giả): mở mã QR điểm danh (countdown 45s), quét QR + bật flash, điểm danh thành công, theo dõi điểm danh (Có mặt/Chưa có mặt), thống kê<br>**UI:** TV-07, TV-08, QT-05, QT-06, QT-08, QT-14<br>**Ghi chú:** Khớp màn 07, 08, 15, 16, 18 | L1 | UI khớp Figma | Hoàn thành · P1 |
| 02/12/2026 | **D3** · Điểm danh / UC29 | API tạo & tái tạo mã QR cho sự kiện: token ngẫu nhiên có hiệu lực ngắn (45s) (POST /events/{id}/qr)<br>**UI:** QT-05 | L3, V2 | Token hết hạn thì bị từ chối | Hoàn thành · P1 |
| 05/12/2026 | **D4** · Điểm danh / UC30 | API điểm danh: kiểm tra token, đã đăng ký trước, chống trùng (201 khi hợp lệ, 409 khi trùng) | D3, V3 | Điểm danh hai lần trả 409 | Đang làm · P1 |
| 07/12/2026 | **D11** · Phân quyền / UC12, UC20 | Dựng UI XML (dữ liệu giả) các màn mới: QT-24 Xác nhận chuyển giao, QT-25 Chuyển giao thành công, QT-20 Xác nhận duyệt rời CLB<br>**UI:** QT-20, QT-24, QT-25<br>**Ghi chú:** Màn QT-24, QT-25, QT-20 (3 màn) | L1 | UI khớp Figma; QT-23→QT-24→QT-25 liền mạch, QT-20 quay lại QT-19 | Chưa bắt đầu · P1 |
| 07/12/2026 | **D5** · Điểm danh / UC29-30 | Nối app: BĐH hiển thị QR, thành viên quét QR<br>**UI:** TV-08 | D2, D3, D4 | Điểm danh trong dưới 10 giây | Chưa bắt đầu · P1 |
| 08/12/2026 | **D6** · Điểm danh / UC31-32 | Điểm danh thủ công và danh sách có mặt/vắng đối chiếu với danh sách đăng ký<br>**UI:** QT-06 | D4 | BĐH điểm danh được khi không quét được | Chưa bắt đầu · P1 |
| 09/12/2026 | **D7** · Điểm danh / UC33 | Lịch sử tham gia cá nhân (đã đăng ký, đã có mặt)<br>**UI:** TV-10 | D4 | Danh sách khớp dữ liệu điểm danh | Chưa bắt đầu · P1 |
| 11/12/2026 | **D8** · Thống kê / UC39-40 | API và màn thống kê theo sự kiện và theo thành viên<br>**UI:** QT-08 | D4 | Số liệu khớp dữ liệu thật | Chưa bắt đầu · P1 |
| 11/12/2026 | **Y9** · Kiểm thử / - | Test chức năng toàn app theo test case, ghi lỗi, đo chỉ tiêu (mở app, điểm danh, thông báo) | Y8, M5 (11/12) | Đạt ít nhất 90% test case | Chưa bắt đầu · P1 |
| 12/12/2026 | **D9** · Kiểm thử / - | Tự test: điểm danh dưới 10 giây, không trùng, QR hết hạn, mất mạng | D5, D6 | Không còn lỗi nghiêm trọng | Chưa bắt đầu · P1 |
| 12/12/2026 | **Y11** · Báo cáo / - | Viết báo cáo kiểm thử | Y10 | Báo cáo có số liệu đo và danh sách lỗi đã sửa | Chưa bắt đầu · P1 |
| 12/12/2026 | **Y12** · Báo cáo / - | Tổng hợp báo cáo cuối: ghép phần từng người, thống nhất định dạng | T11, V11, D10, L14, Y11 | Báo cáo đầy đủ, đúng định dạng | Chưa bắt đầu · P1 |
| 13/12/2026 | **C3** · Demo / - | Tập demo cả nhóm theo kịch bản và slide | V9, V10 | Chạy trôi chảy không lỗi | Chưa bắt đầu · P1 |
| 14/12/2026 | **D10** · Báo cáo / - | Viết phần báo cáo module Điểm danh và Thống kê | D9 | Nộp cho Vy trước hạn | Chưa bắt đầu · P1 |
| 17/12/2026 | **C4** · Nộp / - | Báo cáo ngày 17/12 | Y12, C3 | Hoàn thành | Chưa bắt đầu · P1 |

## Màn hình UI phụ trách

Danh sách dưới đây ghép theo sheet **Đối chiếu màn hình UI**; việc dùng chung có thể xuất hiện ở nhiều kế hoạch cá nhân.

| ID / màn | Module · liên quan | Đối chiếu & luồng | Trạng thái UI |
|---|---|---|---|
| **TV-07** · 07 · Quét điểm danh.png | Điểm danh · UC30 / D1, D2 | Quét QR điểm danh<br>Khung camera quét QR, nút Bật đèn flash, hướng dẫn điểm danh thủ công<br>**Luồng:** Đặt quyền camera/flash và hướng dẫn lỗi trong cùng khung quét; quét thành công chuyển sang TV-08. | Đã có UI |
| **TV-08** · 08 · Điểm danh thành công.png | Điểm danh · UC30 / D1, D5 | Xác nhận điểm danh thành công<br>Hiển thị tên sự kiện, họ tên, MSSV, thời gian check-in, trạng thái Đúng giờ<br>**Luồng:** Có CTA quay về TV-04 Trang chủ hoặc TV-05 danh sách sự kiện; thống nhất mẫu xác nhận thành công. | Đã có UI |
| **TV-10** · 10 · Hồ sơ cá nhân.png | Tài khoản & Điểm danh · UC04-06, UC33 / L7, L8, D7 | Cá nhân & Lịch sử tham gia<br>Thẻ thành viên, số buổi tham gia, % chuyên cần, sửa hồ sơ, lịch sử, đổi MK, đăng xuất<br>**Luồng:** Nhóm thao tác Sửa hồ sơ, Đổi mật khẩu, Lịch sử và Đăng xuất; dùng mẫu form/nút Lưu-Hủy nhất quán. Từ hồ sơ mở TV-11 gửi đơn rời CLB; xem trạng thái ở TV-12. | Đã có UI |
| **QT-05** · 5 · Mã QR điểm danh.png | Điểm danh · UC29 / D1, D3 | Hiển thị mã QR điểm danh (BĐH)<br>Mã QR động hiệu lực 45s, đếm số đã có mặt (34/42), nút Tạo lại mã QR<br>**Luồng:** Từ QT-14 mở QR; bộ đếm 45 giây và nút tạo lại phải làm mới cùng lúc. | Đã có UI |
| **QT-06** · 6 · Danh sách điểm danh.png | Điểm danh · UC31-32 / D1, D6 | Theo dõi & Điểm danh thủ công<br>Thống kê ĐK/Có mặt/Chưa có mặt, tìm kiếm, nút Điểm danh thủ công<br>**Luồng:** Từ QT-14 mở danh sách; sau điểm danh thủ công cập nhật ngay số Có mặt/Chưa có mặt và xác nhận kết quả. | Đã có UI |
| **QT-08** · 8 · Thống kê hoạt động.png | Thống kê · UC39-40 / D1, D8 | Thống kê hoạt động CLB<br>Lọc theo tháng, biểu đồ cột tỷ lệ tham gia T8–T11, tỷ lệ theo từng sự kiện, TV tích cực<br>**Luồng:** Giữ cách gọi trạng thái/tỷ lệ thống nhất với dashboard QT-01; có đường quay lại tổng quan. | Đã có UI |
| **QT-14** · 14 · Chi tiết sự kiện quản trị.png | Sự kiện & Điểm danh · UC22-23, UC29 / V1, D1 | Chi tiết sự kiện (Chế độ quản lý)<br>Thống kê 42 ĐK · 60 chỗ · 34 điểm danh; nút Mở mã QR điểm danh & Xem danh sách điểm danh<br>**Luồng:** Thông tin khớp TV-06; CTA QR và danh sách điểm danh mở QT-05/QT-06. Đặt rõ Sửa/Hủy và quay lại đúng chi tiết sau thao tác. | Đã có UI |
| **QT-20** · 20 · Xác nhận duyệt rời CLB.png | Thành viên · UC12 / V7, D11 | Xác nhận duyệt đơn rời CLB<br>Xác nhận thao tác duyệt đơn xin rời CLB.<br>**Luồng:** Từ QT-19 mở xác nhận; hoàn tất cập nhật trạng thái ở TV-13 và quay lại QT-19. UI hỗ trợ: Đạt dựng xác nhận duyệt theo mẫu xác nhận QT-24; Vân Anh xác nhận quy tắc UC12 và trạng thái trả về TV-13. | Đã có UI |
| **QT-24** · 24 · Xác nhận chuyển giao.png | Phân quyền · UC20 / T9, D11 | Xác nhận chuyển giao Chủ nhiệm<br>Xác nhận người nhận và hệ quả đổi quyền.<br>**Luồng:** Hiển thị rõ Chủ nhiệm mới/cũ và quyền sau chuyển giao; xác nhận xong sang QT-25. UI hỗ trợ: Đạt dựng xác nhận theo mẫu trạng thái đã dùng; Thiên rà lại vai trò trước/sau chuyển giao. | Đã có UI |
| **QT-25** · 25 · Chuyển giao thành công.png | Phân quyền · UC20 / T9, D11 | Xác nhận chuyển giao thành công<br>Thông báo chuyển giao Chủ nhiệm đã hoàn tất.<br>**Luồng:** Xác nhận Chủ nhiệm mới là người nhận; Chủ nhiệm cũ thành BĐH theo tiêu chí task. UI hỗ trợ: Đạt dựng kết quả thành công; Thiên xác nhận Chủ nhiệm cũ/mới và quyền sau chuyển giao. | Đã có UI |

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
