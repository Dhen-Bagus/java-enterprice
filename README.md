# PUSTAKA KAMPUS

**Sistem Informasi Perpustakaan Kampus — Universitas Budi Luhur**

Aplikasi web perpustakaan berbasis **Java Enterprise (Jakarta EE 10)**, JSP, JDBC, dan **MySQL 8.0**, dijalankan di **Apache Tomcat 10.1**. Mencakup katalog, peminjaman berjenjang, pengembalian sebagian, manajemen anggota/petugas, laporan, dan ekspor PDF/Excel.

---

## Fitur

### Administrator / Petugas
- Dashboard ringkas dengan pencarian, akses cepat, dan aktivitas terbaru.
- Manajemen buku: tambah, edit, hapus (dengan proteksi relasi), stok otomatis.
- Kategori: CRUD dengan proteksi bila masih memiliki buku.
- Anggota: pencarian NIM, edit data, universitas, status akun, riwayat peminjaman.
- Petugas & administrator: pembuatan akun, edit, reset password, pembatasan role.
- Peminjaman: setujui, tolak, serahkan buku (stok berkurang di sini).
- Pengembalian: periksa jumlah per buku, konfirmasi sebagian/seluruh, tolak tanpa mengubah stok.
- Laporan: statistik lengkap, grafik tren 6 bulan, kategori, buku populer, riwayat transaksi.
- Ekspor laporan **PDF** dan **Excel (.xlsx)**.
- Pengaturan perpustakaan: identitas, jam layanan, lama pinjam, batas buku, denda.

### Mahasiswa Universitas Budi Luhur (internal)
- Dashboard, katalog, detail buku, pencarian & filter kategori.
- Ajukan peminjaman (maks. 3 buku, 7 hari — dapat diubah di Pengaturan).
- Pantau status, jatuh tempo, keterlambatan.
- Ajukan pengembalian sebagian atau seluruh buku.
- Riwayat peminjaman dan status pengembalian.
- Kelola profil dan password.

### Mahasiswa Universitas Lain (eksternal)
- Dashboard pengunjung, katalog, detail buku, informasi kunjungan.
- **Tidak berhak meminjam** — divalidasi di backend, bukan sekadar menyembunyikan tombol.
- Profil akun.

---

## Teknologi

| Lapisan | Teknologi |
|---|---|
| Bahasa | Java 17 (dikompilasi dengan JDK 24, `--release 17`) |
| Web | Jakarta Servlet 6.0, JSP 3.1, JSTL 3.0 |
| Container | Apache Tomcat **10.1.62** |
| Database | MySQL **8.0.43** (port 3307) |
| Build | Maven 3.9 |
| Pool | HikariCP 5.1 |
| Keamanan | BCrypt (jBCrypt), PreparedStatement, CSRF token, session fixation protection |
| Ekspor | OpenPDF, Apache POI |
| UI | HTML5, CSS custom (tanpa framework), Chart.js lokal |

---

## Struktur Project

```
JAVA ENTERPRICE/
├── pom.xml
├── build.bat / deploy.bat
├── database/
│   ├── perpustakaan_kampus.sql          # instalasi bersih
│   ├── migration/V2__revisi_database.sql
│   └── backup/                          # backup sebelum revisi
├── docs/
│   ├── TAHAP1_ANALISIS.md
│   ├── DATABASE.md
│   ├── PANDUAN_MENJALANKAN.md
│   ├── HASIL_PENGUJIAN.md
│   └── screenshots/
├── src/main/java/id/ac/budiluhur/pustaka/
│   ├── config/       Database, AppContextListener, AdminBootstrap
│   ├── model/        Anggota, Petugas, Buku, Kategori, Peminjaman,
│   │                 DetailPeminjaman, Pengembalian, DetailPengembalian,
│   │                 Pengaturan, LogAktivitas, SessionUser
│   ├── dao/          Akses data PreparedStatement
│   ├── service/      Logika bisnis + transaksi
│   ├── controller/   Servlet admin, mahasiswa, publik
│   ├── filter/       Encoding, SecurityHeaders, Csrf, Auth
│   └── util/         Db, PasswordUtil, ValidationUtil, WebUtil, dll.
├── src/main/resources/db.properties
└── src/main/webapp/
    ├── WEB-INF/views/{landing,auth,admin,mahasiswa,laporan,layout,components,error}
    ├── WEB-INF/web.xml
    ├── WEB-INF/tld/functions.tld
    └── assets/{css,js,img}
```

