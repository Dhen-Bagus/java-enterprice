# Panduan Menjalankan PUSTAKA KAMPUS

Panduan ini menjelaskan cara menjalankan aplikasi dari nol di Windows.

---

## 1. Prasyarat

| Kebutuhan | Versi | Lokasi pada mesin ini |
|---|---|---|
| JDK | 17+ (dipakai 24.0.2) | `C:\Program Files\Java\jdk-24` |
| Maven | 3.9+ | `C:\Program Files\apache-maven-3.9.11` |
| MySQL Server | 8.0.x | service `MySQL80`, port **3307** |
| Apache Tomcat | **10.1.x** | `C:\tools\apache-tomcat-10.1.62` |
| Browser | Chrome/Edge/Firefox | — |

> **Penting:** jangan memakai Tomcat 8.5 bawaan XAMPP. Aplikasi ini memakai
> `jakarta.servlet.*` (Jakarta EE 10) yang hanya didukung Tomcat 10+.

---

## 2. Menyiapkan Database

Database `perpustakaan_kampus` sudah ada. Untuk memeriksa:

```bat
set MYSQL_PWD=142323
"C:\Program Files\MySQL\MySQL Server 8.0\bin\mysql.exe" -h 127.0.0.1 -P 3307 -u root -e "SHOW TABLES FROM perpustakaan_kampus;"
```

Harus muncul 10 tabel:

```
anggota, buku, detail_peminjaman, detail_pengembalian, kategori,
log_aktivitas, peminjaman, pengaturan, pengembalian, petugas
```

### Instalasi ulang dari nol (opsional)

> **PERINGATAN:** skrip ini menghapus seluruh data pada database
> `perpustakaan_kampus`. Backup terlebih dahulu.

```bat
"C:\Program Files\MySQL\MySQL Server 8.0\bin\mysqldump.exe" -h 127.0.0.1 -P 3307 -u root --databases perpustakaan_kampus --result-file="backup-sebelum-reinstall.sql"

"C:\Program Files\MySQL\MySQL Server 8.0\bin\mysql.exe" -h 127.0.0.1 -P 3307 -u root < database\perpustakaan_kampus.sql
```

Setelah instalasi ulang, akun administrator dibuat otomatis saat aplikasi
pertama kali dijalankan.

### Migrasi dari database lama

Jika memakai database sebelum revisi:

```bat
"C:\Program Files\MySQL\MySQL Server 8.0\bin\mysql.exe" -h 127.0.0.1 -P 3307 -u root < database\migration\V2__revisi_database.sql
```

---

## 3. Build Aplikasi

Dari folder project:

```bat
build.bat
```

Atau manual:

```bat
mvn clean package -DskipTests
```

Hasil: `target\pustaka-kampus.war` (± 26 MB, termasuk library).

---

## 4. Deploy ke Tomcat

### Cara otomatis

```bat
deploy.bat
```

Script akan: build → menghentikan Tomcat → menyalin WAR → menjalankan Tomcat.

### Cara manual

```bat
set CATALINA_HOME=C:\tools\apache-tomcat-10.1.62
"%CATALINA_HOME%\bin\shutdown.bat"
copy /Y target\pustaka-kampus.war "%CATALINA_HOME%\webapps\pustaka-kampus.war"
"%CATALINA_HOME%\bin\startup.bat"
```

Tunggu 10–15 detik agar Tomcat mengekstrak WAR.

---

## 5. Akses Aplikasi

| Halaman | URL |
|---|---|
| Landing page | http://localhost:8080/pustaka-kampus/ |
| Login | http://localhost:8080/pustaka-kampus/login |
| Registrasi mahasiswa | http://localhost:8080/pustaka-kampus/register |
| Dashboard admin | http://localhost:8080/pustaka-kampus/admin/dashboard |
| Dashboard mahasiswa | http://localhost:8080/pustaka-kampus/mahasiswa/dashboard |

---

## 6. Login Administrator

Saat pertama kali dijalankan, aplikasi membuat administrator:

- **ID Petugas:** `1`
- **Password:** lihat file
  `C:\tools\apache-tomcat-10.1.62\logs\ADMIN_INITIAL_PASSWORD.txt`

Setelah login, sistem **mewajibkan** penggantian password. Setelah diganti,
hapus file tersebut.

Jika ingin menentukan password awal sendiri, set environment variable
sebelum Tomcat dijalankan:

```bat
set PUSTAKA_ADMIN_PASSWORD=PasswordAwalYangKuat123
```

(Berlaku hanya bila belum ada administrator di database.)

### Menambah administrator baru

1. Login sebagai admin.
2. Menu **Administrator** → isi nama, email, password awal.
3. Administrator baru wajib mengganti password saat login pertama.

### Lupa password administrator

