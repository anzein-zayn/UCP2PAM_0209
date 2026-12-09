# TernakKU — REST API (branch `backend`)

Backend RESTful untuk aplikasi **TernakKU** (UCP 2 PAM 2026).
Dibangun dengan **Node.js + Express + MySQL (Sequelize) + JWT**.

## Menjalankan
```bash
npm install
cp .env.example .env    # sesuaikan kredensial MySQL
npm run seed            # opsional: data contoh + akun demo
npm start               # server di http://localhost:3000
```
Pastikan MySQL (XAMPP) menyala dan database `ternak` sudah dibuat:
```sql
CREATE DATABASE IF NOT EXISTS ternak;
```

## Struktur Database
| Model (Sequelize) | Nama tabel | Keterangan |
|---|---|---|
| `Account` | `User` | Kredensial pengguna + `role` (`admin` / `user`) |
| `Hewan` | `Katalog` | Data katalog hewan (nama, jenis, tanggal_lahir, harga, status) |

## Akun Demo (`npm run seed`)
| Role | Email | Password | Hak akses |
|---|---|---|---|
| `admin` | `demo@ternakku.com` | `demo123` | CRUD penuh |
| `user` | `peternak@ternakku.com` | `peternak123` | Read-only |

Akun hasil `POST /auth/register` otomatis berrole `user`.

## Endpoint

### Auth (tanpa token)
| Method | Endpoint | Keterangan |
|---|---|---|
| POST | `/api/v1/auth/register` | Daftar akun (`username`, `email`, `password`) |
| POST | `/api/v1/auth/login` | Login, mengembalikan JWT + data user |

### Katalog (wajib header `Authorization: Bearer <token>`)
| Method | Endpoint | Akses | Keterangan |
|---|---|---|---|
| GET | `/api/v1/hewan` | admin & user | Daftar hewan |
| GET | `/api/v1/hewan/:id` | admin & user | Detail hewan |
| POST | `/api/v1/hewan` | **admin** | Tambah hewan |
| PUT | `/api/v1/hewan/:id` | **admin** | Ubah hewan |
| DELETE | `/api/v1/hewan/:id` | **admin** | Hapus hewan |

Body create/update:
```json
{
  "nama": "Sapi Limosin",
  "jenis": "Sapi",
  "tanggal_lahir": "2024-03-15",
  "harga": 25000000,
  "status": "tersedia"
}
```

## Dua Lapis Keamanan
1. **Authentication** — `auth.middleware.js` memverifikasi JWT pada semua endpoint katalog.
   Tidak ada token → `401`; token tidak valid/kadaluarsa → `403`.
2. **Authorization** — `authorize('admin')` pada route POST/PUT/DELETE.
   Role `user` yang mencoba menulis data → `403`.
   Role disimpan di tabel `User` dan ikut ditanam di dalam payload JWT.

## Penanganan Error
- `express-validator` untuk register, login, dan create/update hewan → `400` beserta detail error.
- `notFound` middleware → `404` JSON untuk endpoint yang tidak dikenal.
- `errorHandler` terpusat → `500` JSON (`success: false`, `message`).
- Transaksi Sequelize pada operasi create/update/delete agar data tetap konsisten.

## Kode Status yang Dipakai
`200` sukses · `201` data dibuat · `400` validasi gagal · `401` belum login · `403` token invalid / role tidak berhak · `404` data/endpoint tidak ada · `500` error server

## Dokumentasi API

Dokumentasi lengkap (endpoint, contoh request/response, cURL, skenario uji keamanan):
[`docs/API.md`](docs/API.md)

Koleksi Postman siap pakai ada di folder `postman/`:
```
postman/TernakKU_UCP2PAM_0209.postman_collection.json
```
Import ke Postman, jalankan **01 - Auth → Login (admin)** terlebih dahulu (token otomatis
tersimpan ke variable `{{token}}`), lalu jalankan request katalog.
Koleksi ini juga memuat skenario pengujian keamanan:
- *Get All tanpa token (harus 401)*
- *Get All token invalid (harus 403)*
- *Login salah (harus 401)*
- Login sebagai `peternak` lalu Create/Delete → harus **403** (authorization role).
