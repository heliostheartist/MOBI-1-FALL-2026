import { Router } from 'express';
import jwt from 'jsonwebtoken';
import bcrypt from 'bcryptjs';
import { createHmac, randomInt, randomUUID } from 'node:crypto';
import fs from 'node:fs/promises';
import path from 'node:path';
import multer from 'multer';

const TOKEN_TTL_SECONDS = 7 * 24 * 60 * 60;
const RESET_TTL_MINUTES = 15;
const RESET_LIMIT = 5;
const BCRYPT_ROUNDS = 12;
const DB_TO_ROLE = { CHU_NHIEM: 'owner', BDH: 'exec', THANH_VIEN: 'member', owner: 'owner', exec: 'exec', member: 'member' };
const loginAttempts = new Map();
const forgotAttempts = new Map();

const asyncRoute = (handler) => (req, res, next) => Promise.resolve(handler(req, res, next)).catch(next);
const error = (res, status, code, message, details) => res.status(status).json({ error: { code, message, ...(details ? { details } : {}) } });
const isEmail = (value) => typeof value === 'string' && value.length <= 254 && /^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(value);
const passwordValid = (value) => typeof value === 'string' && value.length >= 8 && Buffer.byteLength(value, 'utf8') <= 72;
const digest = (userId, code, secret) => createHmac('sha256', secret).update(`${userId}:${code}`).digest('hex');

function limited(map, key, max = 5, windowMs = 15 * 60 * 1000) {
  const now = Date.now();
  const timestamps = (map.get(key) ?? []).filter((time) => now - time < windowMs);
  if (timestamps.length >= max) {
    map.set(key, timestamps);
    return true;
  }
  timestamps.push(now);
  map.set(key, timestamps);
  return false;
}

function cleanRateLimits(map) {
  if (map.size > 10_000) map.clear();
}

function makeToken(user, jwtSecret) {
  return jwt.sign(
    { role: DB_TO_ROLE[user.role] ?? user.role, ver: Number(user.token_version ?? 0) },
    jwtSecret,
    { subject: String(user.id), expiresIn: TOKEN_TTL_SECONDS }
  );
}

async function loadUser(pool, id) {
  const result = await pool.query(
    `SELECT u.id, u.full_name, u.email, u.mssv AS student_id, u.phone, u.avatar_url,
            u.role, u.status, u.created_at, u.password_hash, u.token_version,
            COALESCE(d.departments, '[]'::json) AS departments
     FROM users u
     LEFT JOIN LATERAL (
       SELECT json_agg(json_build_object('id', x.id, 'name', x.name, 'position', x.position) ORDER BY x.name) AS departments
       FROM (SELECT dep.id, dep.name, ud.position
             FROM department_members ud JOIN departments dep ON dep.id = ud.department_id
             WHERE ud.user_id = u.id) x
     ) d ON TRUE
     WHERE u.id = $1`, [id]
  );
  return result.rows[0] ?? null;
}

function publicUser(user) {
  return {
    id: user.id,
    full_name: user.full_name,
    email: user.email,
    student_id: user.student_id,
    phone: user.phone,
    avatar_url: user.avatar_url,
    role: DB_TO_ROLE[user.role] ?? user.role,
    status: user.status,
    departments: user.departments ?? []
  };
}

export function createAuthMiddleware({ pool, jwtSecret }) {
  return asyncRoute(async (req, res, next) => {
    const token = req.get('authorization')?.match(/^Bearer\s+(.+)$/i)?.[1];
    if (!token) return error(res, 401, 'UNAUTHORIZED', 'Vui lòng đăng nhập');
    let claims;
    try {
      claims = jwt.verify(token, jwtSecret);
    } catch (err) {
      const code = err?.name === 'TokenExpiredError' ? 'TOKEN_EXPIRED' : 'UNAUTHORIZED';
      return error(res, 401, code, code === 'TOKEN_EXPIRED' ? 'Phiên đăng nhập đã hết hạn' : 'Phiên đăng nhập không hợp lệ');
    }
    const result = await pool.query('SELECT id, role, status, token_version FROM users WHERE id = $1', [claims.sub]);
    const user = result.rows[0];
    if (!user || Number(user.token_version ?? 0) !== Number(claims.ver ?? 0)) {
      return error(res, 401, 'TOKEN_EXPIRED', 'Phiên đăng nhập đã hết hạn');
    }
    if (['left', 'locked'].includes(user.status)) return error(res, 403, 'ACCOUNT_DISABLED', 'Tài khoản đã bị vô hiệu hóa');
    req.user = { id: user.id, role: DB_TO_ROLE[user.role] ?? user.role, status: user.status };
    next();
  });
}

