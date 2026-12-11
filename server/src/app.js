require('dotenv').config();
const express = require('express');
const cors = require('cors');
const { HttpError } = require('./errors');

const app = express();
app.use(cors());
app.use(express.json({ limit: '100kb' }));

app.get('/health', (_req, res) => res.json({ ok: true }));
app.use('/api/events', require('./routes/events'));
app.use('/api/notifications', require('./routes/notifications'));
if (process.env.DEV_LOGIN === 'true') app.use('/api/dev', require('./routes/dev'));

app.use((_req, _res, next) => next(new HttpError(404, 'NOT_FOUND', 'Không tìm thấy đường dẫn')));

// Mọi lỗi trả về cùng một dạng: { error: { code, message, fields? } }
app.use((err, _req, res, _next) => {
  if (err.type === 'entity.parse.failed') {
    err = new HttpError(400, 'INVALID_JSON', 'Body không phải JSON hợp lệ');
  }
  if (!(err instanceof HttpError)) {
    console.error(err);
    err = new HttpError(500, 'INTERNAL_ERROR', 'Lỗi máy chủ');
  }
  const body = { code: err.code, message: err.message };
  if (err.fields) body.fields = err.fields;
  res.status(err.status).json({ error: body });
});

module.exports = app;
