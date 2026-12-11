# Kế hoạch công việc — Thiên

**Dự án:** Blow Nexus  
**Kỳ kế hoạch:** 23/11–17/12/2026  
**Phạm vi cá nhân:** 18 dòng gồm việc chung và việc phối hợp  
**Tiến độ theo workbook ngày 05/12/2026:** 4 hoàn thành · 3 đang làm · 11 chưa bắt đầu  
**Ưu tiên:** 17 việc P1 · 1 việc P2 (P2 là phần cắt trước nếu trễ)

## Công việc

| Hạn | Mã · phân hệ / UC | Công việc & đối chiếu UI | Phụ thuộc | Hoàn tất khi | Tiến độ · ghi chú |
|---|---|---|---|---|---|
| 23/11/2026 | **C1** · Chung / - | Họp khởi động: chốt API.md, quy ước nhánh Git (feature/`<module>`), cách review PR | - | Mỗi người biết module và hạn của mình | Hoàn thành · P1 |
| 27/11/2026 | **T1** · Thành viên / UC07-11 | Dựng UI XML từ Figma (dữ liệu giả): danh sách thành viên theo ban, tìm kiếm theo tên/MSSV, xem chi tiết<br>**UI:** QT-02, QT-10, QT-11<br>**Ghi chú:** Khớp màn 12, 20, 21 (lưu ý: màn 20 tiêu đề Ban Nhân sự nhưng subtext ghi ban Kỹ thuật — cần sửa text) | L1 | UI khớp Figma, điều hướng đủ các màn | Hoàn thành · P1 |
| 29/11/2026 | **T2** · Ban / UC14-19 | Dựng UI XML (dữ liệu giả): danh sách ban, nút + Tạo ban, phân quyền vai trò hệ thống (Thành viên, Trưởng ban, Ban điều hành)<br>**UI:** QT-03, QT-12<br>**Ghi chú:** Khớp màn 13, 23 (tổng 128 TV, 4 ban chuyên môn) | L1 | UI khớp Figma | Hoàn thành · P1 |
| 01/12/2026 | **T3** · Thành viên / UC07-11 | API thành viên: danh sách phân trang theo ban, tìm theo tên/MSSV, lọc vai trò/trạng thái, chi tiết<br>**Ghi chú:** Chậm 1 ngày so với 01/12 | L3, L4 | Test Postman đạt; tìm kiếm nhanh với 500 bản ghi thử | Hoàn thành · P1 |
| 03/12/2026 | **T4** · Thành viên / UC07-11 | Nối app với API thành viên (Retrofit, ViewModel, Repository) | T1, T3 | Thêm một thành viên trong dưới 1 phút | Hoàn thành · P1 |
| 04/12/2026 | **T5** · Thành viên / UC11 | Trạng thái thành viên (Đang hoạt động, chờ duyệt, đã rời) và chặn quyền truy cập tính năng quản trị | T3, L4 | Thành viên chưa duyệt gọi API sự kiện/điểm danh nhận 403 | Hoàn thành · P1 |
| 04/12/2026 | **T6** · Ban / UC14-16 | API + app: tạo ban (+ Tạo ban), sửa thông tin ban | T2, L4 | CRUD ban chạy trên app | Hoàn thành · P1 |
| 07/12/2026 | **T12** · Phân quyền / UC13, UC20 | Dựng UI XML (dữ liệu giả) các màn mới: QT-23 Chuyển giao Chủ nhiệm, QT-22 Tài khoản đã khóa<br>**UI:** QT-22, QT-23<br>**Ghi chú:** Đã dựng và nối luồng QT-23 sang màn xác nhận QT-24; QT-22 hiển thị trạng thái khóa, trạng thái thành viên còn hiệu lực và dữ liệu lịch sử được giữ lại theo QT-21. | L1 | UI khớp Figma; QT-23 sang được QT-24, QT-22 khớp kết quả QT-21 | Hoàn thành · P1 |
| 07/12/2026 | **T7** · Ban / UC17-18 | Điều phối thành viên trong ban, gán chức vụ Trưởng ban | T4, T6 | Một thành viên gán được vào nhiều ban | Chưa bắt đầu · P1 |
| 07/12/2026 | **T8** · Phân quyền / UC19 | Phân quyền vai trò hệ thống: Thành viên, Trưởng ban, Ban điều hành, Chủ nhiệm (khớp màn 23)<br>**UI:** QT-12, QT-18 | T4, L4 | Đổi vai trò có hiệu lực ngay ở lần gọi API sau | Chưa bắt đầu · P1 |
| 10/12/2026 | **T9** · Phân quyền / UC20 | Chuyển giao chức chủ nhiệm<br>**UI:** QT-18, QT-23, QT-24, QT-25<br>**Ghi chú:** UI chia hỗ trợ: Thiên phụ trách QT-23; Đạt phụ trách QT-24, QT-25. Thiên vẫn phụ trách nghiệp vụ/API của T9. | T8 | Quyền chuyển đúng người, chủ nhiệm cũ trở thành BĐH | Chưa bắt đầu · P2 |
| 11/12/2026 | **T10** · Kiểm thử / - | Tự test module Thành viên, Ban, Phân quyền và sửa lỗi | T7, T8 | Không còn lỗi nghiêm trọng | Chưa bắt đầu · P1 |
| 11/12/2026 | **Y9** · Kiểm thử / - | Test chức năng toàn app theo test case, ghi lỗi, đo chỉ tiêu (mở app, điểm danh, thông báo) | Y8, M5 (11/12) | Đạt ít nhất 90% test case | Chưa bắt đầu · P1 |
| 12/12/2026 | **Y11** · Báo cáo / - | Viết báo cáo kiểm thử | Y10 | Báo cáo có số liệu đo và danh sách lỗi đã sửa | Chưa bắt đầu · P1 |
| 12/12/2026 | **Y12** · Báo cáo / - | Tổng hợp báo cáo cuối: ghép phần từng người, thống nhất định dạng | T11, V11, D10, L14, Y11 | Báo cáo đầy đủ, đúng định dạng | Chưa bắt đầu · P1 |
| 13/12/2026 | **C3** · Demo / - | Tập demo cả nhóm theo kịch bản và slide | V9, V10 | Chạy trôi chảy không lỗi | Chưa bắt đầu · P1 |
| 14/12/2026 | **T11** · Báo cáo / - | Viết phần báo cáo module (mô tả, giao diện, API, kết quả test) | T10 | Nộp cho Vy trước hạn | Chưa bắt đầu · P1 |
| 17/12/2026 | **C4** · Nộp / - | Báo cáo ngày 17/12 | Y12, C3 | Hoàn thành | Chưa bắt đầu · P1 |

