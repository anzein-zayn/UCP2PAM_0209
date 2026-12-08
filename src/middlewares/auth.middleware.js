const jwt = require('jsonwebtoken');

/**
 * Layer 1 - Authentication:
 * Memastikan request membawa token JWT yang valid.
 */
const authMiddleware = (req, res, next) => {
  const authHeader = req.headers.authorization;

  if (!authHeader || !authHeader.startsWith('Bearer ')) {
    return res.status(401).json({
      success: false,
      message: 'Akses ditolak, token tidak ada'
    });
  }

  const token = authHeader.split(' ')[1];

  try {
    const decoded = jwt.verify(token, process.env.JWT_SECRET);
    req.user = decoded;
    next();
  } catch (error) {
    res.status(403).json({
      success: false,
      message: 'Token tidak valid atau kadaluarsa'
    });
  }
};

/**
 * Layer 2 - Authorization:
 * Membatasi aksi berdasarkan role yang tersimpan di token.
 * Contoh: hanya admin yang boleh menambah/mengubah/menghapus katalog.
 */
const authorize = (...allowedRoles) => {
  return (req, res, next) => {
    if (!req.user) {
      return res.status(401).json({
        success: false,
        message: 'Belum terautentikasi'
      });
    }

    if (!allowedRoles.includes(req.user.role)) {
      return res.status(403).json({
        success: false,
        message: 'Akses ditolak, role Anda tidak memiliki izin untuk aksi ini'
      });
    }

    next();
  };
};

module.exports = authMiddleware;
module.exports.authorize = authorize;
