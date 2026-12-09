# Dokumentasi API — TernakKU (UCP2PAM_0209)

RESTful API untuk aplikasi **TernakKU**. Dibangun dengan **Node.js + Express + MySQL (Sequelize) + JWT**.

- **Base URL (lokal)** : `http://localhost:3000/api/v1`
- **Base URL (HP fisik / LAN)** : `http://<IP-LAN-LAPTOP>:3000/api/v1`
- **Content-Type** : `application/json`
- **Autentikasi** : header `Authorization: Bearer <token>` (token dari endpoint login)

> Dokumen ini melengkapi koleksi Postman di
> [`postman/TernakKU_UCP2PAM_0209.postman_collection.json`](../postman/TernakKU_UCP2PAM_0209.postman_collection.json).

---

## 1. Ringkasan Endpoint

| No | Method | Endpoint | Autentikasi | Role | Keterangan |
|---|---|---|---|---|---|
| 1 | GET | `/health` | Tidak | - | Cek status server + database |
| 2 | POST | `/auth/register` | Tidak | - | Daftar akun baru (role otomatis `user`) |
| 3 | POST | `/auth/login` | Tidak | - | Login, mengembalikan JWT |
| 4 | GET | `/hewan` | Ya | `admin`, `user` | Ambil semua katalog hewan |
| 5 | GET | `/hewan/:id` | Ya | `admin`, `user` | Ambil detail satu hewan |
| 6 | POST | `/hewan` | Ya | **`admin`** | Tambah hewan |
| 7 | PUT | `/hewan/:id` | Ya | **`admin`** | Ubah data hewan |
| 8 | DELETE | `/hewan/:id` | Ya | **`admin`** | Hapus hewan |

Catatan: `/health` berada di luar prefix `/api/v1`, sehingga URL lengkapnya
`http://localhost:3000/health`.

---

## 2. Autentikasi & Otorisasi (Dua Lapis Keamanan)

1. **Authentication** — semua endpoint `/hewan` memakai middleware JWT.
   - Token tidak dikirim → **401**
   - Token tidak valid / kedaluwarsa → **403**
2. **Authorization** — endpoint tulis (`POST`, `PUT`, `DELETE`) memakai
   `authorize('admin')`.
   - Role `user` mencoba menulis → **403**

Token JWT memuat `id`, `username`, dan `role`, dengan masa berlaku **1 hari**.

### Akun demo (hasil `npm run seed`)

| Role | Email | Password | Hak akses |
|---|---|---|---|
| `admin` | `demo@ternakku.com` | `demo123` | Lihat + tambah + ubah + hapus |
| `user` | `peternak@ternakku.com` | `peternak123` | Hanya melihat |

Akun yang didaftarkan lewat `/auth/register` otomatis berrole `user`.

---

## 3. Format Respons Umum

### Sukses (data)
```json
{
  "success": true,
  "message": "Data berhasil diambil!",
  "data": {}
}
```

### Gagal validasi (`400`)
```json
{
  "success": false,
  "errors": [
    {
      "type": "field",
      "value": "123",
      "msg": "Password minimal 8 karakter",
      "path": "password",
      "location": "body"
    }
  ]
}
```

### Gagal autentikasi / otorisasi (`401` / `403`)
```json
{ "success": false, "message": "Akses ditolak, token tidak ada" }
```

### Endpoint tidak ditemukan (`404`)
```json
{ "success": false, "message": "Endpoint GET /api/v1/tidakada tidak ditemukan" }
```

### Error server (`500`)
```json
{ "success": false, "message": "Terjadi kesalahan pada server" }
```

### Kode status yang dipakai
| Kode | Arti |
|---|---|
| `200` | Sukses |
| `201` | Data berhasil dibuat |
| `400` | Validasi gagal / data tidak valid |
| `401` | Belum terautentikasi (token tidak ada) |
| `403` | Token tidak valid / role tidak berhak |
| `404` | Data atau endpoint tidak ditemukan |
| `500` | Kesalahan server |

---

## 4. Detail Endpoint

### 4.1 `GET /health`

Cek server dan koneksi database. Tidak perlu token.

**Respons `200`:**
```json
{
  "status": "UP",
  "message": "Server and Database are running smoothly",
  "timestamp": "2026-12-10T12:00:00.000Z",
  "database": "Connected"
}
```

**Respons `503`** (database mati):
```json
{
  "status": "DOWN",
  "message": "Database connection failed",
  "timestamp": "2026-12-10T12:00:00.000Z",
  "error": "connect ECONNREFUSED 127.0.0.1:3306"
}
```

