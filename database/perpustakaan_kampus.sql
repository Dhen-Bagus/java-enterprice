-- =====================================================================
-- PUSTAKA KAMPUS — Skrip Instalasi Database Final
-- Database : perpustakaan_kampus
-- Server   : MySQL 8.0+
-- Dibuat   : 2026-12-07
--
-- PERINGATAN: skrip ini menghapus tabel lama pada database
-- perpustakaan_kampus. Gunakan untuk instalasi bersih. Untuk database
-- yang sudah berisi data, gunakan database/migration/V2__revisi_database.sql.
--
-- Akun administrator TIDAK di-seed di sini. Akun admin utama dibuat
-- otomatis oleh aplikasi saat pertama kali dijalankan (password acak,
-- ditulis ke logs/ADMIN_INITIAL_PASSWORD.txt).
-- =====================================================================

CREATE DATABASE IF NOT EXISTS perpustakaan_kampus
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_0900_ai_ci;

USE perpustakaan_kampus;

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

DROP TABLE IF EXISTS detail_pengembalian;
DROP TABLE IF EXISTS pengembalian;
DROP TABLE IF EXISTS detail_peminjaman;
DROP TABLE IF EXISTS peminjaman;
DROP TABLE IF EXISTS buku;
DROP TABLE IF EXISTS kategori;
DROP TABLE IF EXISTS petugas;
DROP TABLE IF EXISTS anggota;
DROP TABLE IF EXISTS log_aktivitas;
DROP TABLE IF EXISTS pengaturan;

SET FOREIGN_KEY_CHECKS = 1;

