# MOBI-1-FALL-2026

# Quy ước đặt tên file giao diện XML

- Giao diện thành viên: thêm tiền tố `tv_` vào đầu tên file, ví dụ `tv_screen.xml`.
- Giao diện quản trị: thêm tiền tố `qt_` vào đầu tên file, ví dụ `qt_screen.xml`.

# Quy ước Git

## Đặt tên nhánh

Dùng chữ thường, `kebab-case`, theo dạng `<loại>/<mô-tả-ngắn>`:

- `feat/<mo-ta>`: thêm tính năng
- `fix/<mo-ta>`: sửa lỗi
- `docs/<mo-ta>`: cập nhật tài liệu
- `refactor/<mo-ta>`: chỉnh cấu trúc mã, không đổi hành vi
- `chore/<mo-ta>`: việc bảo trì khác

Ví dụ: `feat/receipt-upload`, `docs/branch-commit-rules`.

## Nội dung commit

Theo dạng `<loại>(<mã>): <mô tả ngắn>`, dùng cùng các loại ở trên. `<mã>` là mã công việc liên quan. Mô tả bằng động từ, nêu đúng thay đổi và không kết thúc bằng dấu chấm.

Ví dụ: `feat(t1): adding UI xml`, `fix(d4): reject duplicate check-ins`, `docs(readme): update commit convention`.
