import { Router } from 'express';

const ROLES = new Set(['owner', 'exec', 'member']);
const STATUSES = new Set(['pending', 'active', 'left', 'locked']);
const DB_ROLES = { owner: 'CHU_NHIEM', exec: 'BDH', member: 'THANH_VIEN' };

function badRequest(res, message, details = {}) {
  return res.status(400).json({ error: { code: 'VALIDATION_ERROR', message, details } });
}

function parsePositiveInt(value, fallback, max = Number.MAX_SAFE_INTEGER) {
  if (value === undefined) return fallback;
  if (!/^\d+$/.test(String(value))) return null;
  const parsed = Number(value);
  return parsed > 0 && parsed <= max ? parsed : null;
}

const asyncRoute = (handler) => (req, res, next) => Promise.resolve(handler(req, res, next)).catch(next);

/**
 * Build the members API router. `authenticate` and `requireAdmin` can be the
 * shared middleware from the host API; defaults are provided for this standalone
 * starter so the endpoints remain protected when run directly.
 */
export function createMembersRouter({ pool, authenticate, requireAdmin }) {
  if (!pool) throw new Error('createMembersRouter requires a PostgreSQL pool');
  const router = Router();
  const auth = authenticate ?? ((req, res, next) => {
    const header = req.get('authorization') ?? '';
    const token = header.match(/^Bearer\s+(.+)$/i)?.[1];
    if (!token) return res.status(401).json({ error: { code: 'UNAUTHORIZED', message: 'Vui lòng đăng nhập' } });
    try {
      req.user = req.app.locals.verifyToken(token);
      next();
    } catch {
      return res.status(401).json({ error: { code: 'UNAUTHORIZED', message: 'Phiên đăng nhập không hợp lệ' } });
    }
  });
  const admin = requireAdmin ?? ((req, res, next) => {
    if (!['owner', 'exec'].includes(req.user?.role)) {
      return res.status(403).json({ error: { code: 'FORBIDDEN', message: 'Bạn không có quyền thực hiện thao tác này' } });
    }
    next();
  });

  router.get('/', auth, admin, asyncRoute(async (req, res) => {
    const page = parsePositiveInt(req.query.page, 1);
    const limit = parsePositiveInt(req.query.limit, 20, 100);
    const departmentId = req.query.department_id === undefined
      ? undefined : parsePositiveInt(req.query.department_id, null);
    const role = req.query.role;
    const status = req.query.status;
    if (!page) return badRequest(res, 'page phải là số nguyên dương');
    if (!limit) return badRequest(res, 'limit phải từ 1 đến 100');
    if (req.query.department_id !== undefined && !departmentId) return badRequest(res, 'department_id không hợp lệ');
    if (role !== undefined && !ROLES.has(role)) return badRequest(res, 'role không hợp lệ', { role: 'Giá trị không được hỗ trợ' });
    if (status !== undefined && !STATUSES.has(status)) return badRequest(res, 'status không hợp lệ', { status: 'Giá trị không được hỗ trợ' });

    const q = String(req.query.q ?? '').trim();
    if (q.length > 100) return badRequest(res, 'q không được dài quá 100 ký tự');
    const values = [];
    const where = [];
    const add = (value) => { values.push(value); return `$${values.length}`; };
    if (q) {
      const pattern = `%${q.replace(/[\\%_]/g, '\\$&')}%`;
      const p = add(pattern);
      where.push(`(u.full_name ILIKE ${p} ESCAPE E'\\\\' OR u.mssv ILIKE ${p} ESCAPE E'\\\\')`);
    }
    if (departmentId) where.push(`EXISTS (SELECT 1 FROM department_members udx WHERE udx.user_id = u.id AND udx.department_id = ${add(departmentId)})`);
    if (role) where.push(`u.role = ${add(DB_ROLES[role])}`);
    if (status) where.push(`u.status = ${add(status)}`);
    const clause = where.length ? `WHERE ${where.join(' AND ')}` : '';
    const totalResult = await pool.query(`SELECT COUNT(*)::int AS total FROM users u ${clause}`, values);
    const total = totalResult.rows[0].total;
    const offset = (page - 1) * limit;
    const dataValues = [...values, limit, offset];
    const limitParam = `$${values.length + 1}`;
    const offsetParam = `$${values.length + 2}`;
    const result = await pool.query(
      `SELECT u.id, u.full_name, u.mssv AS student_id, u.email, u.avatar_url,
              CASE u.role WHEN 'CHU_NHIEM' THEN 'owner' WHEN 'BDH' THEN 'exec' ELSE 'member' END AS role,
              u.status,
              COALESCE(d.departments, '[]'::json) AS departments
       FROM users u
       LEFT JOIN LATERAL (
         SELECT json_agg(json_build_object('id', x.id, 'name', x.name, 'position', x.position)
                         ORDER BY x.name) AS departments
         FROM (SELECT dep.id, dep.name, ud.position
               FROM department_members ud JOIN departments dep ON dep.id = ud.department_id
               WHERE ud.user_id = u.id) x
       ) d ON TRUE
       ${clause}
       ORDER BY u.full_name ASC, u.id ASC
       LIMIT ${limitParam} OFFSET ${offsetParam}`,
      dataValues
    );
    res.json({
      data: result.rows,
      pagination: { page, limit, total, total_pages: Math.ceil(total / limit) }
    });
  }));

  router.get('/:id', auth, admin, asyncRoute(async (req, res) => {
    const id = parsePositiveInt(req.params.id, null);
    if (!id) return badRequest(res, 'id không hợp lệ');
    const result = await pool.query(
      `SELECT u.id, u.full_name, u.mssv AS student_id, u.email, u.phone, u.avatar_url,
              CASE u.role WHEN 'CHU_NHIEM' THEN 'owner' WHEN 'BDH' THEN 'exec' ELSE 'member' END AS role,
              u.status, u.created_at,
              COALESCE(d.departments, '[]'::json) AS departments,
              COALESCE(a.registered, 0)::int AS registered,
              COALESCE(a.attended, 0)::int AS attended
       FROM users u
       LEFT JOIN LATERAL (
         SELECT json_agg(json_build_object('id', x.id, 'name', x.name, 'position', x.position)
                         ORDER BY x.name) AS departments
         FROM (SELECT dep.id, dep.name, ud.position
               FROM department_members ud JOIN departments dep ON dep.id = ud.department_id
               WHERE ud.user_id = u.id) x
       ) d ON TRUE
       LEFT JOIN LATERAL (
         SELECT (SELECT COUNT(DISTINCT r.event_id) FROM event_registrations r WHERE r.user_id = u.id AND r.status = 'registered') AS registered,
                (SELECT COUNT(DISTINCT at.event_id) FROM event_registrations at WHERE at.user_id = u.id AND at.checked_in_at IS NOT NULL) AS attended
       ) a ON TRUE
       WHERE u.id = $1`, [id]
    );
    if (!result.rowCount) return res.status(404).json({ error: { code: 'NOT_FOUND', message: 'Không tìm thấy thành viên' } });
    const { registered, attended, ...member } = result.rows[0];
    res.json({ data: { ...member, attendance_summary: { registered, attended } } });
  }));

  router.use((error, req, res, next) => {
    next(error);
  });
  return router;
}
