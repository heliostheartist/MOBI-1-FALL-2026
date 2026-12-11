-- Dữ liệu mẫu, mọi mốc thời gian tính từ lúc chạy nên luôn có đủ 3 trạng thái.
INSERT INTO users (id, full_name, student_id, email, role) VALUES
 (1, 'Nguyễn Vân Anh', '22110000', 'vananh@student.edu.vn', 'BDH'),
 (2, 'Nguyễn Văn A',   '22110001', 'a@student.edu.vn', 'MEMBER'),
 (3, 'Trần Thị B',     '22110002', 'b@student.edu.vn', 'MEMBER'),
 (4, 'Lê Minh C',      '22110003', 'c@student.edu.vn', 'MEMBER'),
 (5, 'Phạm Quốc D',    '22110004', 'd@student.edu.vn', 'MEMBER'),
 (6, 'Thành viên 6', '22110006', 'tv6@student.edu.vn', 'MEMBER'),
 (7, 'Thành viên 7', '22110007', 'tv7@student.edu.vn', 'MEMBER'),
 (8, 'Thành viên 8', '22110008', 'tv8@student.edu.vn', 'MEMBER'),
 (9, 'Thành viên 9', '22110009', 'tv9@student.edu.vn', 'MEMBER'),
 (10, 'Thành viên 10', '22110010', 'tv10@student.edu.vn', 'MEMBER'),
 (11, 'Thành viên 11', '22110011', 'tv11@student.edu.vn', 'MEMBER'),
 (12, 'Thành viên 12', '22110012', 'tv12@student.edu.vn', 'MEMBER'),
 (13, 'Thành viên 13', '22110013', 'tv13@student.edu.vn', 'MEMBER'),
 (14, 'Thành viên 14', '22110014', 'tv14@student.edu.vn', 'MEMBER'),
 (15, 'Thành viên 15', '22110015', 'tv15@student.edu.vn', 'MEMBER');

INSERT INTO events (id, name, description, location, start_at, end_at, register_deadline, capacity, created_by, created_at, updated_at, cancelled_at, cancel_reason) VALUES
 (1, 'Hội thảo AI trong Android', 'Tìm hiểu cách tích hợp AI vào ứng dụng Android.', 'Hội trường A',
     DATE_ADD(UTC_TIMESTAMP(), INTERVAL 1 DAY), DATE_ADD(UTC_TIMESTAMP(), INTERVAL 1560 MINUTE),
     DATE_ADD(UTC_TIMESTAMP(), INTERVAL 21 HOUR), 50, 1, UTC_TIMESTAMP(), UTC_TIMESTAMP(), NULL, NULL),
 (2, 'Workshop Kotlin cơ bản', 'Buổi workshop giới thiệu Kotlin cho thành viên mới.', 'Phòng B1-203',
     DATE_ADD(UTC_TIMESTAMP(), INTERVAL 6 DAY), DATE_ADD(UTC_TIMESTAMP(), INTERVAL 150 HOUR),
     DATE_ADD(UTC_TIMESTAMP(), INTERVAL 5 DAY), 30, 1, UTC_TIMESTAMP(), UTC_TIMESTAMP(), NULL, NULL),
 (3, 'Họp CLB tháng 12', 'Tổng kết hoạt động và kế hoạch tháng tới.', 'Phòng CLB',
     DATE_ADD(UTC_TIMESTAMP(), INTERVAL -1 HOUR), DATE_ADD(UTC_TIMESTAMP(), INTERVAL 1 HOUR),
     DATE_ADD(UTC_TIMESTAMP(), INTERVAL -1 DAY), 40, 1, UTC_TIMESTAMP(), UTC_TIMESTAMP(), NULL, NULL),
 (4, 'Giao lưu cuối năm', 'Đã đủ người để thử lỗi 409 ở V3.', 'Sân trường',
     DATE_ADD(UTC_TIMESTAMP(), INTERVAL 16 DAY), DATE_ADD(UTC_TIMESTAMP(), INTERVAL 387 HOUR),
     DATE_ADD(UTC_TIMESTAMP(), INTERVAL 15 DAY), 3, 1, UTC_TIMESTAMP(), UTC_TIMESTAMP(), NULL, NULL),
 (5, 'Buổi chia sẻ Git & GitHub', 'Làm việc nhóm với Git.', 'Phòng B1-101',
     DATE_ADD(UTC_TIMESTAMP(), INTERVAL -72 HOUR), DATE_ADD(UTC_TIMESTAMP(), INTERVAL -70 HOUR),
     DATE_ADD(UTC_TIMESTAMP(), INTERVAL -96 HOUR), 25, 1, UTC_TIMESTAMP(), UTC_TIMESTAMP(), NULL, NULL),
 (6, 'Hackathon mini', 'Sự kiện đã bị hủy.', 'Hội trường B',
     DATE_ADD(UTC_TIMESTAMP(), INTERVAL 8 DAY), DATE_ADD(UTC_TIMESTAMP(), INTERVAL 200 HOUR),
     DATE_ADD(UTC_TIMESTAMP(), INTERVAL 7 DAY), 60, 1, UTC_TIMESTAMP(), UTC_TIMESTAMP(),
     DATE_ADD(UTC_TIMESTAMP(), INTERVAL -1 DAY), 'Không đủ nhân sự tổ chức');

INSERT INTO registrations (event_id, member_id, status, registered_at) VALUES
 (1, 2, 'registered', UTC_TIMESTAMP()),
 (3, 2, 'registered', UTC_TIMESTAMP()), (3, 3, 'registered', UTC_TIMESTAMP()), (3, 4, 'registered', UTC_TIMESTAMP()),
 (4, 2, 'registered', UTC_TIMESTAMP()), (4, 3, 'registered', UTC_TIMESTAMP()), (4, 4, 'registered', UTC_TIMESTAMP()),
 (5, 2, 'registered', UTC_TIMESTAMP()), (5, 3, 'registered', UTC_TIMESTAMP()),
 (6, 2, 'registered', UTC_TIMESTAMP());
