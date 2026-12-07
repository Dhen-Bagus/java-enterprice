# TAHAP 1 — ANALISIS DATABASE & LINGKUNGAN
## PUSTAKA KAMPUS — Sistem Informasi Perpustakaan Kampus

> **Status arsip:** dokumen ini adalah hasil analisis Tahap 1. Seluruh revisi
> database dan aplikasi telah diimplementasikan. Kondisi akhir didokumentasikan
> di [README](../README.md), [DATABASE.md](DATABASE.md), dan
> [HASIL_PENGUJIAN.md](HASIL_PENGUJIAN.md).

| Item | Keterangan |
|---|---|
| Tanggal analisis | 7 Desember 2026, 22:21 WIB |
| Lokasi project | `C:\Users\Dhen Bagus\OneDrive\Documents\JAVA ENTERPRICE` |
| Database | `perpustakaan_kampus` @ `127.0.0.1:3307` |
| Status tahap | **SELESAI — menunggu persetujuan untuk Tahap 2** |

---

## 1. Ringkasan Eksekutif

1. Folder project **hanya berisi satu file**: `database_perpustakaan.sql` (4.176 byte). Belum ada source code Java, `pom.xml`, maupun konfigurasi Tomcat. Project bersifat **greenfield** untuk sisi aplikasi.
2. Database `perpustakaan_kampus` **aktif dan dapat diakses** (MySQL 8.0.43, port 3307, user `root`). Terdapat **tepat 7 tabel** sesuai spesifikasi.
3. **Tidak ada data transaksi yang berisiko hilang**: tabel `anggota`, `petugas`, `peminjaman`, `detail_peminjaman`, dan `pengembalian` berisi **0 baris**. Hanya `kategori` (5 baris) dan `buku` (10 baris) yang berisi data.
4. Struktur database saat ini **belum memenuhi** kebutuhan aplikasi: belum ada NIM, universitas, password anggota, role petugas, status pengembalian, maupun detail pengembalian.
5. **Backup sudah dibuat dan diverifikasi** sebelum perubahan apa pun.
6. **Temuan lingkungan paling kritis**: satu-satunya Tomcat yang terpasang adalah **XAMPP Tomcat 8.5.99** (`javax.servlet`, sudah EOL, tidak cocok dengan Java 24 dan bukan Jakarta EE). Diperlukan **Apache Tomcat 10.1.62** (Jakarta EE 10) — unduhan sudah diverifikasi tersedia.
7. File SQL lama **tidak dapat dipakai ulang sebagai skrip instalasi** karena memiliki baris rusak (`pengembalian` di baris 113) dan perintah `SHOW/SELECT` yang bukan bagian instalasi.

---

## 2. Kondisi Lingkungan

| Komponen | Terdeteksi | Status | Catatan |
|---|---|---|---|
| OS | Windows 11 (10.0.26200), x64 | OK | — |
| JDK | Oracle JDK **24.0.2** (`C:\Program Files\Java\jdk-24`) | OK | Akan dikompilasi dengan `--release 17` agar stabil di Tomcat |
| `JAVA_HOME` | `C:\Program Files\Java\jdk-24` | OK | — |
| Maven | **3.9.11** (`C:\Program Files\apache-maven-3.9.11`) | OK | Menggunakan JDK 24 |
| MySQL Server | **8.0.43** — service `MySQL80` **Running** | OK | Port **3307** (sesuai `.ini`), `mysqlx_port=33060` |
| MySQL Client | `C:\Program Files\MySQL\MySQL Server 8.0\bin\mysql.exe` | OK | Tidak ada di `PATH`, dipanggil via path absolut |
| Kredensial DB | `root` / `142323` @ 127.0.0.1:3307 | **Terverifikasi** | Hak akses penuh (ALL PRIVILEGES + GRANT) |
| Tomcat | **XAMPP Tomcat 8.5.99** (`C:\xampp\tomcat`) | **TIDAK MEMADAI** | `javax.servlet`, EOL, tidak mendukung Java 24/Jakarta |
| Tomcat 10.x/11.x | Tidak ditemukan | **Perlu instalasi** | Unduhan resmi 15,3 MB tersedia (HTTP 200) |
| Port 8080 / 8005 / 8009 | Tidak ada listener | **Kosong** | Aman untuk Tomcat baru |
| Port 80 / 443 | Tidak ada listener | Kosong | XAMPP Apache tidak berjalan |
| Internet | `repo1.maven.org` & `dlcdn.apache.org` → HTTP 200 | OK | Dependency Maven dapat diunduh |
| Browser uji | Chrome & Edge terpasang | OK | Untuk pengujian UI |
| Disk C: | 233 GB bebas | OK | — |
| Lokasi project | Di dalam folder **OneDrive** | **Perlu perhatian** | Sinkronisasi dapat mengunci `target/`; akan ditambahkan catatan |

