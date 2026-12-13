import { Router } from 'express';

function badRequest(res, message, details = {}) {
  return res.status(400).json({ error: { code: 'VALIDATION_ERROR', message, details } });
}

function parsePositiveInt(value) {
  if (!/^\d+$/.test(String(value))) return null;
  const parsed = Number(value);
  return parsed > 0 && parsed <= Number.MAX_SAFE_INTEGER ? parsed : null;
}

const asyncRoute = (handler) => (req, res, next) => Promise.resolve(handler(req, res, next)).catch(next);

const POSITIONS = new Set(['head', 'deputy', 'member']);
const LEGACY_DB_POSITIONS = { head: 'TRUONG_BAN', deputy: 'PHO_BAN', member: 'THANH_VIEN' };
const MODERN_DB_POSITIONS = { head: 'head', deputy: 'deputy', member: 'member' };

const POSITION_SQL_CASE = `CASE dm.position
  WHEN 'TRUONG_BAN' THEN 'head'
  WHEN 'head' THEN 'head'
  WHEN 'PHO_BAN' THEN 'deputy'
  WHEN 'deputy' THEN 'deputy'
  ELSE 'member'
END`;

const POSITION_SORT_SQL = `CASE dm.position
  WHEN 'TRUONG_BAN' THEN 1
  WHEN 'head' THEN 1
  WHEN 'PHO_BAN' THEN 2
  WHEN 'deputy' THEN 2
  ELSE 3
END`;

async function detectDepartmentMembersSchema(pool) {
  const [colsRes, conRes] = await Promise.all([
    pool.query(
      `SELECT column_name
       FROM information_schema.columns
       WHERE table_schema = 'public' AND table_name = 'department_members'`
    ),
    pool.query(
      `SELECT pg_get_constraintdef(oid) AS def
       FROM pg_constraint
       WHERE conrelid = 'public.department_members'::regclass AND contype = 'c'`
    )
  ]);
  const cols = new Set(colsRes.rows.map((r) => r.column_name));
  const joinedAtExpr = cols.has('joined_at')
    ? 'dm.joined_at'
    : cols.has('created_at')
      ? 'dm.created_at AS joined_at'
      : 'NULL::timestamptz AS joined_at';
  const checkDefs = conRes.rows.map((r) => String(r.def ?? '')).join(' ');
  const dbPositions = checkDefs.includes('TRUONG_BAN') && !checkDefs.includes("'head'")
    ? LEGACY_DB_POSITIONS
    : MODERN_DB_POSITIONS;
  return { joinedAtExpr, dbPositions };
}

async function fetchDepartmentSummary(client, id) {
  const result = await client.query(
    `SELECT d.id, d.name, d.description,
            COUNT(dm.user_id)::int AS member_count
     FROM departments d
     LEFT JOIN department_members dm ON dm.department_id = d.id
     WHERE d.id = $1
     GROUP BY d.id`,
    [id]
  );
  return result.rows[0] ?? null;
}

async function fetchDepartmentMember(client, departmentId, userId, joinedAtExpr = 'dm.joined_at') {
  const result = await client.query(
    `SELECT u.id::int AS user_id, u.full_name, u.mssv AS student_id, u.email, u.avatar_url,
            CASE u.role WHEN 'CHU_NHIEM' THEN 'owner' WHEN 'BDH' THEN 'exec' ELSE 'member' END AS role,
            u.status, ${POSITION_SQL_CASE} AS position, ${joinedAtExpr}
     FROM department_members dm
     JOIN users u ON u.id = dm.user_id
     WHERE dm.department_id = $1 AND dm.user_id = $2`,
    [departmentId, userId]
  );
  return result.rows[0] ?? null;
}

/**
 * Departments CRUD & member coordination router (T6 / UC14-16, T7 / UC17-18).
 * - GET    /                        : TV (active member)
 * - POST   /                        : CN (owner)
 * - PUT    /:id                     : CN (owner)
 * - DELETE /:id                     : CN (owner)
 * - GET    /:id/members             : BĐH (owner, exec)
 * - POST   /:id/members             : BĐH (owner, exec)
 * - PATCH  /:id/members/:user_id    : CN (owner)
 * - DELETE /:id/members/:user_id    : BĐH (owner, exec)
 */
