-- =====================================================================
-- PUSTAKA KAMPUS — Migrasi Tahap 2
-- Database : perpustakaan_kampus
-- Server   : MySQL 8.0.43
-- Tanggal  : 2026-12-07
--
-- PRASYARAT : backup sudah dibuat
--   database/backup/perpustakaan_kampus_before_revision_20261207_222106.sql
--
-- Sifat migrasi:
--   * Tidak menghapus tabel.
--   * Tabel transaksi kosong (0 baris) sehingga aman.
--   * Data buku (10) dan kategori (5) tidak diubah.
--   * Defensif: kolom baru diisi dulu, baru dijadikan NOT NULL.
-- =====================================================================

USE perpustakaan_kampus;

-- ---------------------------------------------------------------------
-- 1. ANGGOTA
--    - hapus nomor_identitas, tambah nim (login)
--    - tambah universitas, password_hash
--    - email_kampus -> email
--    - jenis/status menjadi ENUM
-- ---------------------------------------------------------------------
ALTER TABLE anggota
    ADD COLUMN nim VARCHAR(20) NULL AFTER id_anggota,
    ADD COLUMN universitas VARCHAR(150) NULL AFTER nama_anggota,
    ADD COLUMN password_hash VARCHAR(255) NULL AFTER no_telepon,
    ADD COLUMN last_login_at DATETIME NULL AFTER status_anggota,
    ADD COLUMN created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    ADD COLUMN updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP;

-- Defensif untuk instalasi lama yang mungkin sudah berisi data
UPDATE anggota SET nim = nomor_identitas WHERE nim IS NULL;
UPDATE anggota SET universitas = 'Universitas Budi Luhur' WHERE universitas IS NULL OR universitas = '';
-- '!' bukan hash BCrypt yang valid -> akun lama wajib reset password
UPDATE anggota SET password_hash = '!' WHERE password_hash IS NULL;

ALTER TABLE anggota
    MODIFY nim VARCHAR(20) NOT NULL,
    MODIFY universitas VARCHAR(150) NOT NULL DEFAULT 'Universitas Budi Luhur',
    MODIFY password_hash VARCHAR(255) NOT NULL,
    MODIFY jenis_anggota ENUM('INTERNAL','EKSTERNAL') NOT NULL,
    MODIFY status_anggota ENUM('AKTIF','NONAKTIF','DIBLOKIR') NOT NULL DEFAULT 'AKTIF',
    MODIFY no_telepon VARCHAR(20) NULL;

ALTER TABLE anggota RENAME COLUMN email_kampus TO email;
ALTER TABLE anggota MODIFY email VARCHAR(120) NULL;

ALTER TABLE anggota
    ADD UNIQUE KEY uk_anggota_nim (nim),
    ADD KEY idx_anggota_universitas (universitas),
    ADD KEY idx_anggota_jenis (jenis_anggota);

-- Hapus kolom lama setelah NIM terbentuk
ALTER TABLE anggota DROP INDEX nomor_identitas;
ALTER TABLE anggota DROP COLUMN nomor_identitas;

-- ---------------------------------------------------------------------
-- 2. PETUGAS
--    - login memakai id_petugas (integer), username dihapus
--    - tambah role ADMIN/PETUGAS dan keamanan akun
-- ---------------------------------------------------------------------
ALTER TABLE petugas
    ADD COLUMN role_petugas ENUM('ADMIN','PETUGAS') NOT NULL DEFAULT 'PETUGAS' AFTER password_hash,
    ADD COLUMN must_change_password TINYINT(1) NOT NULL DEFAULT 0 AFTER role_petugas,
    ADD COLUMN last_login_at DATETIME NULL AFTER status_petugas,
    ADD COLUMN created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    ADD COLUMN updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    MODIFY status_petugas ENUM('AKTIF','NONAKTIF') NOT NULL DEFAULT 'AKTIF';

ALTER TABLE petugas DROP INDEX username;
ALTER TABLE petugas DROP COLUMN username;

