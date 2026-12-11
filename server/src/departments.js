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

/**
 * Departments CRUD router (T6 / UC14-16).
 * - GET    /             : TV (active member)
 * - POST   /             : CN (owner)
 * - PUT    /:id          : CN (owner)
 * - DELETE /:id          : CN (owner)
 */
export function createDepartmentsRouter({ pool, authenticate, requireActive, requireOwner }) {
  if (!pool) throw new Error('createDepartmentsRouter requires a PostgreSQL pool');
  const router = Router();

  const auth = authenticate;
  const active = requireActive;
  const owner = requireOwner;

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

  return router;
}