### Keputusan teknis lingkungan yang diusulkan

| Aspek | Keputusan | Alasan |
|---|---|---|
| Servlet container | **Apache Tomcat 10.1.62** (Jakarta EE 10) di `C:\tools\apache-tomcat-10.1.62` | Satu-satunya jalur yang benar untuk `jakarta.servlet` + Java 24. Tomcat 8.5.99 XAMPP tidak dipakai. |
| Java target | **release 17** | Didukung Tomcat 10.1, stabil, dan tetap dapat dikompilasi oleh JDK 24. |
| API | `jakarta.servlet-api 6.0.0`, `jakarta.servlet.jsp-api 3.1.1`, JSTL 3.0 (`jakarta.tags.core`) | Standar Jakarta EE 10. |
| JDBC | `mysql-connector-j` + **HikariCP** | Connection pool, bukan DriverManager per request. |
| Password | **BCrypt** (`org.mindrot:jbcrypt:0.4`) | Sesuai spesifikasi. |
| Frontend | **CSS custom** + Chart.js lokal (tanpa Bootstrap) | Sesuai arahan "prioritaskan CSS custom"; aplikasi tetap jalan offline. |
| PDF / Excel | OpenPDF + Apache POI | Ekspor laporan. |

---

## 3. Inventaris Project

```
JAVA ENTERPRICE\
└── database_perpustakaan.sql      (4.176 byte — satu-satunya file)
```

Tidak ditemukan: `pom.xml`, `src/`, `web.xml`, `.git`, `README`, konfigurasi Tomcat, atau file Java apa pun.

### Cacat file SQL lama
| Baris | Masalah | Dampak |
|---|---|---|
| 113 | Teks liar `pengembalian` setelah `);` | **Import ulang gagal** (syntax error) |
| 115–118 | `USE`, `SHOW TABLES`, `SELECT *` bercampur di skrip instalasi | Bukan skrip instalasi yang bersih |
| 1 | `CREATE DATABASE` tanpa `CHARACTER SET`/`COLLATE` | Tidak eksplisit, bergantung default server |
| Semua | Tanpa `IF NOT EXISTS`, tanpa nama constraint, tanpa index tambahan | Tidak idempotent, sulit dirawat |
| — | Tidak ada seed `petugas`/admin | **Tidak ada akun yang bisa login** |
| — | Tidak ada tabel `pengaturan`, `detail_pengembalian`, `log_aktivitas` | Fitur Pengaturan/Laporan/Audit tidak punya landasan |

---

## 4. Analisis Database (AS-IS)

### 4.1 Koneksi & server
- Versi: **MySQL 8.0.43** (Community Server, Win64)
- Port: **3307**, `datadir`: `C:/ProgramData/MySQL/MySQL Server 8.0/Data`
- `sql_mode`: `ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION`
  → Semua query agregasi laporan **wajib** patuh `ONLY_FULL_GROUP_BY`.
- Engine/collation seluruh tabel: **InnoDB / utf8mb4_0900_ai_ci**
- Trigger/View/Stored Routine: **tidak ada**

### 4.2 Daftar tabel, volume, dan kunci

| # | Tabel | Baris | PK | Foreign Key | Unique |
|---|---|---|---|---|---|
| 1 | `anggota` | 0 | `id_anggota` | — | `nomor_identitas` |
| 2 | `buku` | 10 | `id_buku` | `id_kategori → kategori.id_kategori` | `kode_buku` |
| 3 | `kategori` | 5 | `id_kategori` | — | — |
| 4 | `petugas` | 0 | `id_petugas` | — | `username` |
| 5 | `peminjaman` | 0 | `id_peminjaman` | `id_anggota → anggota`, `id_petugas → petugas` | — |
| 6 | `detail_peminjaman` | 0 | `id_detail` | `id_peminjaman → peminjaman`, `id_buku → buku` | — |
| 7 | `pengembalian` | 0 | `id_pengembalian` | `id_peminjaman → peminjaman`, `id_petugas → petugas` | — |