export function requireActiveMember(req, res, next) {
  if (req.user?.status === 'pending') {
    return error(res, 403, 'ACCOUNT_NOT_APPROVED', 'Tài khoản đang chờ duyệt, chưa thể sử dụng tính năng này');
  }
  if (req.user?.status !== 'active') {
    return error(res, 403, 'ACCOUNT_DISABLED', 'Tài khoản đã bị vô hiệu hóa');
  }
  return next();
}

export function requireRole(...roles) {
  return (req, res, next) => {
    if (req.user?.status === 'pending') {
      return error(res, 403, 'ACCOUNT_NOT_APPROVED', 'Tài khoản đang chờ duyệt, chưa thể sử dụng tính năng quản trị');
    }
    if (req.user?.status !== 'active') {
      return error(res, 403, 'ACCOUNT_DISABLED', 'Tài khoản đã bị vô hiệu hóa');
    }
    return roles.includes(req.user?.role)
      ? next()
      : error(res, 403, 'FORBIDDEN', 'Bạn không có quyền thực hiện thao tác này');
  };
}

export function createAuthRouter({ pool, jwtSecret, mailer, uploadDir, publicUrl }) {
  if (!pool || !jwtSecret) throw new Error('createAuthRouter requires pool and jwtSecret');
  const router = Router();
  const authenticate = createAuthMiddleware({ pool, jwtSecret });
  const upload = multer({
    storage: multer.memoryStorage(),
    limits: { fileSize: 2 * 1024 * 1024, files: 1 },
    fileFilter: (req, file, cb) => cb(null, ['image/jpeg', 'image/png'].includes(file.mimetype))
  }).single('file');

  router.post('/auth/login', asyncRoute(async (req, res) => {
    cleanRateLimits(loginAttempts);
    const email = typeof req.body?.email === 'string' ? req.body.email.trim().toLowerCase() : '';
    const password = req.body?.password;
    const key = `${req.ip}:${email}`;
    if (limited(loginAttempts, key)) return error(res, 429, 'TOO_MANY_REQUESTS', 'Vui lòng đợi 15 phút rồi thử lại');
    if (!isEmail(email) || typeof password !== 'string') return error(res, 400, 'VALIDATION_ERROR', 'Email hoặc mật khẩu không hợp lệ');
    const result = await pool.query('SELECT id, role, status, password_hash, token_version FROM users WHERE lower(email) = $1', [email]);
    const user = result.rows[0];
    const passwordMatches = user?.password_hash ? await bcrypt.compare(password, user.password_hash) : false;
    if (!user || !passwordMatches) return error(res, 401, 'UNAUTHORIZED', 'Email hoặc mật khẩu không đúng');
    if (['left', 'locked'].includes(user.status)) return error(res, 403, 'ACCOUNT_DISABLED', 'Tài khoản đã bị vô hiệu hóa');
    loginAttempts.delete(key);
    const profile = await loadUser(pool, user.id);
    res.json({ data: { token: makeToken(user, jwtSecret), expires_in: TOKEN_TTL_SECONDS, user: publicUser(profile) } });
  }));

  router.post('/auth/logout', authenticate, (req, res) => {
    // JWT is stateless; the app clears its local token. Device token removal is
    // handled by the notifications module when FCM is configured.
    res.json({ data: { message: 'Đã đăng xuất' } });
  });

  router.post('/auth/forgot-password', asyncRoute(async (req, res) => {
    cleanRateLimits(forgotAttempts);
    const email = typeof req.body?.email === 'string' ? req.body.email.trim().toLowerCase() : '';
    const generic = { data: { message: 'Nếu email tồn tại, hướng dẫn đặt lại mật khẩu đã được gửi' } };
    if (!isEmail(email)) return error(res, 400, 'VALIDATION_ERROR', 'Email không hợp lệ', { email: 'Nhập địa chỉ email hợp lệ' });
    if (limited(forgotAttempts, `${req.ip}:${email}`)) return error(res, 429, 'TOO_MANY_REQUESTS', 'Vui lòng đợi 15 phút rồi thử lại');
    const result = await pool.query('SELECT id, email, full_name FROM users WHERE lower(email) = $1', [email]);
    const user = result.rows[0];
    if (!user) return res.json(generic);

    if (mailer) {
      const code = String(randomInt(0, 1_000_000)).padStart(6, '0');
      await pool.query('UPDATE password_reset_codes SET used_at = now() WHERE user_id = $1 AND used_at IS NULL', [user.id]);
      await pool.query(
        `INSERT INTO password_reset_codes (user_id, code_hash, attempts, expires_at)
         VALUES ($1, $2, 0, now() + ($3 * interval '1 minute'))`,
        [user.id, digest(user.id, code, jwtSecret), RESET_TTL_MINUTES]
      );
      try {
        await mailer.sendMail({
          from: process.env.MAIL_FROM,
          to: user.email,
          subject: 'Mã đặt lại mật khẩu Blow Nexus',
          text: `Xin chào ${user.full_name}, mã đặt lại mật khẩu của bạn là ${code}. Mã có hiệu lực trong ${RESET_TTL_MINUTES} phút.`
        });
      } catch {
        console.error('Password reset email delivery failed');
      }
    }
    res.json(generic);
  }));

  router.post('/auth/reset-password', asyncRoute(async (req, res) => {
    const email = typeof req.body?.email === 'string' ? req.body.email.trim().toLowerCase() : '';
    const code = typeof req.body?.code === 'string' ? req.body.code.trim() : '';
    const newPassword = req.body?.new_password;
    if (!isEmail(email) || !/^\d{6}$/.test(code) || !passwordValid(newPassword)) {
      return error(res, 400, 'VALIDATION_ERROR', 'Thông tin đặt lại mật khẩu không hợp lệ', {
        ...(!isEmail(email) ? { email: 'Email không hợp lệ' } : {}),
        ...(!/^\d{6}$/.test(code) ? { code: 'Mã phải gồm 6 chữ số' } : {}),
        ...(!passwordValid(newPassword) ? { new_password: 'Mật khẩu phải từ 8 đến 72 byte' } : {})
      });
    }
    const userResult = await pool.query('SELECT id FROM users WHERE lower(email) = $1', [email]);
    const user = userResult.rows[0];
    if (!user) return error(res, 400, 'VALIDATION_ERROR', 'Mã không hợp lệ hoặc đã hết hạn');
    const client = await pool.connect();
    try {
      await client.query('BEGIN');
      const codeResult = await client.query(
        `SELECT id, code_hash, attempts FROM password_reset_codes
         WHERE user_id = $1 AND used_at IS NULL AND expires_at > now()
         ORDER BY created_at DESC LIMIT 1 FOR UPDATE`, [user.id]
      );
      const reset = codeResult.rows[0];
      if (!reset || reset.attempts >= RESET_LIMIT) {
        await client.query('COMMIT');
        return error(res, 400, 'VALIDATION_ERROR', 'Mã không hợp lệ hoặc đã hết hạn');
      }
      if (digest(user.id, code, jwtSecret) !== reset.code_hash) {
        await client.query(
          `UPDATE password_reset_codes SET attempts = attempts + 1,
           used_at = CASE WHEN attempts + 1 >= $2 THEN now() ELSE used_at END WHERE id = $1`,
          [reset.id, RESET_LIMIT]
        );
        await client.query('COMMIT');
        return error(res, 400, 'VALIDATION_ERROR', 'Mã không hợp lệ hoặc đã hết hạn');
      }
      const passwordHash = await bcrypt.hash(newPassword, BCRYPT_ROUNDS);
      await client.query('UPDATE users SET password_hash = $1, token_version = token_version + 1 WHERE id = $2', [passwordHash, user.id]);
      await client.query('UPDATE password_reset_codes SET used_at = now() WHERE user_id = $1 AND used_at IS NULL', [user.id]);
      await client.query('COMMIT');
    } catch (err) {
      await client.query('ROLLBACK');
      throw err;
    } finally {
      client.release();
    }
    res.json({ data: { message: 'Đã đặt lại mật khẩu' } });
  }));

  router.put('/auth/change-password', authenticate, asyncRoute(async (req, res) => {
    const { old_password: oldPassword, new_password: newPassword } = req.body ?? {};
    if (!passwordValid(oldPassword) || !passwordValid(newPassword) || oldPassword === newPassword) {
      return error(res, 400, 'VALIDATION_ERROR', 'Mật khẩu mới phải khác mật khẩu cũ và có từ 8 đến 72 byte');
    }
    const client = await pool.connect();
    try {
      await client.query('BEGIN');
      const result = await client.query('SELECT password_hash FROM users WHERE id = $1 FOR UPDATE', [req.user.id]);
      const matches = result.rows[0]?.password_hash && await bcrypt.compare(oldPassword, result.rows[0].password_hash);
      if (!matches) {
        await client.query('ROLLBACK');
        return error(res, 400, 'VALIDATION_ERROR', 'Mật khẩu hiện tại không đúng');
      }
      const passwordHash = await bcrypt.hash(newPassword, BCRYPT_ROUNDS);
      const update = await client.query(
        'UPDATE users SET password_hash = $1, token_version = token_version + 1 WHERE id = $2 RETURNING id, role, token_version',
        [passwordHash, req.user.id]
      );
      await client.query('UPDATE password_reset_codes SET used_at = now() WHERE user_id = $1 AND used_at IS NULL', [req.user.id]);
      await client.query('COMMIT');
      res.json({ data: { message: 'Đã đổi mật khẩu', token: makeToken(update.rows[0], jwtSecret), expires_in: TOKEN_TTL_SECONDS } });
    } catch (err) {
      await client.query('ROLLBACK');
      throw err;
    } finally {
      client.release();
    }
  }));

  router.get('/me', authenticate, asyncRoute(async (req, res) => {
    const user = await loadUser(pool, req.user.id);
    if (!user) return error(res, 404, 'NOT_FOUND', 'Không tìm thấy tài khoản');
    res.json({ data: publicUser(user) });
  }));

  router.put('/me', authenticate, asyncRoute(async (req, res) => {
    const fields = Object.keys(req.body ?? {});
    if (fields.length !== 1 || fields[0] !== 'phone') return error(res, 400, 'VALIDATION_ERROR', 'Chỉ được cập nhật trường phone', { fields: 'Trường không được hỗ trợ' });
    const phone = req.body.phone;
    if (phone !== null && (typeof phone !== 'string' || !/^(?:0|\+84)\d{8,10}$/.test(phone))) {
      return error(res, 400, 'VALIDATION_ERROR', 'Số điện thoại không hợp lệ', { phone: 'Dùng đầu số 0 hoặc +84 và theo sau 8–10 chữ số' });
    }
    const update = await pool.query('UPDATE users SET phone = $1 WHERE id = $2 RETURNING id', [phone, req.user.id]);
    if (!update.rowCount) return error(res, 404, 'NOT_FOUND', 'Không tìm thấy tài khoản');
    res.json({ data: publicUser(await loadUser(pool, req.user.id)) });
  }));

  router.post('/me/avatar', authenticate, (req, res, next) => {
    upload(req, res, (err) => {
      if (err) {
        if (err instanceof multer.MulterError && err.code === 'LIMIT_FILE_SIZE') return error(res, 400, 'VALIDATION_ERROR', 'Ảnh tối đa 2 MB');
        return error(res, 400, 'VALIDATION_ERROR', 'Chỉ chấp nhận ảnh JPG hoặc PNG');
      }
      next();
    });
  }, asyncRoute(async (req, res) => {
    if (!req.file) return error(res, 400, 'VALIDATION_ERROR', 'Thiếu file ảnh', { file: 'Chọn ảnh JPG hoặc PNG' });
    const isJpeg = req.file.mimetype === 'image/jpeg' && req.file.buffer.subarray(0, 3).equals(Buffer.from([0xff, 0xd8, 0xff]));
    const isPng = req.file.mimetype === 'image/png' && req.file.buffer.subarray(0, 8).equals(Buffer.from([137, 80, 78, 71, 13, 10, 26, 10]));
    if (!isJpeg && !isPng) return error(res, 400, 'VALIDATION_ERROR', 'File không phải ảnh JPG hoặc PNG hợp lệ');
    const extension = isPng ? 'png' : 'jpg';
    const filename = `${randomUUID()}.${extension}`;
    await fs.mkdir(uploadDir, { recursive: true });
    await fs.writeFile(path.join(uploadDir, filename), req.file.buffer, { flag: 'wx' });
    const base = (publicUrl || `${req.protocol}://${req.get('host')}`).replace(/\/$/, '');
    const avatarUrl = `${base}/uploads/${filename}`;
    const update = await pool.query('UPDATE users SET avatar_url = $1 WHERE id = $2 RETURNING id', [avatarUrl, req.user.id]);
    if (!update.rowCount) return error(res, 404, 'NOT_FOUND', 'Không tìm thấy tài khoản');
    res.json({ data: { avatar_url: avatarUrl } });
  }));

  return router;
}
