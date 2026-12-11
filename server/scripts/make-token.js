// node scripts/make-token.js <userId> <BDH|MEMBER>   -> in ra JWT để thử API
require('dotenv').config();
const jwt = require('jsonwebtoken');
const [id = '1', role = 'BDH'] = process.argv.slice(2);
console.log(jwt.sign({ sub: Number(id), role }, process.env.JWT_SECRET, { expiresIn: '7d' }));
