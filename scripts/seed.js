require('dotenv').config();
const bcrypt = require('bcrypt');
const { db } = require('../src/models');

/**
 * Seed data contoh untuk demo UCP 2 PAM.
 * Jalankan: npm run seed
 * Aman dijalankan berulang (tidak menduplikasi data).
 */
const dataHewan = [
  { nama: 'Sapi Limosin', jenis: 'Sapi', tanggal_lahir: '2022-03-15', harga: 21500000, status: 'tersedia' },
  { nama: 'Sapi Brahman', jenis: 'Sapi', tanggal_lahir: '2021-11-02', harga: 19800000, status: 'tersedia' },
  { nama: 'Kambing Etawa', jenis: 'Kambing', tanggal_lahir: '2023-01-20', harga: 3200000, status: 'tersedia' },
  { nama: 'Kambing Boer', jenis: 'Kambing', tanggal_lahir: '2023-05-11', harga: 4500000, status: 'tersedia' },
  { nama: 'Domba Garut', jenis: 'Domba', tanggal_lahir: '2022-08-09', harga: 3800000, status: 'terjual' },
  { nama: 'Ayam Kampung', jenis: 'Ayam', tanggal_lahir: '2024-02-01', harga: 65000, status: 'tersedia' },
  { nama: 'Ayam Broiler', jenis: 'Ayam', tanggal_lahir: '2024-04-18', harga: 45000, status: 'tersedia' },
  { nama: 'Bebek Mojosari', jenis: 'Bebek', tanggal_lahir: '2023-12-05', harga: 85000, status: 'tersedia' },
  { nama: 'Kerbau Murrah', jenis: 'Kerbau', tanggal_lahir: '2020-07-22', harga: 27500000, status: 'terjual' },
  { nama: 'Kelinci Rex', jenis: 'Kelinci', tanggal_lahir: '2024-03-30', harga: 250000, status: 'tersedia' }
];

const akunDemo = {
  username: 'demo',
  email: 'demo@ternakku.com',
  password: 'demo123',
  role: 'admin'
};

const akunPeternak = {
  username: 'peternak',
  email: 'peternak@ternakku.com',
  password: 'peternak123',
  role: 'user'
};

async function pastikanAkun(akun) {
  const existing = await db.Account.findOne({ where: { email: akun.email } });
  const hash = await bcrypt.hash(akun.password, 10);

  if (!existing) {
    await db.Account.create({
      username: akun.username,
      email: akun.email,
      password: hash,
      role: akun.role
    });
    console.log(`Akun dibuat -> ${akun.email} | role: ${akun.role} | password: ${akun.password}`);
    return;
  }

  existing.role = akun.role;
  existing.password = hash;
  await existing.save();
  console.log(`Akun diperbarui -> ${akun.email} | role: ${akun.role} | password: ${akun.password}`);
}

(async () => {
  try {
    await db.sequelize.authenticate();
    await db.sequelize.sync();
    console.log('Database terhubung.');

    // Seed katalog hewan
    const jumlahHewan = await db.Hewan.count();
    if (jumlahHewan === 0) {
      await db.Hewan.bulkCreate(dataHewan);
      console.log(`Seed berhasil: ${dataHewan.length} data hewan ditambahkan.`);
    } else {
      console.log(`Katalog sudah berisi ${jumlahHewan} data, seed hewan dilewati.`);
    }

    // Seed akun demo (admin untuk CRUD penuh, user untuk uji authorization)
    await pastikanAkun(akunDemo);
    await pastikanAkun(akunPeternak);

    console.log('Selesai.');
    process.exit(0);
  } catch (error) {
    console.error('Seed gagal:', error.message);
    process.exit(1);
  }
})();
