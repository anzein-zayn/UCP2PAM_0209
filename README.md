# TernakKU (UCP2PAM_0209)

Aplikasi mobile **TernakKU** untuk manajemen katalog ternak. Project ini mengintegrasikan:
- **Backend**: RESTful API Node.js/Express + MySQL (Sequelize) + JWT
- **Mobile**: Kotlin (Jetpack Compose) dengan arsitektur **MVVM** dan **Navigation Compose**

> Repo ini mengikuti ketentuan UCP 2 PAM 2026 (Kelas C).

## Struktur Branch
- `main` : source code Kotlin Mobile App (branch ini)
- `backend` : source code RESTful backend

## Fitur
- Login (authentication) dengan JWT
- CRUDS Katalog Hewan (Create, Read, Update, Delete, Search) — hanya bisa diakses setelah login (token JWT via middleware)
- Penanganan state UI (loading/empty/error) dan sinkronisasi data setelah mutasi
- Auto-logout bila token invalid/expired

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
   apiBaseUrl=http://10.95.105.207:3000/api/v1/
   ```
   Ganti IP tersebut dengan IP LAN laptop kamu (cek dengan `ipconfig`).
   Untuk emulator gunakan `http://10.0.2.2:3000/api/v1/`.
3. Sync Gradle lalu Run ke HP fisik (aktifkan USB debugging / wireless debugging).

### 3) Akun Demo (hasil `npm run seed`)
- Email: `demo@ternakku.com`
- Password: `demo123`

Atau daftar akun baru lewat Postman: `POST /api/v1/auth/register`
(body: `username`, `email`, `password`), lalu login dari aplikasi.

## Catatan Penting Saat Demo (HP Fisik)
- HP dan laptop **harus terhubung ke Wi-Fi yang sama**.
- Backend harus berjalan di laptop (`npm start`) dan Windows Firewall tidak memblokir port `3000`.
- Pastikan IP laptop tidak berubah; kalau berubah, update `apiBaseUrl` di `gradle.properties` lalu rebuild.
- APK debug: `app/build/outputs/apk/debug/app-debug.apk`

## Catatan Keamanan
- Token JWT disimpan lokal (DataStore) dan dikirim sebagai `Authorization: Bearer <token>`.
- Semua endpoint CRUDS hewan di backend dilindungi middleware autentikasi JWT.
- `.env` tidak di-commit (lihat `.gitignore`), gunakan `.env.example` sebagai template.