---

### 4.2 `POST /auth/register`

Mendaftarkan akun baru. Role otomatis `user`.

**Body:**
```json
{
  "username": "peternakbaru",
  "email": "peternakbaru@mail.com",
  "password": "rahasia123"
}
```

**Aturan validasi:**
| Field | Aturan |
|---|---|
| `username` | wajib, minimal 3 karakter, tanpa spasi, unik |
| `email` | wajib, format email valid, unik |
| `password` | wajib, minimal 8 karakter |

**Respons `201`:**
```json
{
  "message": "Registrasi Berhasil",
  "data": {
    "id": "0f3d1c2a-9b7e-4f5a-8c1d-2e3f4a5b6c7d",
    "username": "peternakbaru",
    "email": "peternakbaru@mail.com",
    "role": "user",
    "updatedAt": "2026-12-10T12:00:00.000Z",
    "createdAt": "2026-12-10T12:00:00.000Z"
  }
}
```

**Respons `400`** (email/username sudah dipakai):
```json
{ "message": "Email sudah digunakan" }
```

---

### 4.3 `POST /auth/login`

**Body:**
```json
{
  "email": "demo@ternakku.com",
  "password": "demo123"
}
```

**Respons `200`:**
```json
{
  "message": "Login Berhasil",
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9....",
  "user": {
    "id": "0f3d1c2a-9b7e-4f5a-8c1d-2e3f4a5b6c7d",
    "username": "demo",
    "email": "demo@ternakku.com",
    "role": "admin"
  }
}
```

**Respons `401`:**
```json
{ "message": "Password salah" }
```

---

### 4.4 `GET /hewan`

Ambil seluruh katalog hewan (urut `createdAt` terbaru).

**Header:**
```
Authorization: Bearer <token>
```

**Respons `200`:**
```json
{
  "success": true,
  "message": "Data berhasil diambil!",
  "data": [
    {
      "id": 1,
      "nama": "Sapi Limosin",
      "jenis": "Sapi",
      "tanggal_lahir": "2022-03-15",
      "harga": 21500000,
      "status": "tersedia",
      "createdAt": "2026-12-10T12:00:00.000Z",
      "updatedAt": "2026-12-10T12:00:00.000Z"
    }
  ]
}
```

**Respons `401`:**
```json
{ "success": false, "message": "Akses ditolak, token tidak ada" }
```

**Respons `403`** (token invalid/kedaluwarsa):
```json
{ "success": false, "message": "Token tidak valid atau kadaluarsa" }
```

---

### 4.5 `GET /hewan/:id`

**Header:** `Authorization: Bearer <token>`

**Respons `200`:**
```json
{
  "success": true,
  "message": "Data berhasil diambil!",
  "data": {
    "id": 1,
    "nama": "Sapi Limosin",
    "jenis": "Sapi",
    "tanggal_lahir": "2022-03-15",
    "harga": 21500000,
    "status": "tersedia",
    "createdAt": "2026-12-10T12:00:00.000Z",
    "updatedAt": "2026-12-10T12:00:00.000Z"
  }
}
```

**Respons `404`:**
```json
{ "success": false, "message": "Hewan tidak ditemukan" }
```

---

### 4.6 `POST /hewan` — khusus `admin`

**Header:**
```
Authorization: Bearer <token-admin>
Content-Type: application/json
```

**Body:**
```json
{
  "nama": "Sapi Limosin",
  "jenis": "Sapi",
  "tanggal_lahir": "2024-03-15",
  "harga": 25000000,
  "status": "tersedia"
}
```

**Aturan validasi:**
| Field | Aturan |
|---|---|
| `nama` | wajib, tidak kosong |
| `jenis` | wajib, tidak kosong |
| `tanggal_lahir` | wajib, format ISO 8601 `YYYY-MM-DD` |
| `harga` | wajib, bilangan bulat > 0 |
| `status` | opsional, `tersedia` atau `terjual` (default `tersedia`) |

**Respons `201`:**
```json
{
  "success": true,
  "message": "Data berhasil ditambahkan!",
  "data": {
    "id": 11,
    "nama": "Sapi Limosin",
    "jenis": "Sapi",
    "tanggal_lahir": "2024-03-15",
    "harga": 25000000,
    "status": "tersedia",
    "updatedAt": "2026-12-10T12:00:00.000Z",
    "createdAt": "2026-12-10T12:00:00.000Z"
  }
}
```

