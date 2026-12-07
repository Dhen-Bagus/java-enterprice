# Hasil Pengujian PUSTAKA KAMPUS

Pengujian dilakukan langsung terhadap aplikasi yang berjalan di
`http://127.0.0.1:8080/pustaka-kampus` dengan MySQL 8.0.43.
Metode: HTTP end-to-end (curl + sesi nyata) dan verifikasi query database.

---

## 1. Matriks Pengujian

| # | Skenario | Hasil | Bukti |
|---|---|---|---|
| 1 | Landing page tampil (HTTP 200) | ✅ | screenshot 01 |
| 2 | Login admin ID `1` + password awal | ✅ | redirect `/akun/password?wajib=1` |
| 3 | Admin wajib ganti password | ✅ | redirect paksa |
| 4 | Ganti password admin | ✅ | redirect dashboard |
| 5 | Dashboard admin tampil | ✅ | screenshot 03 |
| 6 | Registrasi mahasiswa internal | ✅ | baris `anggota` dibuat |
| 7 | Registrasi mahasiswa eksternal + nama universitas | ✅ | universitas tersimpan |
| 8 | NIM duplikat ditolak | ✅ | validasi backend |
| 9 | Login mahasiswa internal (NIM 10 digit) | ✅ | bug overflow diperbaiki |
| 10 | Login mahasiswa eksternal | ✅ | dashboard pengunjung |
| 11 | Mahasiswa mengajukan peminjaman | ✅ | status `MENUNGGU_PERSETUJUAN` |
| 12 | Stok tidak berubah saat pengajuan | ✅ | stok tetap 5 |
| 13 | Admin menyetujui peminjaman | ✅ | status `DISETUJUI` |
| 14 | Admin menyerahkan buku | ✅ | status `DIPINJAM`, stok 5 → 3 |
| 15 | Mahasiswa mengajukan pengembalian sebagian | ✅ | status `MENUNGGU_KONFIRMASI`, stok tetap 3 |
| 16 | Admin konfirmasi 1 dari 2 buku | ✅ | stok 3 → 4, pinjaman `SEBAGIAN_DIKEMBALIKAN` |
| 17 | Konfirmasi sisa buku | ✅ | stok 4 → 5, pinjaman `SELESAI` |
| 18 | Konfirmasi ganda ditolak | ✅ | status tetap, stok 5 |
| 19 | Pengajuan pengembalian ganda ditolak | ✅ | hanya 1 pengajuan aktif |
| 20 | Jumlah diterima > diajukan ditolak | ✅ | stok & jumlah kembali tidak berubah |
| 21 | Pengembalian ditolak | ✅ | status `DITOLAK`, stok tidak berubah |
| 22 | Pengajuan ulang setelah ditolak | ✅ | pengajuan baru dibuat |
| 23 | Mahasiswa eksternal tidak melihat form pinjam | ✅ | UI menyembunyikan |
| 24 | Mahasiswa eksternal memaksa POST pinjam | ✅ | ditolak backend, tidak ada baris baru |
| 25 | Mahasiswa membuka `/admin/*` | ✅ | dialihkan ke dashboard mahasiswa |
| 26 | Petugas membuka menu administrator | ✅ | HTTP 403 |
| 27 | POST tanpa token CSRF | ✅ | HTTP 403 |
| 28 | CRUD buku (tambah + hapus) | ✅ | jumlah buku kembali 10 |
| 29 | CRUD kategori (tambah + hapus) | ✅ | jumlah kategori kembali 5 |
| 30 | Laporan tampil + grafik | ✅ | screenshot 05 |
| 31 | Ekspor PDF | ✅ | `%PDF-`, 2.392 byte |
| 32 | Ekspor Excel | ✅ | `PK` (xlsx), 6.420 byte |
| 33 | Responsif mobile | ✅ | screenshot 08–09 |
| 34 | Sinkronisasi status terlambat | ✅ | `refreshTerlambat` terjadwal + saat akses |
| 35 | Proteksi halaman tanpa login | ✅ | redirect `/login?next=…` |

---

## 2. Bug yang Ditemukan dan Diperbaiki

| # | Bug | Dampak | Perbaikan |
|---|---|---|---|
| 1 | `BukuDao.popular` tidak mengirim parameter `LIMIT` | Landing page gagal (500/redirect) | Tambah parameter `limit` |
| 2 | `Integer.parseInt` pada NIM 10 digit | Login mahasiswa gagal (overflow) | Konversi aman dengan `try/catch`, fallback ke NIM |
| 3 | `addReturned` menghitung status ganda | Detail berstatus `DIKEMBALIKAN` padahal baru sebagian | Evaluasi `CASE` memakai nilai lama sebelum `jumlah_kembali` di-update |
| 4 | Mapping root/welcome file | Potensi redirect loop | `welcome-file` diarahkan ke servlet `/beranda` |
| 5 | Pesan error bisnis tidak tercatat | Sulit didiagnosis | `BaseServlet` mencatat `AppException` ke log |

---

## 3. Verifikasi Database

Setelah seluruh pengujian, data uji dibersihkan dan database dikembalikan ke
kondisi siap pakai:

| Tabel | Jumlah baris |
|---|---:|
| `buku` | 10 |
| `kategori` | 5 |
| `pengaturan` | 12 |
| `anggota` | 0 |
| `petugas` | 1 (administrator) |
| `peminjaman` | 0 |
| `detail_peminjaman` | 0 |
| `pengembalian` | 0 |
| `detail_pengembalian` | 0 |
| `log_aktivitas` | 0 |

Stok seluruh buku kembali sesuai `stok_total` (tidak ada stok minus).

---

## 4. Bukti Visual

| Halaman | File |
|---|---|
| Landing page | [01-landing.png](screenshots/01-landing.png) |
| Login | [02-login.png](screenshots/02-login.png) |
| Dashboard admin | [03-admin-dashboard.png](screenshots/03-admin-dashboard.png) |
| Manajemen buku | [04-admin-buku.png](screenshots/04-admin-buku.png) |
| Laporan + grafik | [05-admin-laporan.png](screenshots/05-admin-laporan.png) |
| Dashboard mahasiswa | [06-mahasiswa-dashboard.png](screenshots/06-mahasiswa-dashboard.png) |
| Katalog mahasiswa | [07-mahasiswa-katalog.png](screenshots/07-mahasiswa-katalog.png) |
| Landing mobile | [08-mobile-landing.png](screenshots/08-mobile-landing.png) |
| Login mobile | [09-mobile-login.png](screenshots/09-mobile-login.png) |

> Screenshot diambil saat data uji masih ada, sebagai bukti alur berjalan.
> Database final sudah dibersihkan.

---

## 5. Kesimpulan

Seluruh alur utama — autentikasi, registrasi internal/eksternal, peminjaman,
penyerahan, pengembalian sebagian/penuh, penolakan, pembaruan stok, laporan,
ekspor, dan pembatasan akses — **berfungsi** dan memenuhi aturan bisnis pada
spesifikasi.
