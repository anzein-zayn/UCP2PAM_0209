const { DataTypes } = require('sequelize');
const sequelize = require('../config/database');

// Model Account = tabel "User" pada ketentuan (menyimpan credentials pengguna)
const Account = sequelize.define('Account', {
  id: {
    type: DataTypes.UUID,
    defaultValue: DataTypes.UUIDV4,
    primaryKey: true
  },
  username: {
    type: DataTypes.STRING,
    allowNull: false,
    unique: true
  },
  password: {
    type: DataTypes.STRING,
    allowNull: false
  },
  email: {
    type: DataTypes.STRING,
    allowNull: false,
    unique: true
  },
  // Lapisan authorization: membedakan hak akses admin dan peternak (user)
  role: {
    type: DataTypes.ENUM('admin', 'user'),
    allowNull: false,
    defaultValue: 'user'
  }
}, {
  tableName: 'User'
});

module.exports = Account;
