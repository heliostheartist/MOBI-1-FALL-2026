// Kiểm tra dữ liệu tạo / sửa sự kiện. Thông báo lỗi tiếng Việt để app hiển thị thẳng dưới từng ô.
const TZ = /(Z|[+-]\d{2}:?\d{2})$/;
const has = (o, k) => Object.prototype.hasOwnProperty.call(o, k);

function parseDate(v) {
  if (typeof v !== 'string' || !TZ.test(v.trim())) return null;
  const d = new Date(v.trim());
  return Number.isNaN(d.getTime()) ? null : d;
}
const DATE_HINT = 'Dùng ISO 8601 có múi giờ, ví dụ 2026-12-10T14:00:00+07:00';

/**
 * @param input    body request
 * @param existing null khi tạo; khi sửa là {name, description, location, start_at, end_at, register_deadline, capacity}
 * @returns { data, errors }
 */
function validateEvent(input, { existing = null, now = new Date() } = {}) {
  const errors = {};
  const out = existing ? { ...existing } : {};
  input = input && typeof input === 'object' ? input : {};
  const isCreate = !existing;

  if (isCreate || has(input, 'name')) {
    const v = typeof input.name === 'string' ? input.name.trim() : '';
    if (!v) errors.name = 'Nhập tên sự kiện';
    else if (v.length > 150) errors.name = 'Tên tối đa 150 ký tự';
    else out.name = v;
  }
  if (isCreate || has(input, 'description')) {
    const v = input.description == null ? '' : input.description;
    if (typeof v !== 'string') errors.description = 'Mô tả không hợp lệ';
    else if (v.trim().length > 2000) errors.description = 'Mô tả tối đa 2000 ký tự';
    else out.description = v.trim();
  }
  if (isCreate || has(input, 'location')) {
    const v = typeof input.location === 'string' ? input.location.trim() : '';
    if (!v) errors.location = 'Nhập địa điểm';
    else if (v.length > 200) errors.location = 'Địa điểm tối đa 200 ký tự';
    else out.location = v;
  }
  for (const k of ['start_at', 'end_at']) {
    if (isCreate || has(input, k)) {
      if (input[k] == null || input[k] === '') errors[k] = 'Bắt buộc';
      else {
        const d = parseDate(input[k]);
        if (!d) errors[k] = DATE_HINT; else out[k] = d;
      }
    }
  }
  if (isCreate || has(input, 'capacity')) {
    let c = input.capacity;
    if (typeof c === 'string' && /^\d+$/.test(c.trim())) c = Number(c);
    if (!Number.isInteger(c) || c < 1) errors.capacity = 'Sức chứa phải là số nguyên lớn hơn 0';
    else if (c > 10000) errors.capacity = 'Sức chứa tối đa 10000';
    else out.capacity = c;
  }
  // Hạn đăng ký: không bắt buộc, bỏ trống = đúng giờ bắt đầu
  if (has(input, 'register_deadline') && input.register_deadline != null && input.register_deadline !== '') {
    const d = parseDate(input.register_deadline);
    if (!d) errors.register_deadline = DATE_HINT; else out.register_deadline = d;
  } else if (isCreate || has(input, 'register_deadline')) {
    out.register_deadline = null;                       // dùng mặc định bên dưới
  } else if (existing && +existing.register_deadline === +existing.start_at && out.start_at) {
    out.register_deadline = out.start_at;               // hạn đang mặc định -> đi theo giờ bắt đầu mới
  }
  if (out.register_deadline == null && out.start_at) out.register_deadline = out.start_at;

  // Kiểm tra chéo
  if (!errors.start_at && !errors.end_at && out.start_at && out.end_at && out.end_at <= out.start_at) {
    errors.end_at = 'Giờ kết thúc phải sau giờ bắt đầu';
  }
  if (!errors.register_deadline && !errors.start_at && out.register_deadline && out.start_at
      && out.register_deadline > out.start_at) {
    errors.register_deadline = 'Hạn đăng ký phải trước giờ bắt đầu';
  }
  if (isCreate && !errors.start_at && out.start_at && out.start_at <= now) {
    errors.start_at = 'Thời gian bắt đầu phải ở tương lai';
  }
  return { data: out, errors };
}

module.exports = { validateEvent };