-- ---------------------------------------------------------------------
-- 1. KATEGORI
-- ---------------------------------------------------------------------
CREATE TABLE kategori (
    id_kategori   INT NOT NULL AUTO_INCREMENT,
    nama_kategori VARCHAR(100) NOT NULL,
    keterangan    TEXT NULL,
    PRIMARY KEY (id_kategori),
    UNIQUE KEY uk_kategori_nama (nama_kategori)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- ---------------------------------------------------------------------
-- 2. ANGGOTA (mahasiswa internal & eksternal)
-- ---------------------------------------------------------------------
CREATE TABLE anggota (
    id_anggota      INT NOT NULL AUTO_INCREMENT,
    nim             VARCHAR(20) NOT NULL,
    nama_anggota    VARCHAR(100) NOT NULL,
    universitas     VARCHAR(150) NOT NULL DEFAULT 'Universitas Budi Luhur',
    jenis_anggota   ENUM('INTERNAL','EKSTERNAL') NOT NULL,
    program_studi   VARCHAR(100) NULL,
    fakultas        VARCHAR(100) NULL,
    email           VARCHAR(120) NULL,
    no_telepon      VARCHAR(20) NULL,
    password_hash   VARCHAR(255) NOT NULL,
    tanggal_daftar  DATE NOT NULL,
    status_anggota  ENUM('AKTIF','NONAKTIF','DIBLOKIR') NOT NULL DEFAULT 'AKTIF',
    last_login_at   DATETIME NULL,
    created_at      TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id_anggota),
    UNIQUE KEY uk_anggota_nim (nim),
    KEY idx_anggota_universitas (universitas),
    KEY idx_anggota_jenis (jenis_anggota)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- ---------------------------------------------------------------------
-- 3. PETUGAS & ADMINISTRATOR (login memakai id_petugas)
-- ---------------------------------------------------------------------
CREATE TABLE petugas (
    id_petugas           INT NOT NULL AUTO_INCREMENT,
    nama_petugas         VARCHAR(100) NOT NULL,
    email_petugas        VARCHAR(100) NULL,
    password_hash        VARCHAR(255) NOT NULL,
    role_petugas         ENUM('ADMIN','PETUGAS') NOT NULL DEFAULT 'PETUGAS',
    must_change_password TINYINT(1) NOT NULL DEFAULT 0,
    status_petugas       ENUM('AKTIF','NONAKTIF') NOT NULL DEFAULT 'AKTIF',
    last_login_at        DATETIME NULL,
    created_at           TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at           TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id_petugas)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- ---------------------------------------------------------------------
-- 4. BUKU
-- ---------------------------------------------------------------------
CREATE TABLE buku (
    id_buku        INT NOT NULL AUTO_INCREMENT,
    id_kategori    INT NOT NULL,
    kode_buku      VARCHAR(30) NOT NULL,
    judul_buku     VARCHAR(150) NOT NULL,
    penulis        VARCHAR(100) NULL,
    penerbit       VARCHAR(100) NULL,
    tahun_terbit   YEAR NULL,
    isbn           VARCHAR(20) NULL,
    lokasi_rak     VARCHAR(50) NULL,
    stok_total     INT NOT NULL DEFAULT 0,
    stok_tersedia  INT NOT NULL DEFAULT 0,
    created_at     TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at     TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id_buku),
    UNIQUE KEY uk_buku_kode (kode_buku),
    KEY idx_buku_judul (judul_buku),
    KEY idx_buku_kategori (id_kategori),
    CONSTRAINT fk_buku_kategori FOREIGN KEY (id_kategori)
        REFERENCES kategori (id_kategori) ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT chk_buku_stok_total CHECK (stok_total >= 0),
    CONSTRAINT chk_buku_stok_tersedia CHECK (stok_tersedia >= 0 AND stok_tersedia <= stok_total)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- ---------------------------------------------------------------------
-- 5. PEMINJAMAN
-- ---------------------------------------------------------------------
CREATE TABLE peminjaman (
    id_peminjaman      INT NOT NULL AUTO_INCREMENT,
    kode_peminjaman    VARCHAR(24) NOT NULL,
    id_anggota         INT NOT NULL,
    id_petugas         INT NULL,
    tanggal_pinjam     DATE NOT NULL,
    tanggal_jatuh_tempo DATE NOT NULL,
    status_peminjaman  ENUM('MENUNGGU_PERSETUJUAN','DISETUJUI','DIPINJAM',
                            'SEBAGIAN_DIKEMBALIKAN','SELESAI','DITOLAK','TERLAMBAT')
                       NOT NULL DEFAULT 'MENUNGGU_PERSETUJUAN',
    tanggal_pengajuan  DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    tanggal_persetujuan DATETIME NULL,
    tanggal_diserahkan DATETIME NULL,
    catatan            TEXT NULL,
    alasan_penolakan   TEXT NULL,
    created_at         TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at         TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id_peminjaman),
    UNIQUE KEY uk_peminjaman_kode (kode_peminjaman),
    KEY idx_peminjaman_anggota (id_anggota),
    KEY idx_peminjaman_petugas (id_petugas),
    KEY idx_peminjaman_status (status_peminjaman, tanggal_jatuh_tempo),
    CONSTRAINT fk_peminjaman_anggota FOREIGN KEY (id_anggota)
        REFERENCES anggota (id_anggota) ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT fk_peminjaman_petugas FOREIGN KEY (id_petugas)
        REFERENCES petugas (id_petugas) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- ---------------------------------------------------------------------
-- 6. DETAIL PEMINJAMAN
-- ---------------------------------------------------------------------
CREATE TABLE detail_peminjaman (
    id_detail      INT NOT NULL AUTO_INCREMENT,
    id_peminjaman  INT NOT NULL,
    id_buku        INT NOT NULL,
    jumlah_pinjam  INT NOT NULL,
    jumlah_kembali INT NOT NULL DEFAULT 0,
    status_detail  ENUM('MENUNGGU','DIPINJAM','SEBAGIAN_DIKEMBALIKAN','DIKEMBALIKAN','HILANG')
                   NOT NULL DEFAULT 'MENUNGGU',
    PRIMARY KEY (id_detail),
    UNIQUE KEY uk_detail_pinjam_buku (id_peminjaman, id_buku),
    KEY idx_detail_buku (id_buku),
    CONSTRAINT fk_detail_peminjaman FOREIGN KEY (id_peminjaman)
        REFERENCES peminjaman (id_peminjaman) ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT fk_detail_buku FOREIGN KEY (id_buku)
        REFERENCES buku (id_buku) ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT chk_detail_jumlah_pinjam CHECK (jumlah_pinjam > 0),
    CONSTRAINT chk_detail_jumlah_kembali CHECK (jumlah_kembali >= 0 AND jumlah_kembali <= jumlah_pinjam)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- ---------------------------------------------------------------------
-- 7. PENGEMBALIAN
-- ---------------------------------------------------------------------
CREATE TABLE pengembalian (
    id_pengembalian       INT NOT NULL AUTO_INCREMENT,
    kode_pengembalian     VARCHAR(24) NOT NULL,
    id_peminjaman         INT NOT NULL,
    id_petugas            INT NULL,
    status_pengembalian   ENUM('MENUNGGU_KONFIRMASI','DITERIMA','SEBAGIAN_DIKEMBALIKAN','SELESAI','DITOLAK')
                          NOT NULL DEFAULT 'MENUNGGU_KONFIRMASI',
    tanggal_kembali       DATE NOT NULL,
    tanggal_pengajuan     DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    tanggal_konfirmasi    DATETIME NULL,
    keterlambatan_hari    INT NOT NULL DEFAULT 0,
    denda                 DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    status_pembayaran_denda ENUM('TIDAK_ADA','BELUM_DIBAYAR','LUNAS') NOT NULL DEFAULT 'TIDAK_ADA',
    catatan               TEXT NULL,
    created_at            TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at            TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id_pengembalian),
    UNIQUE KEY uk_pengembalian_kode (kode_pengembalian),
    KEY idx_pengembalian_peminjaman (id_peminjaman),
    KEY idx_pengembalian_petugas (id_petugas),
    KEY idx_pengembalian_status (status_pengembalian),
    CONSTRAINT fk_pengembalian_peminjaman FOREIGN KEY (id_peminjaman)
        REFERENCES peminjaman (id_peminjaman) ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT fk_pengembalian_petugas FOREIGN KEY (id_petugas)
        REFERENCES petugas (id_petugas) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- ---------------------------------------------------------------------
-- 8. DETAIL PENGEMBALIAN
-- ---------------------------------------------------------------------
CREATE TABLE detail_pengembalian (
    id_detail_pengembalian INT NOT NULL AUTO_INCREMENT,
    id_pengembalian        INT NOT NULL,
    id_detail_peminjaman   INT NOT NULL,
    jumlah_diajukan        INT NOT NULL,
    jumlah_diterima        INT NOT NULL DEFAULT 0,
    kondisi                ENUM('BAIK','RUSAK_RINGAN','RUSAK_BERAT','HILANG') NOT NULL DEFAULT 'BAIK',
    catatan                VARCHAR(255) NULL,
    PRIMARY KEY (id_detail_pengembalian),
    UNIQUE KEY uk_dpengembalian_detail (id_pengembalian, id_detail_peminjaman),
    KEY idx_dpengembalian_detail_pinjam (id_detail_peminjaman),
    CONSTRAINT fk_dpengembalian_pengembalian FOREIGN KEY (id_pengembalian)
        REFERENCES pengembalian (id_pengembalian) ON DELETE CASCADE ON UPDATE RESTRICT,
    CONSTRAINT fk_dpengembalian_detail FOREIGN KEY (id_detail_peminjaman)
        REFERENCES detail_peminjaman (id_detail) ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT chk_dpengembalian_diajukan CHECK (jumlah_diajukan > 0),
    CONSTRAINT chk_dpengembalian_diterima CHECK (jumlah_diterima >= 0 AND jumlah_diterima <= jumlah_diajukan)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- ---------------------------------------------------------------------
-- 9. PENGATURAN
-- ---------------------------------------------------------------------
CREATE TABLE pengaturan (
    id_pengaturan   INT NOT NULL AUTO_INCREMENT,
    nama_pengaturan VARCHAR(60) NOT NULL,
    nilai           TEXT NOT NULL,
    keterangan      VARCHAR(255) NULL,
    updated_at      TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id_pengaturan),
    UNIQUE KEY uk_pengaturan_nama (nama_pengaturan)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- ---------------------------------------------------------------------
-- 10. LOG AKTIVITAS
-- ---------------------------------------------------------------------
CREATE TABLE log_aktivitas (
    id_log     BIGINT NOT NULL AUTO_INCREMENT,
    aktor_tipe ENUM('PETUGAS','ANGGOTA','SISTEM') NOT NULL,
    id_aktor   INT NULL,
    aksi       VARCHAR(60) NOT NULL,
    entitas    VARCHAR(40) NULL,
    id_entitas INT NULL,
    deskripsi  VARCHAR(255) NOT NULL,
    ip_address VARCHAR(45) NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id_log),
    KEY idx_log_created (created_at),
    KEY idx_log_aktor (aktor_tipe, id_aktor)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- =====================================================================
-- DATA AWAL
-- =====================================================================

INSERT INTO kategori (nama_kategori, keterangan) VALUES
('Pemrograman', 'Buku bahasa pemrograman dan pengembangan perangkat lunak'),
('Database', 'Buku tentang basis data'),
('Jaringan Komputer', 'Buku tentang jaringan komputer'),
('Kecerdasan Buatan', 'Buku tentang AI dan machine learning'),
('Teknologi Informasi', 'Buku umum tentang teknologi informasi');

INSERT INTO buku
(id_kategori, kode_buku, judul_buku, penulis, penerbit, tahun_terbit, isbn, lokasi_rak, stok_total, stok_tersedia)
VALUES
(1, 'BK001', 'Dasar Pemrograman Java', 'Abdul Kadir', 'Andi Publisher', 2018, NULL, 'A-01', 5, 5),
(1, 'BK002', 'Pemrograman Web dengan PHP dan MySQL', 'Budi Raharjo', 'Informatika', 2019, NULL, 'A-01', 4, 4),
(1, 'BK003', 'Clean Code', 'Robert C. Martin', 'Prentice Hall', 2008, NULL, 'A-02', 3, 3),
(2, 'BK004', 'Database System Concepts', 'Abraham Silberschatz', 'McGraw-Hill', 2019, NULL, 'B-01', 4, 4),
(2, 'BK005', 'Fundamentals of Database Systems', 'Ramez Elmasri', 'Pearson', 2015, NULL, 'B-01', 3, 3),
(3, 'BK006', 'Computer Networking: A Top-Down Approach', 'James F. Kurose', 'Pearson', 2021, NULL, 'C-01', 3, 3),
(3, 'BK007', 'Jaringan Komputer', 'Budi Sutedjo', 'Andi Publisher', 2014, NULL, 'C-02', 5, 5),
(4, 'BK008', 'Artificial Intelligence: A Modern Approach', 'Stuart Russell', 'Pearson', 2021, NULL, 'D-01', 2, 2),
(4, 'BK009', 'Deep Learning', 'Ian Goodfellow', 'MIT Press', 2016, NULL, 'D-01', 2, 2),
(5, 'BK010', 'Pengantar Teknologi Informasi', 'Tata Sutabri', 'Andi Publisher', 2014, NULL, 'E-01', 5, 5);

INSERT INTO pengaturan (nama_pengaturan, nilai, keterangan) VALUES
('nama_perpustakaan', 'Pustaka Kampus', 'Nama perpustakaan'),
('universitas', 'Universitas Budi Luhur', 'Nama universitas induk'),
('alamat', 'Jl. Ciledug Raya, Petukangan Utara, Jakarta Selatan 12260', 'Alamat perpustakaan'),
('telepon', '(021) 5853753', 'Nomor telepon'),
('email', 'perpustakaan@budiluhur.ac.id', 'Email perpustakaan'),
('jam_buka', '08:00', 'Jam buka layanan'),
('jam_tutup', '20:00', 'Jam tutup layanan'),
('hari_libur', 'Sabtu, Minggu & Hari Libur Nasional', 'Hari libur'),
('lama_pinjam_hari', '7', 'Lama peminjaman (hari)'),
('maks_pinjam_buku', '3', 'Maksimal buku per peminjaman'),
('denda_per_hari', '1000', 'Denda keterlambatan per hari (Rupiah)'),
('denda_maksimal', '50000', 'Batas maksimal denda (Rupiah)');

-- =====================================================================
-- SELESAI
-- =====================================================================
