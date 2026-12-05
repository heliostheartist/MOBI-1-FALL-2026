# Kế hoạch công việc — Vân Anh

**Dự án:** Blow Nexus  
**Kỳ kế hoạch:** 23/11–17/12/2026  
**Phạm vi cá nhân:** 18 dòng gồm việc chung và việc phối hợp  
**Tiến độ theo workbook ngày 05/12/2026:** 4 hoàn thành · 1 đang làm · 13 chưa bắt đầu  
**Ưu tiên:** 17 việc P1 · 1 việc P2 (P2 là phần cắt trước nếu trễ)

## Công việc

| Hạn | Mã · phân hệ / UC | Công việc & đối chiếu UI | Phụ thuộc | Hoàn tất khi | Tiến độ · ghi chú |
|---|---|---|---|---|---|
| 23/11/2026 | **C1** · Chung / - | Họp khởi động: chốt API.md, quy ước nhánh Git (feature/`<module>`), cách review PR | - | Mỗi người biết module và hạn của mình | Hoàn thành · P1 |
| 28/11/2026 | **V1** · Sự kiện / UC21-28 | Dựng UI XML (dữ liệu giả): danh sách sự kiện (Sắp diễn ra/Đang diễn ra/Đã kết thúc), tìm kiếm, chi tiết, form tạo sự kiện, màn quản lý sự kiện BCN<br>**UI:** TV-05, TV-06, QT-04, QT-13, QT-14<br>**Ghi chú:** Khớp màn 05, 06, 14, 24, 25 | L1 | UI khớp Figma | Hoàn thành · P1 |
| 02/12/2026 | **V2** · Sự kiện / UC21-25 | API sự kiện: tạo, sửa, hủy, danh sách (sắp diễn ra, đang diễn ra, đã kết thúc), chi tiết<br>**UI:** QT-04 | L3, L4 | Tạo sự kiện trong dưới 2 phút | Hoàn thành · P1 |
| 04/12/2026 | **V3** · Sự kiện / UC26-28 | API đăng ký tham gia, hủy đăng ký, giới hạn sức chứa (VD: 42/60 chỗ), hạn đăng ký | V2 | Hết chỗ hoặc đăng ký trùng trả 409; chỉ hủy được trước giờ bắt đầu | Hoàn thành · P1 |
| 05/12/2026 | **V4** · Sự kiện / UC21-28 | Nối app với API sự kiện (ViewModel, Repository) cho cả luồng Thành viên & BCN | V1, V2, V3 | Thành viên đăng ký trong tối đa 3 thao tác | Đang làm · P1 |
| 07/12/2026 | **V12** · Thành viên / UC12-13 | Dựng UI XML (dữ liệu giả) các màn mới: TV-11 Đơn xin rời CLB, TV-13 Đã rời CLB<br>**UI:** TV-11, TV-13<br>**Ghi chú:** Màn TV-11, TV-13 (2 màn) | L1 | UI khớp Figma; TV-10 mở được TV-11, duyệt đơn xong ra TV-13 | Chưa bắt đầu · P1 |
| 08/12/2026 | **V5** · Sự kiện / UC22-23 | Gửi thông báo cho người đã đăng ký khi sự kiện bị sửa hoặc hủy | V2, Y3 | Người đã đăng ký nhận được thông báo | Chưa bắt đầu · P1 |
| 08/12/2026 | **V6** · Thành viên / UC13 | Quản lý thành viên rời CLB / khóa tài khoản, giữ lại lịch sử tham gia<br>**UI:** TV-13, QT-19, QT-21, QT-22<br>**Ghi chú:** UI chia hỗ trợ: Long phụ trách TV-13, QT-21, QT-22; Vy phụ trách QT-19. Vân Anh vẫn phụ trách nghiệp vụ/API của V6. | T3 | Tài khoản khóa không đăng nhập được, lịch sử vẫn còn | Chưa bắt đầu · P1 |
| 10/12/2026 | **V7** · Thành viên / UC12 | Đơn xin rời CLB: gửi đơn kèm lý do, trạng thái chờ duyệt<br>**UI:** TV-11, TV-12, TV-13, QT-19, QT-20<br>**Ghi chú:** UI chia hỗ trợ: Vân Anh phụ trách TV-11; Vy phụ trách TV-12, QT-19, QT-20. Vân Anh vẫn phụ trách nghiệp vụ/API của V7. | T3, V6 | Chủ nhiệm thấy và xử lý được đơn | Chưa bắt đầu · P2 |
| 11/12/2026 | **V8** · Kiểm thử / - | Tự test module Sự kiện và sửa lỗi | V4 | Không còn lỗi nghiêm trọng | Chưa bắt đầu · P1 |
| 11/12/2026 | **Y8** · Kiểm thử / - | Lập kế hoạch test case theo use case (ưu tiên P1) và mẫu ghi lỗi trên GitHub Issues | - | Có bảng test case cả nhóm dùng chung | Chưa bắt đầu · P1 |
| 12/12/2026 | **Y11** · Báo cáo / - | Viết báo cáo kiểm thử | Y10 | Báo cáo có số liệu đo và danh sách lỗi đã sửa | Chưa bắt đầu · P1 |
| 12/12/2026 | **Y12** · Báo cáo / - | Tổng hợp báo cáo cuối: ghép phần từng người, thống nhất định dạng | T11, V11, D10, L14, Y11 | Báo cáo đầy đủ, đúng định dạng | Chưa bắt đầu · P1 |
| 13/12/2026 | **C3** · Demo / - | Tập demo cả nhóm theo kịch bản và slide | V9, V10 | Chạy trôi chảy không lỗi | Chưa bắt đầu · P1 |
| 14/12/2026 | **V11** · Báo cáo / - | Viết phần báo cáo module Sự kiện | V8 | Nộp cho Vy trước hạn | Chưa bắt đầu · P1 |
| 15/12/2026 | **V9** · Demo / - | Làm slide thuyết trình và kịch bản demo | M5 (11/12) | Slide và kịch bản được cả nhóm duyệt | Chưa bắt đầu · P1 |
| 16/12/2026 | **V10** · Demo / - | Quay video demo trên điện thoại thật | L13 | Video chạy đủ các tính năng chính | Chưa bắt đầu · P1 |
| 17/12/2026 | **C4** · Nộp / - | Báo cáo ngày 17/12 | Y12, C3 | Hoàn thành | Chưa bắt đầu · P1 |

