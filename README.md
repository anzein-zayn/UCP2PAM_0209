# TernakKU (UCP2PAM_0209)

Aplikasi mobile **TernakKU** untuk manajemen katalog ternak. Project ini mengintegrasikan:
- **Backend**: RESTful API Node.js/Express + MySQL (Sequelize) + JWT
- **Mobile**: Kotlin (Jetpack Compose) dengan arsitektur **MVVM** dan **Navigation Compose**

> Repo ini mengikuti ketentuan UCP 2 PAM 2026 (Kelas C).

## Struktur Branch
- `main` : source code Kotlin Mobile App (branch ini)
- `backend` : source code RESTful backend

## Fitur
- Login (authentication) dengan JWT dan halaman **Daftar Akun**
- CRUDS Katalog Hewan (Create, Read, Update, Delete, Search)
- **Dua lapis keamanan**: *authentication* (token JWT wajib di semua endpoint katalog) dan *authorization* berbasis role (hanya `admin` yang boleh tambah/ubah/hapus; `user` hanya membaca)
- Form katalog: **jenis hewan memakai dropdown** (Sapi, Kambing, Domba, Ayam, Bebek, Kerbau, Kelinci, atau "Lainnya" untuk isian manual) dan **tanggal lahir memakai date picker** dengan batas maksimal hari ini
- Penanganan state UI (loading/empty/error) dan sinkronisasi data setelah mutasi
- Auto-logout bila token invalid/expired

## Kepatuhan Ketentuan UCP 2 (Android)
| Ketentuan | Penerapan |
|---|---|
| Semua teks masuk **Resources** | Seluruh teks UI ada di `app/src/main/res/values/strings.xml`; Composable memakai `stringResource(...)`. Tidak ada teks hardcode di layout/Composable. |
| Semua warna masuk **Resources** | Warna didefinisikan di `app/src/main/res/values/colors.xml` dan dipakai lewat `colorResource(...)` pada `Theme.kt` serta `MaterialTheme.colorScheme`. |
| Semua gambar/ikon masuk **Resources** | Ikon launcher ada di `res/drawable/ic_launcher_foreground.xml` (warna memakai `@color/...`); ikon UI memakai `Icons` bawaan Material. |
| **Card** harus satu fungsi terpisah | Hanya ada satu komponen Card: `ui/components/TernakCard.kt`. Semua kartu (mis. `ui/components/HewanCard.kt`) memakai `TernakCard`. |
| Tidak ada **HARDCODE** | Pesan error/sukses di ViewModel dibungkus `UiText` (`ui/common/UiText.kt`) berisi `@StringRes`, bukan literal. |
| Layout **Jetpack Compose** | Seluruh layar memakai Compose + `Navigation Compose` + MVVM. |

## Cara Menjalankan

### 1) Backend (branch `backend`)
1. Pindah ke branch backend: `git checkout backend`
2. Install dependency: `npm install`
3. Nyalakan **MySQL** dari XAMPP, lalu buat database: `ternak`
   ```sql
   CREATE DATABASE IF NOT EXISTS ternak;
   ```
4. Salin `.env.example` menjadi `.env` (default sudah cocok untuk XAMPP: user `root`, password kosong)
5. (Opsional) Isi data contoh + akun demo:
   ```
   npm run seed
   ```
6. Jalankan server: `npm run dev` (atau `npm start`)
7. Cek: `http://localhost:3000/health`

### 2) Mobile App (branch `main`)
1. Buka project ini di **Android Studio** (butuh JDK 17+; project ini sudah dikonfigurasi untuk AGP 9.4.1 / Gradle 9.9.2).
2. Base URL diatur lewat `gradle.properties`:
   ```properties
   # HP fisik (satu Wi-Fi dengan laptop):
   apiBaseUrl=http://10.104.181.207:3000/api/v1/
   ```
   Ganti IP tersebut dengan IP LAN laptop kamu (cek dengan `ipconfig`).
   Untuk emulator gunakan `http://10.0.2.2:3000/api/v1/`.
3. Sync Gradle lalu Run ke HP fisik (aktifkan USB debugging / wireless debugging).

### 3) Akun Demo (hasil `npm run seed`)

| Role | Email | Password | Hak akses |
|---|---|---|---|
| `admin` | `demo@ternakku.com` | `demo123` | Lihat + tambah + ubah + hapus katalog |
| `user` | `peternak@ternakku.com` | `peternak123` | Hanya melihat katalog (read-only) |

Akun yang didaftarkan sendiri lewat halaman **Daftar Akun** otomatis mendapat role `user`.
Gunakan akun `peternak` untuk mendemokan authorization: tombol tambah/ubah/hapus akan hilang
dan backend menolak aksi tersebut dengan **HTTP 403**.

## Catatan Penting Saat Demo (HP Fisik)
- HP dan laptop **harus terhubung ke Wi-Fi yang sama**.
- Backend harus berjalan di laptop (`npm start`) dan Windows Firewall tidak memblokir port `3000`.
- Pastikan IP laptop tidak berubah; kalau berubah, update `apiBaseUrl` di `gradle.properties` lalu rebuild.
- APK debug: `app/build/outputs/apk/debug/app-debug.apk`

## Catatan Keamanan
- Token JWT disimpan lokal (DataStore) dan dikirim sebagai `Authorization: Bearer <token>`.
- **Layer 1 – Authentication**: seluruh endpoint CRUDS hewan dilindungi middleware JWT
  (`401` bila token tidak ada, `403` bila token tidak valid/kadaluarsa).
- **Layer 2 – Authorization**: middleware `authorize('admin')` membatasi aksi tulis
  (POST/PUT/DELETE) hanya untuk role `admin`; role `user` mendapat `403`.
- Token JWT memuat `id`, `username`, dan `role` sehingga hak akses tidak bisa ditentukan dari sisi aplikasi saja.
- `.env` tidak di-commit (lihat `.gitignore`), gunakan `.env.example` sebagai template.

## Struktur Database
| Model (Sequelize) | Nama tabel | Keterangan |
|---|---|---|
| `Account` | `User` | Data kredensial pengguna + `role` (`admin`/`user`) |
| `Hewan` | `Katalog` | Data katalog hewan (nama, jenis, tanggal_lahir, harga, status) |

## Dokumentasi API
Dokumentasi lengkap ada di branch `backend`:
- `docs/API.md` — penjelasan endpoint, contoh request/response, cURL, dan skenario uji 401/403.
- `postman/TernakKU_UCP2PAM_0209.postman_collection.json` — koleksi Postman siap import
  (request CRUD, login admin/user, dan skenario keamanan).

## Penanganan Error Backend
- Validasi input dengan `express-validator` (register, login, create/update hewan) → `400`.
- Error terpusat: middleware `notFound` (`404`) dan `errorHandler` (`500`) mengembalikan JSON.
- Operasi create/update/delete memakai transaksi Sequelize.
- Aplikasi menampilkan pesan error dari backend melalui snackbar dan melakukan auto-logout saat sesi berakhir.