---

## Menjalankan Cepat

### Clone dari GitHub

```bat
git clone https://github.com/Dhen-Bagus/java-enterprice.git
cd java-enterprice
```

1. Pastikan **MySQL 8.0** berjalan di `127.0.0.1:3307` dengan user `root` / `142323` dan database `perpustakaan_kampus` (sudah tersedia).
2. Build:
   ```bat
   build.bat
   ```
3. Deploy ke Tomcat:
   ```bat
   deploy.bat
   ```
4. Buka **http://localhost:8080/pustaka-kampus/**

Panduan lengkap: [PANDUAN_MENJALANKAN.md](docs/PANDUAN_MENJALANKAN.md)

### Akun Administrator

Saat aplikasi pertama kali dijalankan dan belum ada administrator, sistem membuat akun:

- **ID Petugas:** `1`
- **Password:** dibuat acak dan ditulis ke
  `C:\tools\apache-tomcat-10.1.62\logs\ADMIN_INITIAL_PASSWORD.txt`

Password **tidak pernah** ditulis di source code. Saat login pertama, sistem mewajibkan penggantian password.

---

## Alur Peminjaman & Stok

```
Mahasiswa ajukan  →  MENUNGGU_PERSETUJUAN   (stok tetap)
Admin setujui     →  DISETUJUI              (stok tetap, stok divalidasi)
Admin serahkan    →  DIPINJAM               (stok berkurang)
Mahasiswa ajukan kembali → MENUNGGU_KONFIRMASI (stok tetap)
Admin konfirmasi  →  SEBAGIAN_DIKEMBALIKAN / SELESAI (stok bertambah)
Admin tolak       →  DITOLAK                (stok tidak berubah)
Lewat jatuh tempo →  TERLAMBAT              (otomatis)
```

Invarian yang dijaga:
- `0 ≤ stok_tersedia ≤ stok_total`
- Stok bertambah **hanya sekali**, setelah admin mengonfirmasi.
- Jumlah kembali tidak dapat melebihi sisa pinjaman.
- Semua operasi memakai transaksi database dan `SELECT ... FOR UPDATE`.

---

## Keamanan

- Password BCrypt (`$2a$10$…`), validasi kekuatan password.
- Seluruh query memakai `PreparedStatement`.
- CSRF token pada semua form POST; request tanpa token → 403.
- Session fixation dicegah (session diganti setelah login).
- RBAC: mahasiswa tidak dapat membuka `/admin/*`, petugas tidak dapat membuka menu administrator.
- Identitas dan role **selalu** diambil dari session, bukan parameter browser.
- Aksi administrator dibatasi hanya untuk `role_petugas = 'ADMIN'`.
- Security headers: `X-Frame-Options`, `X-Content-Type-Options`, `Referrer-Policy`.
- Pembatasan percobaan login (5 kali / 10 menit per IP+identitas).

---

## Konfigurasi

Database terpusat di `src/main/resources/db.properties`:

```properties
db.url=jdbc:mysql://127.0.0.1:3307/perpustakaan_kampus?...
db.user=root
db.password=142323
```

Dapat ditimpa environment variable: `PUSTAKA_DB_URL`, `PUSTAKA_DB_USER`, `PUSTAKA_DB_PASSWORD`.

> Kredensial di `db.properties` adalah konfigurasi **lingkungan lokal** untuk
> tugas ini. Untuk penggunaan publik, kosongkan password di file tersebut dan
> gunakan environment variable agar tidak tersimpan di repository.

Password admin awal dapat ditentukan lewat `PUSTAKA_ADMIN_PASSWORD` (opsional).

---

## Dokumentasi

- [Panduan menjalankan](docs/PANDUAN_MENJALANKAN.md)
- [Struktur database](docs/DATABASE.md)
- [Hasil pengujian](docs/HASIL_PENGUJIAN.md)
- [Analisis Tahap 1](docs/TAHAP1_ANALISIS.md)
- [Screenshot UI](docs/screenshots/)

---

© 2026 Pustaka Kampus · Universitas Budi Luhur
