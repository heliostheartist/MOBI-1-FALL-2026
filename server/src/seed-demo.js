import 'dotenv/config';
import bcrypt from 'bcryptjs';
import pg from 'pg';

if (process.env.NODE_ENV === 'production' && process.env.DEMO_SEED_ALLOW_PRODUCTION !== 'true') {
  throw new Error('Refusing to seed demo accounts in production');
}
if (!process.env.DATABASE_URL) throw new Error('DATABASE_URL must be configured');

const { Pool } = pg;
const pool = new Pool({ connectionString: process.env.DATABASE_URL });

const demoUsers = [
  {
    name: 'Demo Thành viên', email: 'member@blownexus.test', studentId: 'DEMO-MEMBER-001',
    password: process.env.DEMO_MEMBER_PASSWORD || 'MemberDemo123!', role: 'THANH_VIEN', position: 'THANH_VIEN'
  },
  {
    name: 'Demo Ban chủ nhiệm', email: 'bcn@blownexus.test', studentId: 'DEMO-BCN-001',
    password: process.env.DEMO_BCN_PASSWORD || 'BcnDemo123!', role: 'BDH', position: 'TRUONG_BAN'
  },
  {
    name: 'Demo Chủ nhiệm', email: 'owner@blownexus.test', studentId: 'DEMO-OWNER-001',
    password: process.env.DEMO_OWNER_PASSWORD || 'OwnerDemo123!', role: 'CHU_NHIEM', position: 'THANH_VIEN'
  }
];

async function upsertDemoUser(client, user) {
  const passwordHash = await bcrypt.hash(user.password, 12);
  const result = await client.query(
    `INSERT INTO public.users (full_name, email, mssv, password_hash, role, status)
     VALUES ($1, $2, $3, $4, $5, 'active')
     ON CONFLICT (lower(email)) DO UPDATE SET
       full_name = EXCLUDED.full_name,
       mssv = EXCLUDED.mssv,
       password_hash = EXCLUDED.password_hash,
       role = EXCLUDED.role,
       status = 'active',
       token_version = public.users.token_version + 1
     RETURNING id`,
    [user.name, user.email, user.studentId, passwordHash, user.role]
  );
  return result.rows[0].id;
}

async function main() {
  const client = await pool.connect();
  try {
    await client.query('BEGIN');
    const department = await client.query(
      `INSERT INTO public.departments (name, description)
       VALUES ('Ban Demo', 'Ban mẫu để thử nghiệm Blow Nexus')
       ON CONFLICT (name) DO UPDATE SET description = EXCLUDED.description
       RETURNING id`
    );
    const departmentId = department.rows[0].id;
    for (const user of demoUsers) {
      const userId = await upsertDemoUser(client, user);
      await client.query(
        `INSERT INTO public.department_members (user_id, department_id, position)
         VALUES ($1, $2, $3)
         ON CONFLICT (user_id, department_id) DO UPDATE SET position = EXCLUDED.position`,
        [userId, departmentId, user.position]
      );
    }
    await client.query('COMMIT');
    console.log('Demo accounts are ready: member@blownexus.test, bcn@blownexus.test, and owner@blownexus.test');
    console.log('Passwords use DEMO_MEMBER_PASSWORD / DEMO_BCN_PASSWORD / DEMO_OWNER_PASSWORD or the local defaults in README.md.');
  } catch (err) {
    await client.query('ROLLBACK');
    throw err;
  } finally {
    client.release();
    await pool.end();
  }
}

main().catch((err) => {
  console.error('Unable to seed demo accounts:', err.message);
  process.exitCode = 1;
});
