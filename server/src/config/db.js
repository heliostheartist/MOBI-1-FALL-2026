require('dotenv').config();
const mysql = require('mysql2/promise');

// timezone 'Z': Date <-> DATETIME đều theo UTC, khớp với UTC_TIMESTAMP() trong SQL.
module.exports = mysql.createPool({
  host: process.env.DB_HOST || '127.0.0.1',
  port: Number(process.env.DB_PORT || 3306),
  user: process.env.DB_USER || 'root',
  password: process.env.DB_PASSWORD || '',
  database: process.env.DB_NAME || 'clb',
  waitForConnections: true,
  connectionLimit: 10,
  timezone: 'Z',
  charset: 'utf8mb4',
});