-- ---------------------------------------------------------------------
-- 3. BUKU & KATEGORI
-- ---------------------------------------------------------------------
ALTER TABLE buku
    ADD COLUMN created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    ADD COLUMN updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    ADD KEY idx_buku_judul (judul_buku),
    ADD CONSTRAINT chk_buku_stok_total     CHECK (stok_total >= 0),
    ADD CONSTRAINT chk_buku_stok_tersedia  CHECK (stok_tersedia >= 0 AND stok_tersedia <= stok_total);

ALTER TABLE kategori
    ADD UNIQUE KEY uk_kategori_nama (nama_kategori);

-- ---------------------------------------------------------------------
-- 4. PEMINJAMAN
-- ---------------------------------------------------------------------
ALTER TABLE peminjaman
    MODIFY id_petugas INT NULL,
    MODIFY status_peminjaman ENUM(
        'MENUNGGU_PERSETUJUAN','DISETUJUI','DIPINJAM',
        'SEBAGIAN_DIKEMBALIKAN','SELESAI','DITOLAK','TERLAMBAT'
    ) NOT NULL DEFAULT 'MENUNGGU_PERSETUJUAN',
    ADD COLUMN kode_peminjaman VARCHAR(24) NULL AFTER id_peminjaman,
    ADD COLUMN tanggal_pengajuan DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP AFTER status_peminjaman,
    ADD COLUMN tanggal_persetujuan DATETIME NULL AFTER tanggal_pengajuan,
    ADD COLUMN tanggal_diserahkan DATETIME NULL AFTER tanggal_persetujuan,
    ADD COLUMN catatan TEXT NULL AFTER tanggal_diserahkan,
    ADD COLUMN alasan_penolakan TEXT NULL AFTER catatan,
    ADD COLUMN created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    ADD COLUMN updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    ADD KEY idx_peminjaman_status (status_peminjaman, tanggal_jatuh_tempo);

UPDATE peminjaman
   SET kode_peminjaman = CONCAT('PJM-', LPAD(id_peminjaman, 6, '0'))
 WHERE kode_peminjaman IS NULL;

ALTER TABLE peminjaman
    MODIFY kode_peminjaman VARCHAR(24) NOT NULL,
    ADD UNIQUE KEY uk_peminjaman_kode (kode_peminjaman);

-- ---------------------------------------------------------------------
-- 5. DETAIL PEMINJAMAN
-- ---------------------------------------------------------------------
ALTER TABLE detail_peminjaman
    MODIFY status_detail ENUM('MENUNGGU','DIPINJAM','SEBAGIAN_DIKEMBALIKAN','DIKEMBALIKAN','HILANG')
        NOT NULL DEFAULT 'MENUNGGU',
    ADD UNIQUE KEY uk_detail_pinjam_buku (id_peminjaman, id_buku),
    ADD CONSTRAINT chk_detail_jumlah_pinjam CHECK (jumlah_pinjam > 0),
    ADD CONSTRAINT chk_detail_jumlah_kembali CHECK (jumlah_kembali >= 0 AND jumlah_kembali <= jumlah_pinjam);

-- ---------------------------------------------------------------------
-- 6. PENGEMBALIAN
-- ---------------------------------------------------------------------
ALTER TABLE pengembalian
    MODIFY id_petugas INT NULL,
    MODIFY status_pembayaran_denda ENUM('TIDAK_ADA','BELUM_DIBAYAR','LUNAS')
        NOT NULL DEFAULT 'TIDAK_ADA',
    ADD COLUMN kode_pengembalian VARCHAR(24) NULL AFTER id_pengembalian,
    ADD COLUMN status_pengembalian ENUM(
        'MENUNGGU_KONFIRMASI','DITERIMA','SEBAGIAN_DIKEMBALIKAN','SELESAI','DITOLAK'
    ) NOT NULL DEFAULT 'MENUNGGU_KONFIRMASI' AFTER id_petugas,
    ADD COLUMN tanggal_pengajuan DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP AFTER tanggal_kembali,
    ADD COLUMN tanggal_konfirmasi DATETIME NULL AFTER tanggal_pengajuan,
    ADD COLUMN catatan TEXT NULL AFTER status_pembayaran_denda,
    ADD COLUMN created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    ADD COLUMN updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    ADD KEY idx_pengembalian_status (status_pengembalian);

