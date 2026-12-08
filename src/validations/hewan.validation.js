const { body } = require('express-validator');

exports.createHewan = [
  body('nama').trim().notEmpty().withMessage('Nama hewan wajib diisi'),
  body('jenis').trim().notEmpty().withMessage('Jenis hewan wajib diisi'),
  body('harga')
    .isInt({ min: 1 })
    .withMessage('Harga harus berupa angka lebih dari 0'),
  body('tanggal_lahir')
    .isISO8601()
    .withMessage('Format tanggal salah (YYYY-MM-DD)'),
  body('status')
    .optional()
    .isIn(['tersedia', 'terjual'])
    .withMessage('Status harus tersedia atau terjual'),
];