export function createDepartmentsRouter({ pool, authenticate, requireActive, requireAdmin, requireOwner }) {
  if (!pool) throw new Error('createDepartmentsRouter requires a PostgreSQL pool');
  const router = Router();

  const auth = authenticate;
  const active = requireActive;
  const admin = requireAdmin ?? ((req, res, next) => {
    if (!['owner', 'exec'].includes(req.user?.role)) {
      return res.status(403).json({ error: { code: 'FORBIDDEN', message: 'Bạn không có quyền thực hiện thao tác này' } });
    }
    next();
  });
  const owner = requireOwner;
  let schemaPromise = null;
  const getSchema = () => {
    if (!schemaPromise) {
      schemaPromise = detectDepartmentMembersSchema(pool).catch((err) => {
        schemaPromise = null;
        throw err;
      });
    }
    return schemaPromise;
  };

  // GET /api/v1/departments
  router.get('/', auth, active, asyncRoute(async (req, res) => {
    const result = await pool.query(
      `SELECT d.id, d.name, d.description,
              COUNT(dm.user_id)::int AS member_count
       FROM departments d
       LEFT JOIN department_members dm ON dm.department_id = d.id
       GROUP BY d.id
       ORDER BY d.name ASC, d.id ASC`
    );
    res.json({ data: result.rows });
  }));

  // POST /api/v1/departments (UC14)
  router.post('/', auth, owner, asyncRoute(async (req, res) => {
    const body = req.body ?? {};
    const name = String(body.name ?? '').trim();
    const descRaw = body.description === undefined || body.description === null ? '' : String(body.description).trim();
    const description = descRaw.length > 0 ? descRaw : null;

    if (!name || name.length > 120) {
      return badRequest(res, 'Tên ban không hợp lệ', { name: 'Bắt buộc (tối đa 120 ký tự)' });
    }
    if (description && description.length > 500) {
      return badRequest(res, 'Mô tả ban không được dài quá 500 ký tự', { description: 'Tối đa 500 ký tự' });
    }

    const client = await pool.connect();
    try {
      await client.query('BEGIN');
      const dup = await client.query('SELECT 1 FROM departments WHERE lower(name) = lower($1) LIMIT 1', [name]);
      if (dup.rowCount) {
        await client.query('ROLLBACK');
        return res.status(409).json({
          error: { code: 'DEPARTMENT_EXISTS', message: 'Tên ban này đã tồn tại' }
        });
      }

      const inserted = await client.query(
        `INSERT INTO departments (name, description)
         VALUES ($1, $2)
         RETURNING id, name, description`,
        [name, description]
      );
      await client.query('COMMIT');
      return res.status(201).json({
        data: { ...inserted.rows[0], member_count: 0 }
      });
    } catch (err) {
      await client.query('ROLLBACK').catch(() => {});
      if (err?.code === '23505') {
        return res.status(409).json({
          error: { code: 'DEPARTMENT_EXISTS', message: 'Tên ban này đã tồn tại' }
        });
      }
      throw err;
    } finally {
      client.release();
    }
  }));

  // PUT /api/v1/departments/:id (UC15)
  router.put('/:id', auth, owner, asyncRoute(async (req, res) => {
    const id = parsePositiveInt(req.params.id);
    if (!id) return badRequest(res, 'id không hợp lệ');

    const body = req.body ?? {};
    const updates = [];
    const values = [];
    const add = (value) => { values.push(value); return `$${values.length}`; };

    let nameCheck = null;
    if (body.name !== undefined) {
      const name = String(body.name ?? '').trim();
      if (!name || name.length > 120) {
        return badRequest(res, 'Tên ban không hợp lệ', { name: 'Bắt buộc (tối đa 120 ký tự)' });
      }
      nameCheck = name;
      updates.push(`name = ${add(name)}`);
    }

    if (body.description !== undefined) {
      const descRaw = body.description === null ? '' : String(body.description).trim();
      const description = descRaw.length > 0 ? descRaw : null;
      if (description && description.length > 500) {
        return badRequest(res, 'Mô tả ban không được dài quá 500 ký tự', { description: 'Tối đa 500 ký tự' });
      }
      updates.push(`description = ${add(description)}`);
    }

    if (updates.length === 0) {
      return badRequest(res, 'Không có trường nào để cập nhật');
    }

    const client = await pool.connect();
    try {
      await client.query('BEGIN');
      const existing = await client.query('SELECT id FROM departments WHERE id = $1', [id]);
      if (!existing.rowCount) {
        await client.query('ROLLBACK');
        return res.status(404).json({ error: { code: 'NOT_FOUND', message: 'Không tìm thấy ban' } });
      }

      if (nameCheck) {
        const dup = await client.query(
          'SELECT 1 FROM departments WHERE lower(name) = lower($1) AND id <> $2 LIMIT 1',
          [nameCheck, id]
        );
        if (dup.rowCount) {
          await client.query('ROLLBACK');
          return res.status(409).json({
            error: { code: 'DEPARTMENT_EXISTS', message: 'Tên ban này đã tồn tại' }
          });
        }
      }

      const idParam = add(id);
      await client.query(`UPDATE departments SET ${updates.join(', ')} WHERE id = ${idParam}`, values);
      const summary = await fetchDepartmentSummary(client, id);
      await client.query('COMMIT');
      return res.json({ data: summary });
    } catch (err) {
      await client.query('ROLLBACK').catch(() => {});
      if (err?.code === '23505') {
        return res.status(409).json({
          error: { code: 'DEPARTMENT_EXISTS', message: 'Tên ban này đã tồn tại' }
        });
      }
      throw err;
    } finally {
      client.release();
    }
  }));

  // DELETE /api/v1/departments/:id (UC16)
  router.delete('/:id', auth, owner, asyncRoute(async (req, res) => {
    const id = parsePositiveInt(req.params.id);
    if (!id) return badRequest(res, 'id không hợp lệ');

    const client = await pool.connect();
    try {
      await client.query('BEGIN');
      const existing = await client.query('SELECT id FROM departments WHERE id = $1 FOR UPDATE', [id]);
      if (!existing.rowCount) {
        await client.query('ROLLBACK');
        return res.status(404).json({ error: { code: 'NOT_FOUND', message: 'Không tìm thấy ban' } });
      }

      const memberCountRes = await client.query(
        'SELECT COUNT(*)::int AS count FROM department_members WHERE department_id = $1',
        [id]
      );
      if (memberCountRes.rows[0].count > 0) {
        await client.query('ROLLBACK');
        return res.status(409).json({
          error: {
            code: 'DEPARTMENT_NOT_EMPTY',
            message: 'Không thể xóa ban đang còn thành viên. Hãy gỡ hết thành viên trước.'
          }
        });
      }

      await client.query('DELETE FROM departments WHERE id = $1', [id]);
      await client.query('COMMIT');
      return res.json({ data: { id, message: 'Đã xóa ban' } });
    } catch (err) {
      await client.query('ROLLBACK').catch(() => {});
      throw err;
    } finally {
      client.release();
    }
  }));

  // GET /api/v1/departments/:id/members (UC17)
  router.get('/:id/members', auth, admin, asyncRoute(async (req, res) => {
    const id = parsePositiveInt(req.params.id);
    if (!id) return badRequest(res, 'id không hợp lệ');

    const dept = await pool.query('SELECT id FROM departments WHERE id = $1', [id]);
    if (!dept.rowCount) {
      return res.status(404).json({ error: { code: 'NOT_FOUND', message: 'Không tìm thấy ban' } });
    }

    const { joinedAtExpr } = await getSchema();
    const result = await pool.query(
      `SELECT u.id::int AS user_id, u.full_name, u.mssv AS student_id, u.email, u.avatar_url,
              CASE u.role WHEN 'CHU_NHIEM' THEN 'owner' WHEN 'BDH' THEN 'exec' ELSE 'member' END AS role,
              u.status, ${POSITION_SQL_CASE} AS position, ${joinedAtExpr}
       FROM department_members dm
       JOIN users u ON u.id = dm.user_id
       WHERE dm.department_id = $1
       ORDER BY ${POSITION_SORT_SQL} ASC,
                u.full_name ASC, u.id ASC`,
      [id]
    );
    return res.json({ data: result.rows });
  }));

  // POST /api/v1/departments/:id/members (UC17)
  router.post('/:id/members', auth, admin, asyncRoute(async (req, res) => {
    const id = parsePositiveInt(req.params.id);
    if (!id) return badRequest(res, 'id không hợp lệ');

    const body = req.body ?? {};
    const userId = parsePositiveInt(body.user_id);
    if (!userId) {
      return badRequest(res, 'user_id không hợp lệ', { user_id: 'Phải là số nguyên dương' });
    }

    const position = body.position === undefined || body.position === null
      ? 'member'
      : String(body.position).trim().toLowerCase();
    if (!POSITIONS.has(position)) {
      return badRequest(res, 'Chức vụ không hợp lệ', { position: 'Chỉ chấp nhận head, deputy hoặc member' });
    }

    if (position === 'head' && req.user?.role !== 'owner') {
      return res.status(403).json({
        error: { code: 'FORBIDDEN', message: 'Chỉ Chủ nhiệm mới có quyền gán chức vụ Trưởng ban' }
      });
    }

    const client = await pool.connect();
    try {
      await client.query('BEGIN');
      const dept = await client.query('SELECT id FROM departments WHERE id = $1 FOR UPDATE', [id]);
      if (!dept.rowCount) {
        await client.query('ROLLBACK');
        return res.status(404).json({ error: { code: 'NOT_FOUND', message: 'Không tìm thấy ban' } });
      }

      const user = await client.query('SELECT id FROM users WHERE id = $1', [userId]);
      if (!user.rowCount) {
        await client.query('ROLLBACK');
        return res.status(404).json({ error: { code: 'NOT_FOUND', message: 'Không tìm thấy thành viên' } });
      }

      const existing = await client.query(
        'SELECT 1 FROM department_members WHERE department_id = $1 AND user_id = $2',
        [id, userId]
      );
      if (existing.rowCount) {
        await client.query('ROLLBACK');
        return res.status(409).json({
          error: { code: 'ALREADY_IN_DEPARTMENT', message: 'Thành viên đã thuộc ban này' }
        });
      }

      const { joinedAtExpr, dbPositions } = await getSchema();
      if (position === 'head') {
        await client.query(
          `UPDATE department_members
           SET position = $2
           WHERE department_id = $1 AND position IN ('TRUONG_BAN', 'head')`,
          [id, dbPositions.member]
        );
      }

      await client.query(
        `INSERT INTO department_members (department_id, user_id, position)
         VALUES ($1, $2, $3)`,
        [id, userId, dbPositions[position]]
      );

      const member = await fetchDepartmentMember(client, id, userId, joinedAtExpr);
      await client.query('COMMIT');
      return res.status(201).json({ data: member });
    } catch (err) {
      await client.query('ROLLBACK').catch(() => {});
      if (err?.code === '23505') {
        return res.status(409).json({
          error: { code: 'ALREADY_IN_DEPARTMENT', message: 'Thành viên đã thuộc ban này' }
        });
      }
      throw err;
    } finally {
      client.release();
    }
  }));

  // PATCH /api/v1/departments/:id/members/:user_id (UC18)
  router.patch('/:id/members/:user_id', auth, owner, asyncRoute(async (req, res) => {
    const id = parsePositiveInt(req.params.id);
    const userId = parsePositiveInt(req.params.user_id);
    if (!id) return badRequest(res, 'id không hợp lệ');
    if (!userId) return badRequest(res, 'user_id không hợp lệ');

    const body = req.body ?? {};
    const position = String(body.position ?? '').trim().toLowerCase();
    if (!POSITIONS.has(position)) {
      return badRequest(res, 'Chức vụ không hợp lệ', { position: 'Chỉ chấp nhận head, deputy hoặc member' });
    }

    const client = await pool.connect();
    try {
      await client.query('BEGIN');
      const dept = await client.query('SELECT id FROM departments WHERE id = $1 FOR UPDATE', [id]);
      if (!dept.rowCount) {
        await client.query('ROLLBACK');
        return res.status(404).json({ error: { code: 'NOT_FOUND', message: 'Không tìm thấy ban' } });
      }

      const existing = await client.query(
        'SELECT position FROM department_members WHERE department_id = $1 AND user_id = $2',
        [id, userId]
      );
      if (!existing.rowCount) {
        await client.query('ROLLBACK');
        return res.status(404).json({ error: { code: 'NOT_FOUND', message: 'Thành viên không thuộc ban này' } });
      }

      const { joinedAtExpr, dbPositions } = await getSchema();
      if (position === 'head') {
        await client.query(
          `UPDATE department_members
           SET position = $3
           WHERE department_id = $1 AND position IN ('TRUONG_BAN', 'head') AND user_id <> $2`,
          [id, userId, dbPositions.member]
        );
      }

      await client.query(
        `UPDATE department_members
         SET position = $3
         WHERE department_id = $1 AND user_id = $2`,
        [id, userId, dbPositions[position]]
      );

      const member = await fetchDepartmentMember(client, id, userId, joinedAtExpr);
      await client.query('COMMIT');
      return res.json({ data: member });
    } catch (err) {
      await client.query('ROLLBACK').catch(() => {});
      throw err;
    } finally {
      client.release();
    }
  }));

  // DELETE /api/v1/departments/:id/members/:user_id (UC17)
  router.delete('/:id/members/:user_id', auth, admin, asyncRoute(async (req, res) => {
    const id = parsePositiveInt(req.params.id);
    const userId = parsePositiveInt(req.params.user_id);
    if (!id) return badRequest(res, 'id không hợp lệ');
    if (!userId) return badRequest(res, 'user_id không hợp lệ');

    const client = await pool.connect();
    try {
      await client.query('BEGIN');
      const dept = await client.query('SELECT id FROM departments WHERE id = $1', [id]);
      if (!dept.rowCount) {
        await client.query('ROLLBACK');
        return res.status(404).json({ error: { code: 'NOT_FOUND', message: 'Không tìm thấy ban' } });
      }

      const target = await client.query(
        `SELECT u.role, dm.position
         FROM department_members dm
         JOIN users u ON u.id = dm.user_id
         WHERE dm.department_id = $1 AND dm.user_id = $2`,
        [id, userId]
      );
      if (!target.rowCount) {
        await client.query('ROLLBACK');
        return res.status(404).json({ error: { code: 'NOT_FOUND', message: 'Thành viên không thuộc ban này' } });
      }

      if (req.user?.role !== 'owner' && target.rows[0].role === 'CHU_NHIEM') {
        await client.query('ROLLBACK');
        return res.status(403).json({
          error: { code: 'FORBIDDEN', message: 'Ban điều hành không có quyền gỡ Chủ nhiệm khỏi ban' }
        });
      }

      if (req.user?.role !== 'owner' && Number(req.user?.id) === userId) {
        await client.query('ROLLBACK');
        return res.status(403).json({
          error: { code: 'FORBIDDEN', message: 'Ban điều hành không thể tự gỡ mình khỏi ban' }
        });
      }

      await client.query(
        'DELETE FROM department_members WHERE department_id = $1 AND user_id = $2',
        [id, userId]
      );

      await client.query('COMMIT');
      return res.json({
        data: { department_id: id, user_id: userId, message: 'Đã gỡ thành viên khỏi ban' }
      });
    } catch (err) {
      await client.query('ROLLBACK').catch(() => {});
      throw err;
    } finally {
      client.release();
    }
  }));

  return router;
}

