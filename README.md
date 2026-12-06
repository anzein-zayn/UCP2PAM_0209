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

## Cara Menjalankan

### 1) Backend (branch `backend`)
1. Pindah ke branch backend: `git checkout backend`
2. Install dependency: `npm install`
3. Siapkan database MySQL (XAMPP) dan buat database sesuai `.env` (default: `ternak`)
4. Salin `.env.example` menjadi `.env` lalu sesuaikan `DB_*` dan `JWT_SECRET`
5. Jalankan server: `npm run dev` (atau `npm start`)
6. API base: `http://localhost:3000/api/v1`

### 2) Mobile App (branch `main`)
1. Buka project ini di **Android Studio**
2. Pastikan `BASE_URL` di `app/build.gradle.kts` sesuai:
   - Emulator Android: `http://10.0.2.2:3000/api/v1/`
   - Device fisik (1 jaringan): `http://<IP-LAPTOP>:3000/api/v1/`
3. Sync Gradle lalu Run

## Akun Uji
- Daftar akun lewat endpoint `POST /api/v1/auth/register` (Postman), lalu login dari aplikasi.

## Catatan Keamanan
- Token JWT disimpan lokal (DataStore) dan dikirim sebagai `Authorization: Bearer <token>`.
- Semua endpoint CRUDS hewan di backend dilindungi middleware autentikasi JWT.