**Peta relasi (AS-IS):**

```
kategori 1 ──── N buku 1 ──── N detail_peminjaman N ──── 1 peminjaman
anggota  1 ──── N peminjaman N ──── 1 petugas
peminjaman 1 ──── N pengembalian N ──── 1 petugas
```

Seluruh FK memakai aksi default **RESTRICT** (tidak ada CASCADE) — sudah benar untuk integritas data perpustakaan.

### 4.3 Struktur kolom (ringkas)

**`anggota`**
```
id_anggota       INT PK AI
nomor_identitas  VARCHAR(20) NOT NULL UNIQUE   ← harus dihapus (diganti NIM)
nama_anggota     VARCHAR(100) NOT NULL
jenis_anggota    VARCHAR(20) NOT NULL          ← tanpa constraint
program_studi    VARCHAR(100)
fakultas         VARCHAR(100)
email_kampus     VARCHAR(100)                  ← nama tidak cocok untuk mahasiswa eksternal
no_telepon       VARCHAR(15)
tanggal_daftar   DATE NOT NULL
status_anggota   VARCHAR(20) NOT NULL          ← tanpa constraint
                                               ← TIDAK ADA password_hash (tidak bisa login)
                                               ← TIDAK ADA universitas
```

**`petugas`**
```
id_petugas       INT PK AI
nama_petugas     VARCHAR(100) NOT NULL
email_petugas    VARCHAR(100)
username         VARCHAR(50) NOT NULL UNIQUE   ← login diwajibkan via ID, bukan username
password_hash    VARCHAR(255) NOT NULL
status_petugas   VARCHAR(20) NOT NULL
                                               ← TIDAK ADA role (admin vs petugas)
                                               ← TIDAK ADA flag must_change_password
```

**`buku`** — `id_buku`, `id_kategori` (FK), `kode_buku` (UQ), `judul_buku`, `penulis`, `penerbit`, `tahun_terbit YEAR`, `isbn`, `lokasi_rak`, `stok_total`, `stok_tersedia`.
Tidak ada `CHECK` yang menjamin `0 ≤ stok_tersedia ≤ stok_total`.

**`kategori`** — `id_kategori`, `nama_kategori` (tidak unik), `keterangan`.

**`peminjaman`**
```
id_peminjaman        INT PK AI
id_anggota           INT NOT NULL FK
id_petugas           INT NOT NULL FK   ← wajib, padahal pengajuan dibuat mahasiswa
tanggal_pinjam       DATE NOT NULL
tanggal_jatuh_tempo  DATE NOT NULL
status_peminjaman    VARCHAR(30) NOT NULL
                                       ← tidak ada tanggal pengajuan/persetujuan/penyerahan
                                       ← tidak ada alasan penolakan / catatan
```

**`detail_peminjaman`** — `id_detail`, `id_peminjaman`, `id_buku`, `jumlah_pinjam`, `jumlah_kembali DEFAULT 0`, `status_detail VARCHAR(30)`.

**`pengembalian`**
```
id_pengembalian          INT PK AI
id_peminjaman            INT NOT NULL FK
id_petugas               INT NOT NULL FK
tanggal_kembali          DATE NOT NULL
keterlambatan_hari       INT NOT NULL DEFAULT 0
denda                    DECIMAL(10,2) NOT NULL DEFAULT 0
status_pembayaran_denda  VARCHAR(20) NOT NULL
                         ← TIDAK ADA status_pengembalian
                         ← TIDAK ADA rincian buku/jumlah yang dikembalikan
                         ← Tidak bisa mencatat pengembalian sebagian per buku
```

### 4.4 Data yang ada (tidak boleh hilang)