## Màn hình UI phụ trách

Danh sách dưới đây ghép theo sheet **Đối chiếu màn hình UI**; việc dùng chung có thể xuất hiện ở nhiều kế hoạch cá nhân.

| ID / màn | Module · liên quan | Đối chiếu & luồng | Trạng thái UI |
|---|---|---|---|
| **TV-05** · 05 · Danh sách sự kiện.png | Sự kiện · UC21, UC24 / V1 | Danh sách sự kiện<br>Tìm kiếm, tab Sắp diễn ra / Đang diễn ra / Đã kết thúc, số lượng đăng ký | Đã có UI |
| **TV-06** · 06 · Chi tiết sự kiện.png | Sự kiện · UC25-27 / V1 | Chi tiết sự kiện (Thành viên)<br>Thời gian, địa điểm, số chỗ còn lại (42/60), hạn đăng ký, nút Đăng ký tham gia<br>**Luồng:** Sau đăng ký cập nhật trạng thái và sức chứa ngay; dùng cùng cách trình bày trạng thái như TV-05. | Đã có UI |
| **QT-04** · 4 · Tạo sự kiện.png | Sự kiện · UC21 / V1, V2 | Tạo sự kiện mới<br>Tên, mô tả, ngày, khung giờ, địa điểm, số lượng tối đa, hạn ĐK, checkbox gửi TB toàn CLB<br>**Luồng:** Dùng chung nhãn và quy tắc ngày giờ/số chỗ với TV-06; sau tạo về QT-13 hoặc mở QT-14. | Đã có UI |
| **QT-13** · 13 · Sự kiện ban chủ nhiệm.png | Sự kiện · UC21-24 / V1 | Quản lý sự kiện (BCN)<br>Nút + Tạo sự kiện mới, tìm kiếm, danh sách sự kiện quản lý<br>**Luồng:** Sau tạo sự kiện từ QT-04 quay lại danh sách; dùng cùng trạng thái/tìm kiếm với TV-05; chọn sự kiện mở QT-14. | Đã có UI |
| **QT-14** · 14 · Chi tiết sự kiện quản trị.png | Sự kiện & Điểm danh · UC22-23, UC29 / V1, D1 | Chi tiết sự kiện (Chế độ quản lý)<br>Thống kê 42 ĐK · 60 chỗ · 34 điểm danh; nút Mở mã QR điểm danh & Xem danh sách điểm danh<br>**Luồng:** Thông tin khớp TV-06; CTA QR và danh sách điểm danh mở QT-05/QT-06. Đặt rõ Sửa/Hủy và quay lại đúng chi tiết sau thao tác. | Đã có UI |
| **TV-11** · 11 · Đơn xin rời CLB.png | Thành viên · UC12 / V7, V12 | Gửi đơn xin rời CLB<br>Form gửi đơn kèm lý do để BCN xem xét.<br>**Luồng:** Từ TV-10 mở form; sau gửi chuyển sang TV-12 xem trạng thái chờ duyệt. UI: Vân Anh giữ màn gửi đơn vì đang phụ trách flow nghiệp vụ UC12 (V7). | Đã có UI |
| **TV-13** · 13 · Đã rời CLB.png | Thành viên · UC12-13 / V6, V7, V12 | Xác nhận đã rời CLB<br>Trạng thái tài khoản sau khi yêu cầu rời CLB được duyệt.<br>**Luồng:** Nêu rõ trạng thái và lối thoát/đăng nhập phù hợp; thống nhất với QT-22 khi tài khoản bị khóa. UI: Vân Anh dựng trạng thái rời CLB (giữ logic V6/V7); đồng bộ quyền/tài khoản với Long (L15). | Đã có UI |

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
