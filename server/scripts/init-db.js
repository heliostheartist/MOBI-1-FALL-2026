// node scripts/init-db.js [--reset] [--seed]
require('dotenv').config();
const fs = require('fs');
const path = require('path');
const mysql = require('mysql2/promise');

(async () => {
  const args = process.argv.slice(2);
  const base = {
    host: process.env.DB_HOST || '127.0.0.1',
    port: Number(process.env.DB_PORT || 3306),
    user: process.env.DB_USER || 'root',
    password: process.env.DB_PASSWORD || '',
    multipleStatements: true,
    charset: 'utf8mb4',
  };
  const db = process.env.DB_NAME || 'clb';
  const root = await mysql.createConnection(base);
  await root.query(`CREATE DATABASE IF NOT EXISTS \`${db}\` CHARACTER SET utf8mb4`);
  await root.end();

  const conn = await mysql.createConnection({ ...base, database: db });
  await conn.query("SET time_zone = '+00:00'");
  if (args.includes('--reset')) {
    await conn.query('SET FOREIGN_KEY_CHECKS=0; DROP TABLE IF EXISTS notifications, registrations, events, users; SET FOREIGN_KEY_CHECKS=1;');
  }
  await conn.query(fs.readFileSync(path.join(__dirname, '../sql/schema.sql'), 'utf8'));
  if (args.includes('--seed')) {
    await conn.query(fs.readFileSync(path.join(__dirname, '../sql/seed.sql'), 'utf8'));
  }
  await conn.end();
  console.log(`OK: database "${db}" đã sẵn sàng${args.includes('--seed') ? ' (có dữ liệu mẫu)' : ''}.`);
})().catch((e) => { console.error(e.message); process.exit(1); });