`kategori`: Pemrograman, Database, Jaringan Komputer, Kecerdasan Buatan, Teknologi Informasi.
`buku`: 10 judul (BK001–BK010), seluruhnya `stok_total = stok_tersedia` (5,4,3,4,3,3,5,2,2,5).
`AUTO_INCREMENT` berikutnya: `buku = 11`, `kategori = 6`; tabel lain = 1.

---

## 5. Kesenjangan terhadap Kebutuhan (GAP Analysis)

| # | Kebutuhan | Kondisi AS-IS | Gap | Rencana |
|---|---|---|---|---|
| G1 | Login mahasiswa dengan **NIM** | Tidak ada kolom NIM, tidak ada password | **Kritis** | Tambah `nim` (UQ) + `password_hash`, hapus `nomor_identitas` |
| G2 | Kolom **universitas** | Tidak ada | **Kritis** | Tambah `universitas VARCHAR(150) NOT NULL` |
| G3 | Pembedaan internal/eksternal | `jenis_anggota` bebas string | Sedang | Jadikan `ENUM('INTERNAL','EKSTERNAL')` + validasi backend |
| G4 | Login petugas dengan **ID integer** | Ada `username`, login tidak jelas | **Kritis** | Login via `id_petugas`, hapus `username` |
| G5 | Role **ADMIN vs PETUGAS** | Tidak ada | **Kritis** | Tambah `role_petugas ENUM('ADMIN','PETUGAS')` |
| G6 | **7 status peminjaman** | VARCHAR bebas | **Kritis** | `ENUM` 7 nilai + state machine + transisi tervalidasi |
| G7 | **Status pengembalian** | Tidak ada | **Kritis** | Tambah `status_pengembalian` (5 nilai) |
| G8 | Pengembalian **per buku / sebagian** | 1 baris = 1 peminjaman, tanpa rincian | **Kritis** | Tabel baru `detail_pengembalian` |
| G9 | Jumlah buku yang dikembalikan | Tidak tercatat | **Kritis** | `detail_pengembalian.jumlah_diajukan` & `jumlah_diterima` |
| G10 | Pengajuan peminjaman oleh mahasiswa | `id_petugas NOT NULL` | **Kritis** | `id_petugas` → `NULL` (petugas pengesah) |
| G11 | Jejak waktu proses | Hanya `DATE` | Sedang | Kolom `DATETIME` pengajuan/persetujuan/penyerahan + `created_at/updated_at` |
| G12 | Alasan penolakan | Tidak ada | Sedang | `alasan_penolakan TEXT` |
| G13 | Menu **Pengaturan** | Tidak ada tabel | Sedang | Tabel `pengaturan` (key-value) |
| G14 | **Aktivitas terbaru** & audit | Tidak ada | Sedang | Tabel `log_aktivitas` |
| G15 | Integritas stok | Tidak ada constraint | **Kritis** | `CHECK` + transaksi + `SELECT … FOR UPDATE` |
| G16 | Akun admin awal | `petugas` kosong | **Kritis** | Bootstrap aman (password acak, bukan hardcode) |
| G17 | Index performa | Hanya index FK/UQ | Rendah | Index status, jatuh tempo, judul, universitas |
| G18 | Skrip instalasi bersih | File SQL rusak | Sedang | Tulis ulang `database/perpustakaan_kampus.sql` |

---

## 6. Rencana Revisi Database (TO-BE)

> Seluruh perubahan dilakukan **setelah** backup dan **setelah disetujui**. Tabel transaksi kosong sehingga risiko kehilangan data = **nol**; data `buku` dan `kategori` tidak disentuh.

### 6.1 Tabel `anggota`
| Aksi | Kolom / Objek | Definisi |
|---|---|---|
| DROP | `nomor_identitas` | Diganti NIM (sesuai instruksi) |
| ADD | `nim` | `VARCHAR(20) NOT NULL UNIQUE` — identitas login |
| ADD | `universitas` | `VARCHAR(150) NOT NULL DEFAULT 'Universitas Budi Luhur'` |
| ADD | `password_hash` | `VARCHAR(255) NOT NULL` (BCrypt) |
| RENAME | `email_kampus` → `email` | `VARCHAR(120) NULL` (tabel kosong → aman) |
| MODIFY | `jenis_anggota` | `ENUM('INTERNAL','EKSTERNAL') NOT NULL` |
| MODIFY | `status_anggota` | `ENUM('AKTIF','NONAKTIF','DIBLOKIR') NOT NULL DEFAULT 'AKTIF'` |
| MODIFY | `no_telepon` | `VARCHAR(20)` |
| ADD | `last_login_at` | `DATETIME NULL` |
| ADD | `created_at`, `updated_at` | `TIMESTAMP` otomatis |
| ADD | Index | `idx_anggota_universitas`, `idx_anggota_jenis` |

