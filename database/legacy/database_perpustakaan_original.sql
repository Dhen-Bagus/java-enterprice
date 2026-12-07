CREATE DATABASE perpustakaan_kampus;
USE perpustakaan_kampus;

CREATE TABLE kategori (
    id_kategori INT AUTO_INCREMENT PRIMARY KEY,
    nama_kategori VARCHAR(100) NOT NULL,
    keterangan TEXT
);
CREATE TABLE anggota (
    id_anggota INT AUTO_INCREMENT PRIMARY KEY,
    nomor_identitas VARCHAR(20) NOT NULL UNIQUE,
    nama_anggota VARCHAR(100) NOT NULL,
    jenis_anggota VARCHAR(20) NOT NULL,
    program_studi VARCHAR(100),
    fakultas VARCHAR(100),
    email_kampus VARCHAR(100),
    no_telepon VARCHAR(15),
    tanggal_daftar DATE NOT NULL,
    status_anggota VARCHAR(20) NOT NULL
);

CREATE TABLE petugas (
    id_petugas INT AUTO_INCREMENT PRIMARY KEY,
    nama_petugas VARCHAR(100) NOT NULL,
    email_petugas VARCHAR(100),
    username VARCHAR(50) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    status_petugas VARCHAR(20) NOT NULL
);

CREATE TABLE buku (
    id_buku INT AUTO_INCREMENT PRIMARY KEY,
    id_kategori INT NOT NULL,
    kode_buku VARCHAR(30) NOT NULL UNIQUE,
    judul_buku VARCHAR(150) NOT NULL,
    penulis VARCHAR(100),
    penerbit VARCHAR(100),
    tahun_terbit YEAR,
    isbn VARCHAR(20),
    lokasi_rak VARCHAR(50),
    stok_total INT NOT NULL DEFAULT 0,
    stok_tersedia INT NOT NULL DEFAULT 0,

    FOREIGN KEY (id_kategori)
    REFERENCES kategori(id_kategori)
);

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

CREATE TABLE peminjaman (
    id_peminjaman INT AUTO_INCREMENT PRIMARY KEY,
    id_anggota INT NOT NULL,
    id_petugas INT NOT NULL,
    tanggal_pinjam DATE NOT NULL,
    tanggal_jatuh_tempo DATE NOT NULL,
    status_peminjaman VARCHAR(30) NOT NULL,

    FOREIGN KEY (id_anggota)
    REFERENCES anggota(id_anggota),

    FOREIGN KEY (id_petugas)
    REFERENCES petugas(id_petugas)
);

CREATE TABLE detail_peminjaman (
    id_detail INT AUTO_INCREMENT PRIMARY KEY,
    id_peminjaman INT NOT NULL,
    id_buku INT NOT NULL,
    jumlah_pinjam INT NOT NULL,
    jumlah_kembali INT NOT NULL DEFAULT 0,
    status_detail VARCHAR(30) NOT NULL,

    FOREIGN KEY (id_peminjaman)
    REFERENCES peminjaman(id_peminjaman),

    FOREIGN KEY (id_buku)
    REFERENCES buku(id_buku)
);

CREATE TABLE pengembalian (
    id_pengembalian INT AUTO_INCREMENT PRIMARY KEY,
    id_peminjaman INT NOT NULL,
    id_petugas INT NOT NULL,
    tanggal_kembali DATE NOT NULL,
    keterlambatan_hari INT NOT NULL DEFAULT 0,
    denda DECIMAL(10,2) NOT NULL DEFAULT 0,
    status_pembayaran_denda VARCHAR(20) NOT NULL,

    FOREIGN KEY (id_peminjaman)
    REFERENCES peminjaman(id_peminjaman),

    FOREIGN KEY (id_petugas)
    REFERENCES petugas(id_petugas)
);pengembalian

USE perpustakaan_kampus;
SHOW TABLES;
SELECT * FROM buku;
SELECT * FROM kategori;