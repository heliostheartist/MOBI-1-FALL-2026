import 'dotenv/config';
import pg from 'pg';
import { readFile } from 'node:fs/promises';

if (!process.env.DATABASE_URL) throw new Error('DATABASE_URL must be configured. Configure server/.env first.');
const { Pool } = pg;
const pool = new Pool({ connectionString: process.env.DATABASE_URL });
try {
  const sql = await readFile(new URL('../sql/uc20_transfer_ownership.sql', import.meta.url), 'utf8');
  await pool.query(sql);
  console.log('UC20 ownership-transfer migration applied.');
} finally {
  await pool.end();
}