### 6.2 Tabel `petugas`
| Aksi | Kolom / Objek | Definisi |
|---|---|---|
| DROP | `username` | Login memakai `id_petugas` (integer, maks 10 digit) |
| ADD | `role_petugas` | `ENUM('ADMIN','PETUGAS') NOT NULL DEFAULT 'PETUGAS'` |
| MODIFY | `status_petugas` | `ENUM('AKTIF','NONAKTIF') NOT NULL DEFAULT 'AKTIF'` |
| ADD | `must_change_password` | `TINYINT(1) NOT NULL DEFAULT 0` |
| ADD | `last_login_at` | `DATETIME NULL` |
| ADD | `created_at`, `updated_at` | `TIMESTAMP` otomatis |

### 6.3 Tabel `buku` & `kategori`
- `buku`: tambah `CHECK (stok_total >= 0)`, `CHECK (stok_tersedia >= 0 AND stok_tersedia <= stok_total)`, index `idx_buku_judul`, `created_at/updated_at`.
- `kategori`: `nama_kategori` → `UNIQUE`, index untuk filter.
- FK dipertahankan **RESTRICT**; penghapusan buku/kategori yang sudah dipakai transaksi akan ditolak dan ditangani service dengan pesan ramah.

### 6.4 Tabel `peminjaman`
| Aksi | Kolom | Definisi |
|---|---|---|
| MODIFY | `id_petugas` | `INT NULL` — diisi saat disetujui/diserahkan |
| MODIFY | `status_peminjaman` | `ENUM('MENUNGGU_PERSETUJUAN','DISETUJUI','DIPINJAM','SEBAGIAN_DIKEMBALIKAN','SELESAI','DITOLAK','TERLAMBAT')` |
| ADD | `kode_peminjaman` | `VARCHAR(24) NOT NULL UNIQUE` (contoh `PJM-20261207-0001`) |
| ADD | `tanggal_pengajuan` | `DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP` |
| ADD | `tanggal_persetujuan` | `DATETIME NULL` |
| ADD | `tanggal_diserahkan` | `DATETIME NULL` |
| ADD | `catatan` | `TEXT NULL` |
| ADD | `alasan_penolakan` | `TEXT NULL` |
| ADD | `created_at`, `updated_at` | `TIMESTAMP` |
| ADD | Index | `idx_peminjaman_status (status_peminjaman, tanggal_jatuh_tempo)`, `idx_peminjaman_anggota` |

### 6.5 Tabel `detail_peminjaman`
- `status_detail` → `ENUM('MENUNGGU','DIPINJAM','SEBAGIAN_DIKEMBALIKAN','DIKEMBALIKAN','HILANG')`.
- `CHECK (jumlah_pinjam > 0)`, `CHECK (jumlah_kembali >= 0 AND jumlah_kembali <= jumlah_pinjam)`.
- `UNIQUE (id_peminjaman, id_buku)` — mencegah satu buku muncul dua kali dalam satu transaksi.

### 6.6 Tabel `pengembalian`
| Aksi | Kolom | Definisi |
|---|---|---|
| MODIFY | `id_petugas` | `INT NULL` — NULL saat diajukan mahasiswa, terisi saat dikonfirmasi |
| ADD | `kode_pengembalian` | `VARCHAR(24) NOT NULL UNIQUE` |
| ADD | `status_pengembalian` | `ENUM('MENUNGGU_KONFIRMASI','DITERIMA','SEBAGIAN_DIKEMBALIKAN','SELESAI','DITOLAK') NOT NULL DEFAULT 'MENUNGGU_KONFIRMASI'` |
| ADD | `tanggal_pengajuan` | `DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP` |
| ADD | `tanggal_konfirmasi` | `DATETIME NULL` |
| MODIFY | `status_pembayaran_denda` | `ENUM('TIDAK_ADA','BELUM_DIBAYAR','LUNAS') NOT NULL DEFAULT 'TIDAK_ADA'` |
| ADD | `catatan` | `TEXT NULL` |
| ADD | `created_at`, `updated_at` | `TIMESTAMP` |

