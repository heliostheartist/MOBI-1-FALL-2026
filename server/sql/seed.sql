-- Dữ liệu mẫu cho PostgreSQL, dùng cùng cấu trúc với base_schema.sql.
-- Chạy sau base_schema.sql và auth_schema.sql. Script có thể chạy lại:
-- tài khoản/sự kiện/đăng ký đã tồn tại sẽ không bị ghi đè.

BEGIN;

-- Người tham gia mẫu chỉ dùng để hiển thị danh sách đăng ký.
-- Muốn đăng nhập bằng tài khoản demo, dùng `npm run db:seed:demo`.
INSERT INTO public.users (full_name, mssv, email, password_hash, role, status)
VALUES
  ('Nguyễn Văn A', 'EVT-DEMO-001', 'event.member01@blownexus.test', '!seed-disabled', 'THANH_VIEN', 'active'),
  ('Trần Thị B',   'EVT-DEMO-002', 'event.member02@blownexus.test', '!seed-disabled', 'THANH_VIEN', 'active'),
  ('Lê Minh C',    'EVT-DEMO-003', 'event.member03@blownexus.test', '!seed-disabled', 'THANH_VIEN', 'active'),
  ('Phạm Quốc D',  'EVT-DEMO-004', 'event.member04@blownexus.test', '!seed-disabled', 'THANH_VIEN', 'active'),
  ('Hoàng Thu E',  'EVT-DEMO-005', 'event.member05@blownexus.test', '!seed-disabled', 'THANH_VIEN', 'active'),
  ('Đỗ Gia F',     'EVT-DEMO-006', 'event.member06@blownexus.test', '!seed-disabled', 'THANH_VIEN', 'active'),
  ('Vũ Hải G',     'EVT-DEMO-007', 'event.member07@blownexus.test', '!seed-disabled', 'THANH_VIEN', 'active'),
  ('Bùi Lan H',    'EVT-DEMO-008', 'event.member08@blownexus.test', '!seed-disabled', 'THANH_VIEN', 'active'),
  ('Đặng Minh I',  'EVT-DEMO-009', 'event.member09@blownexus.test', '!seed-disabled', 'THANH_VIEN', 'active'),
  ('Phan Ngọc K',  'EVT-DEMO-010', 'event.member10@blownexus.test', '!seed-disabled', 'THANH_VIEN', 'active'),
  ('Mai Anh L',    'EVT-DEMO-011', 'event.member11@blownexus.test', '!seed-disabled', 'THANH_VIEN', 'active'),
  ('Đỗ Hoàng M',   'EVT-DEMO-012', 'event.member12@blownexus.test', '!seed-disabled', 'THANH_VIEN', 'active'),
  ('Ngô Hà N',     'EVT-DEMO-013', 'event.member13@blownexus.test', '!seed-disabled', 'THANH_VIEN', 'active'),
  ('Lý Thanh P',   'EVT-DEMO-014', 'event.member14@blownexus.test', '!seed-disabled', 'THANH_VIEN', 'active')
ON CONFLICT DO NOTHING;

-- Tên cột và kiểu thời gian khớp public.events trong base_schema.sql.
-- PostgreSQL dùng CURRENT_TIMESTAMP + INTERVAL, không dùng DATE_ADD/UTC_TIMESTAMP.
INSERT INTO public.events
  (title, description, location, start_time, end_time, register_deadline, capacity, status, created_by)
SELECT seed.title, seed.description, seed.location,
       CURRENT_TIMESTAMP + seed.starts_in,
       CURRENT_TIMESTAMP + seed.ends_in,
       CURRENT_TIMESTAMP + seed.starts_in,
       seed.capacity, seed.status,
       (SELECT u.id
          FROM public.users u
         WHERE u.role IN ('CHU_NHIEM', 'BDH') AND u.status = 'active'
         ORDER BY CASE u.role WHEN 'CHU_NHIEM' THEN 0 ELSE 1 END, u.id
         LIMIT 1)
  FROM (VALUES
    ('Hội thảo AI trong Android', 'Tìm hiểu cách tích hợp AI vào ứng dụng Android.', 'Hội trường A', INTERVAL '1 day',   INTERVAL '26 hours', 50, 'upcoming'),
    ('Workshop Kotlin cơ bản',   'Buổi workshop giới thiệu Kotlin cho thành viên mới.', 'Phòng B1-203', INTERVAL '6 days',  INTERVAL '150 hours', 30, 'upcoming'),
    ('Họp CLB tháng 12',         'Tổng kết hoạt động và kế hoạch tháng tới.', 'Phòng CLB', INTERVAL '-1 hour', INTERVAL '1 hour', 40, 'ongoing'),
    ('Giao lưu cuối năm',        'Sự kiện mẫu đã đủ người để xem trạng thái hết chỗ.', 'Sân trường', INTERVAL '16 days', INTERVAL '387 hours', 3, 'upcoming'),
    ('Buổi chia sẻ Git & GitHub','Làm việc nhóm với Git.', 'Phòng B1-101', INTERVAL '-72 hours', INTERVAL '-70 hours', 25, 'ended'),
    ('Hackathon mini',           'Sự kiện mẫu đã bị hủy.', 'Hội trường B', INTERVAL '8 days', INTERVAL '200 hours', 60, 'cancelled')
  ) AS seed(title, description, location, starts_in, ends_in, capacity, status)
 WHERE NOT EXISTS (
   SELECT 1 FROM public.events existing WHERE existing.title = seed.title
 );

-- Đăng ký mẫu được nối bằng email/title thay vì ID cố định, nên chạy được
-- trên database có ID tự sinh khác nhau và không tạo dòng đăng ký trùng.
INSERT INTO public.event_registrations (event_id, user_id, status)
SELECT e.id, u.id, 'registered'
  FROM (VALUES
    ('Hội thảo AI trong Android', 'event.member01@blownexus.test'),
    ('Họp CLB tháng 12', 'event.member01@blownexus.test'),
    ('Họp CLB tháng 12', 'event.member02@blownexus.test'),
    ('Họp CLB tháng 12', 'event.member03@blownexus.test'),
    ('Giao lưu cuối năm', 'event.member01@blownexus.test'),
    ('Giao lưu cuối năm', 'event.member02@blownexus.test'),
    ('Giao lưu cuối năm', 'event.member03@blownexus.test'),
    ('Buổi chia sẻ Git & GitHub', 'event.member01@blownexus.test'),
    ('Buổi chia sẻ Git & GitHub', 'event.member02@blownexus.test'),
    ('Hackathon mini', 'event.member01@blownexus.test')
  ) AS seed(event_title, member_email)
  JOIN public.events e ON e.title = seed.event_title
  JOIN public.users u ON u.email = seed.member_email
 WHERE NOT EXISTS (
   SELECT 1 FROM public.event_registrations r
    WHERE r.event_id = e.id AND r.user_id = u.id
 );

COMMIT;