**Respons `403`** (login sebagai `user`):
```json
{ "success": false, "message": "Akses ditolak, role Anda tidak memiliki izin untuk aksi ini" }
```

---

### 4.7 `PUT /hewan/:id` — khusus `admin`

Body sama seperti create (semua field divalidasi ulang).

**Respons `200`:**
```json
{
  "success": true,
  "message": "Update berhasil",
  "data": {
    "id": 11,
    "nama": "Sapi Limosin Super",
    "jenis": "Sapi",
    "tanggal_lahir": "2024-03-15",
    "harga": 27500000,
    "status": "terjual",
    "createdAt": "2026-12-10T12:00:00.000Z",
    "updatedAt": "2026-12-10T12:10:00.000Z"
  }
}
```

**Respons `400`** (id tidak ada / validasi gagal):
```json
{ "success": false, "message": "Hewan tidak ditemukan" }
```

---

### 4.8 `DELETE /hewan/:id` — khusus `admin`

**Respons `200`:**
```json
{
  "success": true,
  "message": "Data hewan berhasil dihapus"
}
```

**Respons `400`** (id tidak ada):
```json
{ "success": false, "message": "Hewan tidak ditemukan" }
```

---

## 5. Contoh cURL

> Di **PowerShell**, gunakan `curl.exe` agar tidak bentrok dengan alias `curl`.

### Login admin
```bash
curl -X POST http://localhost:3000/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"demo@ternakku.com","password":"demo123"}'
```

### Ambil katalog (dengan token)
```bash
curl http://localhost:3000/api/v1/hewan \
  -H "Authorization: Bearer <TOKEN>"
```

### Tambah hewan (admin)
```bash
curl -X POST http://localhost:3000/api/v1/hewan \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer <TOKEN_ADMIN>" \
  -d '{"nama":"Sapi Limosin","jenis":"Sapi","tanggal_lahir":"2024-03-15","harga":25000000,"status":"tersedia"}'
```

### Coba tambah dengan token user (harus 403)
```bash
curl -X POST http://localhost:3000/api/v1/hewan \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer <TOKEN_USER>" \
  -d '{"nama":"Tanpa Izin","jenis":"Sapi","tanggal_lahir":"2024-01-01","harga":1000}'
```

---

## 6. Skenario Pengujian Keamanan

| Skenario | Request | Hasil yang diharapkan |
|---|---|---|
| Tanpa token | `GET /hewan` | `401` |
| Token ngawur | `GET /hewan` + `Bearer invalid` | `403` |
| Login password salah | `POST /auth/login` | `401` |
| Role user membaca | `GET /hewan` + token user | `200` |
| Role user menambah | `POST /hewan` + token user | `403` |
| Role user mengubah | `PUT /hewan/:id` + token user | `403` |
| Role user menghapus | `DELETE /hewan/:id` + token user | `403` |
| Admin menambah | `POST /hewan` + token admin | `201` |
| Admin mengubah | `PUT /hewan/:id` + token admin | `200` |
| Admin menghapus | `DELETE /hewan/:id` + token admin | `200` |

---

## 7. Cara Menggunakan Koleksi Postman

1. Jalankan backend: `npm start` (pastikan MySQL XAMPP menyala).
2. Buka Postman → **Import** →
   `postman/TernakKU_UCP2PAM_0209.postman_collection.json`.
3. Pastikan variable koleksi:
   - `baseUrl` = `http://localhost:3000/api/v1`
   - `rootUrl` = `http://localhost:3000`
4. Jalankan request berurutan:
   1. `Health Check`
   2. `Auth → Login (admin)` → token admin otomatis masuk `{{token}}`
   3. `Auth → Login (user)` → token user otomatis masuk `{{userToken}}`
   4. `Katalog Hewan → Get All` (id pertama otomatis masuk `{{hewanId}}`)
   5. `Create / Update / Delete`
   6. Folder `Skenario Keamanan` untuk membuktikan `401` dan `403`
5. Bisa juga klik **Run Collection** untuk menjalankan semua request + test otomatis.

---

## 8. Struktur Database

| Model (Sequelize) | Nama tabel | Field penting |
|---|---|---|
| `Account` | `User` | `id` (UUID), `username`, `password` (hash bcrypt), `email`, `role` (`admin`/`user`) |
| `Hewan` | `Katalog` | `id` (int), `nama`, `jenis`, `tanggal_lahir`, `harga`, `status` (`tersedia`/`terjual`) |

Struktur tabel mengikuti model Sequelize di folder `src/models/`.