### 6.7 Tabel baru `detail_pengembalian`
```
id_detail_pengembalian  INT PK AI
id_pengembalian         INT NOT NULL  FK → pengembalian
id_detail_peminjaman    INT NOT NULL  FK → detail_peminjaman
jumlah_diajukan         INT NOT NULL          -- diisi mahasiswa
jumlah_diterima         INT NOT NULL DEFAULT 0 -- diisi petugas saat konfirmasi
kondisi                 ENUM('BAIK','RUSAK_RINGAN','RUSAK_BERAT','HILANG') DEFAULT 'BAIK'
catatan                 VARCHAR(255) NULL
UNIQUE (id_pengembalian, id_detail_peminjaman)
CHECK (jumlah_diajukan > 0)
CHECK (jumlah_diterima >= 0 AND jumlah_diterima <= jumlah_diajukan)
```

### 6.8 Tabel baru `pengaturan`
```
id_pengaturan    INT PK AI
nama_pengaturan  VARCHAR(60) NOT NULL UNIQUE
nilai            TEXT NOT NULL
keterangan       VARCHAR(255) NULL
updated_at       TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
```
Seed awal: `nama_perpustakaan`, `alamat`, `telepon`, `email`, `jam_buka`, `jam_tutup`,
`lama_pinjam_hari=7`, `maks_pinjam_buku=3`, `denda_per_hari=1000`, `denda_maksimal=50000`.

### 6.9 Tabel baru `log_aktivitas`
```
id_log      BIGINT PK AI
aktor_tipe  ENUM('PETUGAS','ANGGOTA','SISTEM') NOT NULL
id_aktor    INT NULL
aksi        VARCHAR(60) NOT NULL        -- LOGIN, CREATE_BUKU, APPROVE_PEMINJAMAN, ...
entitas     VARCHAR(40) NULL
id_entitas  INT NULL
deskripsi   VARCHAR(255) NOT NULL
ip_address  VARCHAR(45) NULL
created_at  TIMESTAMP DEFAULT CURRENT_TIMESTAMP
INDEX (created_at)
```

### 6.10 Ringkasan objek database final
8 tabel: `anggota`, `buku`, `kategori`, `petugas`, `peminjaman`, `detail_peminjaman`, `pengembalian`, `detail_pengembalian` + 2 tabel pendukung (`pengaturan`, `log_aktivitas`) = **10 tabel**.

---

## 7. State Machine

### 7.1 `peminjaman.status_peminjaman`
```
                ┌──────────────────────┐
                │ MENUNGGU_PERSETUJUAN │
                └───────┬──────────┬───┘
             setujui    │          │   tolak
                        ▼          ▼
                  ┌──────────┐  ┌────────┐
                  │ DISETUJUI│  │ DITOLAK│
                  └────┬─────┘  └────────┘
              serahkan │
                       ▼
                  ┌──────────┐   lewat jatuh tempo
                  │ DIPINJAM │ ───────────────► ┌───────────┐
                  └────┬─────┘                  │ TERLAMBAT │
        kembali sebagian│                        └─────┬─────┘
                       ▼                              │ kembali sebagian
             ┌──────────────────────┐                 ▼
             │ SEBAGIAN_DIKEMBALIKAN│◄────────────────┘
             └──────────┬───────────┘
                 lunas  │
                        ▼
                   ┌─────────┐
                   │ SELESAI │
                   └─────────┘
```
Aturan:
- `TERLAMBAT` di-set otomatis oleh *scheduled refresh* + *lazy refresh* saat halaman diakses, hanya bila `tanggal_jatuh_tempo < CURDATE()` dan masih ada sisa buku.
- Status `SELESAI` dihitung ulang dari total `jumlah_kembali = jumlah_pinjam` pada **seluruh** detail.
- Transisi tidak sah ditolak di Service (bukan hanya di UI).