UPDATE pengembalian
   SET kode_pengembalian = CONCAT('PGB-', LPAD(id_pengembalian, 6, '0'))
 WHERE kode_pengembalian IS NULL;

ALTER TABLE pengembalian
    MODIFY kode_pengembalian VARCHAR(24) NOT NULL,
    ADD UNIQUE KEY uk_pengembalian_kode (kode_pengembalian);

-- ---------------------------------------------------------------------
-- 7. DETAIL PENGEMBALIAN (BARU)
--    Mencatat jumlah per buku: diajukan mahasiswa vs diterima petugas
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
    CONSTRAINT fk_dpengembalian_pengembalian
        FOREIGN KEY (id_pengembalian) REFERENCES pengembalian (id_pengembalian)
        ON DELETE CASCADE ON UPDATE RESTRICT,
    CONSTRAINT fk_dpengembalian_detail
        FOREIGN KEY (id_detail_peminjaman) REFERENCES detail_peminjaman (id_detail)
        ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT chk_dpengembalian_diajukan CHECK (jumlah_diajukan > 0),
    CONSTRAINT chk_dpengembalian_diterima CHECK (jumlah_diterima >= 0 AND jumlah_diterima <= jumlah_diajukan)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- ---------------------------------------------------------------------
-- 8. PENGATURAN (BARU)
-- ---------------------------------------------------------------------
CREATE TABLE pengaturan (
    id_pengaturan    INT NOT NULL AUTO_INCREMENT,
    nama_pengaturan  VARCHAR(60) NOT NULL,
    nilai            TEXT NOT NULL,
    keterangan       VARCHAR(255) NULL,
    updated_at       TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id_pengaturan),
    UNIQUE KEY uk_pengaturan_nama (nama_pengaturan)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

INSERT INTO pengaturan (nama_pengaturan, nilai, keterangan) VALUES
('nama_perpustakaan', 'Pustaka Kampus',                'Nama perpustakaan'),
('universitas',       'Universitas Budi Luhur',        'Nama universitas induk'),
('alamat',            'Jl. Ciledug Raya, Petukangan Utara, Jakarta Selatan 12260', 'Alamat perpustakaan'),
('telepon',           '(021) 5853753',                 'Nomor telepon'),
('email',             'perpustakaan@budiluhur.ac.id',  'Email perpustakaan'),
('jam_buka',          '08:00',                         'Jam buka layanan'),
('jam_tutup',         '20:00',                         'Jam tutup layanan'),
('hari_libur',        'Sabtu, Minggu & Hari Libur Nasional', 'Hari libur'),
('lama_pinjam_hari',  '7',                             'Lama peminjaman (hari)'),
('maks_pinjam_buku',  '3',                             'Maksimal buku per peminjaman'),
('denda_per_hari',    '1000',                          'Denda keterlambatan per hari (Rupiah)'),
('denda_maksimal',    '50000',                         'Batas maksimal denda (Rupiah)')
ON DUPLICATE KEY UPDATE keterangan = VALUES(keterangan);

-- ---------------------------------------------------------------------
-- 9. LOG AKTIVITAS (BARU)
-- ---------------------------------------------------------------------
CREATE TABLE log_aktivitas (
    id_log      BIGINT NOT NULL AUTO_INCREMENT,
    aktor_tipe  ENUM('PETUGAS','ANGGOTA','SISTEM') NOT NULL,
    id_aktor    INT NULL,
    aksi        VARCHAR(60) NOT NULL,
    entitas     VARCHAR(40) NULL,
    id_entitas  INT NULL,
    deskripsi   VARCHAR(255) NOT NULL,
    ip_address  VARCHAR(45) NULL,
    created_at  TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id_log),
    KEY idx_log_created (created_at),
    KEY idx_log_aktor (aktor_tipe, id_aktor)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- ---------------------------------------------------------------------
-- SELESAI. Verifikasi dilakukan setelah eksekusi.
-- ---------------------------------------------------------------------