Jika masih ada administrator lain, minta administrator tersebut mereset
melalui menu **Administrator → Reset**.

Jika hanya ada satu administrator dan password hilang, buat hash BCrypt baru
lalu perbarui database:

```
UPDATE petugas SET password_hash = '<hash BCrypt>' WHERE id_petugas = 1;
```

Gunakan utilitas BCrypt (mis. kelas `Hash` pada panduan pengujian) — jangan
menyimpan password plaintext.

---

## 7. Skenario Uji Manual

### A. Registrasi & login mahasiswa
1. Buka `/register`.
2. Pilih **Universitas Budi Luhur** → akun internal (boleh meminjam).
3. Daftar lagi dengan **Universitas Lain** → isi nama universitas → akun eksternal.
4. Login memakai NIM masing-masing.

### B. Peminjaman (internal)
1. Login mahasiswa internal → **Katalog** → pilih buku → **Ajukan Peminjaman** (jumlah 1–3).
2. Login admin → **Peminjaman** → status *Menunggu* → **Setujui**.
3. Buka detail → **Serahkan Buku** → stok berkurang, status *Dipinjam*.

### C. Pengembalian sebagian
1. Login mahasiswa → **Peminjaman** → **Ajukan Pengembalian** → isi 1 dari 2 buku.
2. Login admin → **Pengembalian** → **Periksa** → isi jumlah diterima → konfirmasi.
3. Stok bertambah 1, status peminjaman *Sebagian Dikembalikan*.
4. Ulangi untuk sisa buku → status *Selesai*.

### D. Pengembalian ditolak
1. Ajukan pengembalian.
2. Admin → **Tolak** dengan alasan.
3. Stok **tidak berubah**; mahasiswa dapat mengajukan ulang.

### E. Mahasiswa eksternal
1. Login eksternal → halaman buku **tidak menampilkan** form pinjam.
2. Memaksa POST ke `/mahasiswa/pinjam` → ditolak backend.

### F. Otorisasi
- Mahasiswa membuka `/admin/dashboard` → dialihkan ke dashboard mahasiswa.
- Petugas (bukan admin) membuka `/admin/administrator` → **403**.
- POST tanpa token CSRF → **403**.

### G. Laporan
- **Laporan** menampilkan statistik dan grafik.
- **Ekspor PDF** dan **Ekspor Excel** mengunduh file.

---

## 8. Menghentikan Aplikasi

```bat
set CATALINA_HOME=C:\tools\apache-tomcat-10.1.62
"%CATALINA_HOME%\bin\shutdown.bat"
```

---

## 9. Troubleshooting

| Gejala | Penyebab | Solusi |
|---|---|---|
| `404` di `/pustaka-kampus/` | WAR belum selesai diekstrak | Tunggu 15 detik, cek `logs\catalina.*.log` |
| `ClassNotFoundException: jakarta.servlet...` | Memakai Tomcat 8.5 | Gunakan Tomcat 10.1 |
| `Communications link failure` | MySQL berhenti / port salah | Jalankan service `MySQL80`, cek port 3307 |
| `Access denied for user 'root'` | Password salah | Perbarui `db.properties` atau env `PUSTAKA_DB_PASSWORD` |
| Halaman 500 | Error JSP/DB | Lihat `logs\localhost.*.log` |
| Login admin gagal | Password sudah diganti | Lihat file password / reset via admin lain |
| Tomcat tidak mau start | Port 8080 dipakai | Hentikan proses lain atau ubah `conf/server.xml` |
| Perubahan CSS/JSP tidak terlihat | Cache browser | `Ctrl+F5` |
| File terkunci saat build | OneDrive menyinkronkan `target/` | Hentikan sinkronisasi sementara atau build di luar OneDrive |

---

## 10. Konfigurasi Lanjutan

### Mengubah koneksi database

Edit `src/main/resources/db.properties`, lalu build & deploy ulang.

### Mengubah aturan layanan

Login admin → **Pengaturan**:
- Lama pinjam (hari)
- Maksimal buku per pengajuan
- Denda per hari
- Batas maksimal denda
- Jam buka/tutup, identitas perpustakaan

### Mengubah port Tomcat

Edit `C:\tools\apache-tomcat-10.1.62\conf\server.xml`, ubah `port="8080"`
pada Connector, lalu restart.

---

## 11. Lokasi Log

| Log | Isi |
|---|---|
| `C:\tools\apache-tomcat-10.1.62\logs\catalina.*.log` | Startup, deploy, error container |
| `C:\tools\apache-tomcat-10.1.62\logs\localhost.*.log` | Error aplikasi/JSP |
| `C:\tools\apache-tomcat-10.1.62\logs\ADMIN_INITIAL_PASSWORD.txt` | Password admin awal |

---

© 2026 Pustaka Kampus