### 7.2 `detail_peminjaman.status_detail`
`MENUNGGU` → `DIPINJAM` (saat serah) → `SEBAGIAN_DIKEMBALIKAN` → `DIKEMBALIKAN`; `HILANG` bila dicatat petugas.

### 7.3 `pengembalian.status_pengembalian`
```
MENUNGGU_KONFIRMASI ──► DITERIMA               (diterima penuh, pinjaman masih ada sisa lain)
                    ├──► SEBAGIAN_DIKEMBALIKAN (diterima < diajukan)
                    ├──► SELESAI               (pinjaman tuntas)
                    └──► DITOLAK               (ditolak / diterima 0)
```

---

## 8. Aturan Stok & Pengembalian (Desain)

### 8.1 Alur stok resmi
| Langkah | Aksi | Stok |
|---|---|---|
| 1 | Mahasiswa mengajukan peminjaman | tidak berubah |
| 2 | Admin menyetujui (validasi stok tersedia + sisa komitmen) | tidak berubah |
| 3 | Admin menyerahkan buku → status `DIPINJAM` | **berkurang** sebesar jumlah diserahkan |
| 4 | Mahasiswa mengajukan pengembalian | tidak berubah |
| 5 | Admin mengonfirmasi jumlah diterima | **bertambah** sebesar jumlah diterima |
| 6 | Pengembalian ditolak | **tidak berubah** |

### 8.2 Invarian yang dijaga
1. `0 ≤ stok_tersedia ≤ stok_total`.
2. Stok tidak pernah negatif — `UPDATE buku SET stok_tersedia = stok_tersedia - ? WHERE id_buku = ? AND stok_tersedia >= ?` dan cek `affectedRows = 1`.
3. Stok hanya bertambah **satu kali** per detail pengembalian: konfirmasi dijaga status `MENUNGGU_KONFIRMASI` + `SELECT … FOR UPDATE` pada baris `pengembalian` dan `detail_peminjaman`.
4. `jumlah_diterima ≤ jumlah_diajukan ≤ sisa belum kembali` divalidasi di server.
5. Seluruh operasi tulis memakai **satu koneksi + transaksi** (`setAutoCommit(false)`, `commit`, `rollback`).
6. Penerimaan melebihi sisa pinjaman ditolak.
7. Setiap konfirmasi menulis `log_aktivitas`.

---

## 9. Rencana Migrasi & Keamanan Data

| Langkah | Tindakan |
|---|---|
| 1 | Backup penuh — **SUDAH**: `database/backup/perpustakaan_kampus_before_revision_20261207_222106.sql` (9.906 byte, terverifikasi) |
| 2 | Tulis `database/migration/V2__revisi_tahap2.sql` (ALTER TABLE berurutan, aman untuk tabel kosong) |
| 3 | Terapkan migrasi di dalam sesi tunggal, cek `SHOW WARNINGS` |
| 4 | Verifikasi: `SHOW TABLES`, `DESCRIBE`, `SHOW CREATE TABLE`, hitung ulang baris `buku`=10, `kategori`=5 |
| 5 | Uji rollback: restore dari backup di database uji `perpustakaan_kampus_verify` (bukan database aktif) |
| 6 | Tulis ulang `database/perpustakaan_kampus.sql` sebagai skrip instalasi final (bersih, idempotent) |
| 7 | Dokumentasikan ERD & kamus data di `docs/DATABASE.md` |

**Dampak FK:** semua perubahan kolom dilakukan pada tabel yang tidak direferensikan oleh data; `id_petugas` diubah menjadi NULL-able tanpa memutus FK; tabel baru hanya menambah relasi. Tidak ada `DROP TABLE`.

---

## 10. Rencana Struktur Project (Tahap 3)