## Màn hình UI phụ trách

Danh sách dưới đây ghép theo sheet **Đối chiếu màn hình UI**; việc dùng chung có thể xuất hiện ở nhiều kế hoạch cá nhân.

| ID / màn | Module · liên quan | Đối chiếu & luồng | Trạng thái UI |
|---|---|---|---|
| **QT-02** · 2 · Thành viên ban Truyền thông.png | Thành viên & Ban · UC07-10 / T1 | Danh sách thành viên Ban Truyền thông<br>Hiển thị 48 TV, Trưởng ban, tìm theo họ tên/MSSV, vai trò từng thành viên<br>**Luồng:** Dùng chung mẫu hàng thành viên, tìm kiếm, vai trò và trạng thái với QT-10/QT-11; thống nhất điều hướng vào chi tiết. | Đã có UI |
| **QT-03** · 3 · Ban và thành viên.png | Ban · UC14-18 / T2 | Ban & Phân quyền<br>Tổng 128 TV, 4 ban chuyên môn (Truyền thông, Kỹ thuật, Sự kiện, Hậu cần), nút + Tạo ban<br>**Luồng:** Nút Tạo ban theo mẫu CTA/form thống nhất; điều hướng phân quyền sang QT-12. | Đã có UI |
| **QT-10** · 10 · Thành viên ban Nhân sự.png | Thành viên & Ban · UC07-10 / T1 | Danh sách thành viên Ban Nhân sự<br>Lỗi UI nhỏ: Header ghi "Ban Nhân sự" nhưng bên dưới ghi "ban Kỹ thuật" (36 TV) — cần đồng bộ<br>**Luồng:** Sửa subtext ‘ban Kỹ thuật’ thành ‘Ban Nhân sự’; dùng chung mẫu danh sách/tìm kiếm/vai trò với QT-02/QT-11. | Cần chỉnh text |
| **QT-11** · 11 · Thành viên ban Sự kiện.png | Thành viên & Ban · UC07-10 / T1 | Danh sách thành viên Ban Sự kiện<br>Hiển thị 28 TV, Trưởng ban Trần Nguyễn Phương Vy, tìm kiếm theo tên/MSSV<br>**Luồng:** Đồng bộ mẫu danh sách, tìm kiếm và hành động thành viên với QT-02/QT-10. | Đã có UI |
| **QT-12** · 12 · Phân quyền thành viên.png | Phân quyền · UC19 / T2, T8 | Phân quyền vai trò hệ thống<br>Chọn vai trò: Thành viên / Trưởng ban / Ban điều hành (chỉ Chủ nhiệm được đổi)<br>**Luồng:** Sau đổi vai trò xác nhận và quay lại danh sách. Flow chuyển giao Chủ nhiệm đặt ở QT-23→QT-24→QT-25. | Đã có UI |
| **QT-22** · 22 · Tài khoản đã khóa.png | Tài khoản · UC13 / V6, T12 | Trạng thái tài khoản đã khóa<br>Thông báo tài khoản đã bị khóa.<br>**Luồng:** Khớp kết quả thao tác QT-21; giữ nguyên lịch sử tham gia như tiêu chí task. UI: Thiên dựng trạng thái tài khoản khóa; khớp kết quả QT-21 (Long) và yêu cầu giữ lịch sử. | Đã có UI |
| **QT-23** · 23 · Chuyển giao Chủ nhiệm.png | Phân quyền · UC20 / T9, T12 | Chọn người nhận chuyển giao Chủ nhiệm<br>Khởi tạo chuyển giao chức Chủ nhiệm cho thành viên đủ điều kiện.<br>**Luồng:** Từ QT-18 mở; nêu rõ người nhận và vai trò sau chuyển giao; tiếp tục QT-24. UI: Thiên giữ màn khởi tạo chuyển giao theo nghiệp vụ T9; Đạt phụ trách hai màn xác nhận/kết quả tiếp theo. | Đã có UI |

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
