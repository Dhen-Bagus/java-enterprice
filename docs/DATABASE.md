# Struktur Database PUSTAKA KAMPUS

Database: **perpustakaan_kampus** · MySQL 8.0 · InnoDB · `utf8mb4_0900_ai_ci`

---

## 1. Daftar Tabel

| # | Tabel | Fungsi |
|---|---|---|
| 1 | `kategori` | Kategori koleksi |
| 2 | `anggota` | Mahasiswa internal & eksternal |
| 3 | `petugas` | Petugas dan administrator |
| 4 | `buku` | Koleksi buku + stok |
| 5 | `peminjaman` | Header transaksi peminjaman |
| 6 | `detail_peminjaman` | Rincian buku per peminjaman |
| 7 | `pengembalian` | Header pengajuan pengembalian |
| 8 | `detail_pengembalian` | Rincian jumlah per buku yang dikembalikan |
| 9 | `pengaturan` | Konfigurasi aplikasi (key-value) |
| 10 | `log_aktivitas` | Audit trail aktivitas |

---

## 2. Relasi

```
kategori 1 ─── N buku 1 ─── N detail_peminjaman N ─── 1 peminjaman
anggota  1 ─── N peminjaman
petugas  1 ─── N peminjaman (nullable, pengesah)
peminjaman 1 ─── N pengembalian
pengembalian 1 ─── N detail_pengembalian
detail_peminjaman 1 ─── N detail_pengembalian
```

Seluruh foreign key memakai `ON DELETE RESTRICT` (kecuali
`detail_pengembalian → pengembalian` memakai `CASCADE`) sehingga riwayat
transaksi tidak dapat terhapus diam-diam.

---

## 3. Kamus Kolom Penting

### `anggota`
| Kolom | Tipe | Catatan |
|---|---|---|
| `id_anggota` | INT PK AI | — |
| `nim` | VARCHAR(20) UNIQUE | **Login mahasiswa** |
| `nama_anggota` | VARCHAR(100) | — |
| `universitas` | VARCHAR(150) | Internal: `Universitas Budi Luhur` |
| `jenis_anggota` | ENUM(`INTERNAL`,`EKSTERNAL`) | Menentukan hak pinjam |
| `password_hash` | VARCHAR(255) | BCrypt |
| `status_anggota` | ENUM(`AKTIF`,`NONAKTIF`,`DIBLOKIR`) | — |
| `tanggal_daftar` | DATE | — |
| `last_login_at` | DATETIME | — |

### `petugas`
| Kolom | Tipe | Catatan |
|---|---|---|
| `id_petugas` | INT PK AI | **Login staff**, maks. 10 digit |
| `role_petugas` | ENUM(`ADMIN`,`PETUGAS`) | ADMIN = akses penuh |
| `must_change_password` | TINYINT(1) | Wajib ganti password |
| `status_petugas` | ENUM(`AKTIF`,`NONAKTIF`) | — |

### `buku`
| Kolom | Tipe | Catatan |
|---|---|---|
| `stok_total` | INT | Total eksemplar |
| `stok_tersedia` | INT | `0 ≤ tersedia ≤ total` (CHECK) |
| `kode_buku` | VARCHAR(30) UNIQUE | — |

`stok_dipinjam` = `stok_total - stok_tersedia` (dihitung, bukan kolom).

### `peminjaman`
| Kolom | Tipe | Catatan |
|---|---|---|
| `kode_peminjaman` | VARCHAR(24) UNIQUE | `PJM-YYYYMMDD-XXXXXX` |
| `id_petugas` | INT NULL | Diisi saat disetujui |
| `status_peminjaman` | ENUM 7 nilai | Lihat §4 |
| `tanggal_pengajuan` | DATETIME | — |
| `tanggal_persetujuan` | DATETIME | — |
| `tanggal_diserahkan` | DATETIME | — |
| `alasan_penolakan` | TEXT | — |

### `pengembalian`
| Kolom | Tipe | Catatan |
|---|---|---|
| `kode_pengembalian` | VARCHAR(24) UNIQUE | `PGB-YYYYMMDD-XXXXXX` |
| `status_pengembalian` | ENUM 5 nilai | Lihat §4 |
| `id_petugas` | INT NULL | Pengonfirmasi |
| `keterlambatan_hari` | INT | Dihitung saat konfirmasi |
| `denda` | DECIMAL(10,2) | — |
| `status_pembayaran_denda` | ENUM | `TIDAK_ADA`, `BELUM_DIBAYAR`, `LUNAS` |