```
JAVA ENTERPRICE\
├── pom.xml
├── README.md
├── database\
│   ├── perpustakaan_kampus.sql          ← instalasi final
│   ├── migration\V2__revisi_tahap2.sql
│   └── backup\…
├── docs\
│   ├── TAHAP1_ANALISIS.md
│   ├── DATABASE.md
│   └── PANDUAN_MENJALANKAN.md
├── tools\                                ← Tomcat 10.1.62 (atau C:\tools)
└── src\main\
    ├── java\id\ac\budiluhur\pustaka\
    │   ├── config\      AppConfig, DatabaseConfig, AppBootstrapListener
    │   ├── model\       Anggota, Petugas, Buku, Kategori, Peminjaman,
    │   │                DetailPeminjaman, Pengembalian, DetailPengembalian,
    │   │                Pengaturan, LogAktivitas, SessionUser
    │   ├── dao\         …Dao + impl (PreparedStatement, transaksi)
    │   ├── service\     AuthService, BukuService, PeminjamanService,
    │   │                PengembalianService, LaporanService, PengaturanService
    │   ├── controller\  LandingServlet, LoginServlet, RegisterServlet,
    │   │                admin\…, mahasiswa\…, laporan\…
    │   ├── filter\      EncodingFilter, AuthFilter, RoleFilter, CsrfFilter
    │   └── util\        PasswordUtil, ValidationUtil, FlashUtil, HtmlUtil,
    │                    KodeGenerator, DateUtil, JsonUtil
    ├── resources\
    │   └── db.properties
    └── webapp\
        ├── WEB-INF\views\{landing,auth,admin,mahasiswa,laporan,layout,components}\
        ├── WEB-INF\web.xml
        └── assets\{css,js,img}\
```

---

## 11. Risiko & Mitigasi

| Risiko | Level | Mitigasi |
|---|---|---|
| Tomcat 8.5.99 terpakai tanpa sengaja | Tinggi | Dokumentasi tegas; gunakan Tomcat 10.1.62; `web.xml` versi 6.0 |
| OneDrive mengunci `target/` saat build | Sedang | Build & deploy ke `C:\tools`; dokumentasikan pengecualian OneDrive |
| `ONLY_FULL_GROUP_BY` memecahkan query laporan | Sedang | Semua agregasi memakai `GROUP BY` lengkap / subquery |
| Stok bertambah ganda | Tinggi | Transaksi + row lock + guard status + uji skenario ganda |
| Admin awal tidak bisa login | Tinggi | Bootstrap listener + password acak + `must_change_password` |
| Password hardcode di repo | Tinggi | Tidak ada password plaintext di source; hanya hash di DB |
| Data `buku`/`kategori` rusak saat migrasi | Rendah | Backup + verifikasi jumlah baris + uji restore |
| File SQL lama diimpor ulang | Sedang | Ganti dengan skrip final yang bersih |

---

## 12. Keputusan yang Membutuhkan Persetujuan

| # | Keputusan | Usulan default |
|---|---|---|
| D1 | Instal **Tomcat 10.1.62** di `C:\tools\apache-tomcat-10.1.62` (port 8080) | Ya |
| D2 | Hapus `username` petugas; login admin via `id_petugas` (integer) | Ya |
| D3 | Rename `email_kampus` → `email`; hapus `nomor_identitas`; tambah `nim`, `universitas`, `password_hash` | Ya |
| D4 | Tambah tabel `detail_pengembalian`, `pengaturan`, `log_aktivitas` | Ya |
| D5 | Bootstrap admin: password acak dibuat saat startup pertama, ditulis ke `logs/ADMIN_INITIAL_PASSWORD.txt`, wajib ganti saat login pertama | Ya |
| D6 | Kebijakan default: pinjam 7 hari, maks 3 buku, denda Rp1.000/hari (dapat diubah di Pengaturan) | Ya |
| D7 | Frontend CSS custom + Chart.js lokal (tanpa Bootstrap) | Ya |
| D8 | Login auto-detect: cek `petugas` berdasarkan ID lebih dulu, lalu `anggota` berdasarkan NIM | Ya |

---

## 13. Checklist Tahap 1

- [x] Periksa folder project
- [x] Temukan & baca file SQL
- [x] Periksa Java, Maven, Tomcat
- [x] Periksa MySQL (service, port, kredensial)
- [x] `SHOW TABLES`
- [x] `DESCRIBE` 7 tabel
- [x] `SHOW CREATE TABLE` + daftar PK/FK
- [x] Identifikasi kebutuhan perubahan
- [x] Backup database + verifikasi
- [x] Laporan analisis & rencana revisi

**Tahap 2 belum dijalankan.** Menunggu persetujuan.