### `detail_pengembalian`
| Kolom | Catatan |
|---|---|
| `id_detail_peminjaman` | FK ke rincian pinjaman |
| `jumlah_diajukan` | Diisi mahasiswa |
| `jumlah_diterima` | Diisi petugas saat konfirmasi |
| `kondisi` | `BAIK`, `RUSAK_RINGAN`, `RUSAK_BERAT`, `HILANG` |

`UNIQUE (id_pengembalian, id_detail_peminjaman)` mencegah duplikasi baris.

### `pengaturan` (seed)

| Key | Nilai awal |
|---|---|
| `lama_pinjam_hari` | 7 |
| `maks_pinjam_buku` | 3 |
| `denda_per_hari` | 1000 |
| `denda_maksimal` | 50000 |
| `jam_buka` / `jam_tutup` | 08:00 / 20:00 |
| `nama_perpustakaan` | Pustaka Kampus |

---

## 4. Enum Status

### `status_peminjaman`
| Nilai | Arti |
|---|---|
| `MENUNGGU_PERSETUJUAN` | Mahasiswa baru mengajukan |
| `DISETUJUI` | Disetujui, buku belum diserahkan |
| `DIPINJAM` | Buku sudah diserahkan, stok berkurang |
| `SEBAGIAN_DIKEMBALIKAN` | Sebagian buku sudah kembali |
| `SELESAI` | Seluruh buku kembali |
| `DITOLAK` | Pengajuan ditolak |
| `TERLAMBAT` | Melewati jatuh tempo, masih ada sisa |

### `status_pengembalian`
| Nilai | Arti |
|---|---|
| `MENUNGGU_KONFIRMASI` | Diajukan mahasiswa, stok belum berubah |
| `DITERIMA` | Diterima penuh, pinjaman masih punya sisa lain |
| `SEBAGIAN_DIKEMBALIKAN` | Diterima kurang dari yang diajukan |
| `SELESAI` | Pengembalian ini menuntaskan pinjaman |
| `DITOLAK` | Ditolak, stok tidak berubah |

### `status_detail`
`MENUNGGU` → `DIPINJAM` → `SEBAGIAN_DIKEMBALIKAN` → `DIKEMBALIKAN`; `HILANG`.

---

## 5. Aturan Stok

1. Pengajuan peminjaman: **tidak** mengubah stok.
2. Persetujuan: stok divalidasi (termasuk komitmen yang belum diserahkan), **tidak** diubah.
3. Penyerahan buku: `stok_tersedia -= jumlah` dengan syarat stok cukup.
4. Pengajuan pengembalian: **tidak** mengubah stok.
5. Konfirmasi pengembalian: `stok_tersedia += jumlah_diterima` (sekali saja).
6. Penolakan pengembalian: **tidak** mengubah stok.
7. `jumlah_kembali` tidak dapat melebihi `jumlah_pinjam` (CHECK + WHERE).
8. Stok tidak dapat negatif atau melebihi `stok_total` (CHECK + WHERE).

Transaksi memakai `SELECT ... FOR UPDATE` pada baris peminjaman, pengembalian,
detail, dan buku untuk mencegah race condition.

---

## 6. Migrasi & Backup

### Backup
```bat
"C:\Program Files\MySQL\MySQL Server 8.0\bin\mysqldump.exe" ^
  -h 127.0.0.1 -P 3307 -u root ^
  --databases perpustakaan_kampus --routines --triggers ^
  --result-file="backup.sql"
```

Backup sebelum revisi tersedia di
`database/backup/perpustakaan_kampus_before_revision_20261207_222106.sql`
dan telah diuji restore ke database sementara.

### Restore
```bat
"C:\Program Files\MySQL\MySQL Server 8.0\bin\mysql.exe" -h 127.0.0.1 -P 3307 -u root < backup.sql
```

### Migrasi
`database/migration/V2__revisi_database.sql` — aman untuk database lama:
- Menambah kolom sebelum menjadikannya `NOT NULL`.
- Mempertahankan data buku/kategori.
- Tidak menghapus tabel.

---

## 7. Catatan Performa

Index yang tersedia:
- `anggota(nim)` unik, `anggota(universitas)`, `anggota(jenis_anggota)`
- `buku(kode_buku)` unik, `buku(judul_buku)`, `buku(id_kategori)`
- `peminjaman(status_peminjaman, tanggal_jatuh_tempo)`
- `pengembalian(status_pengembalian)`
- `detail_pengembalian(id_detail_peminjaman)`
- `log_aktivitas(created_at)`

Query laporan mematuhi `ONLY_FULL_GROUP_BY` (MySQL 8 default).
