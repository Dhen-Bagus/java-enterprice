package id.ac.budiluhur.pustaka.service;

import id.ac.budiluhur.pustaka.dao.BukuDao;
import id.ac.budiluhur.pustaka.dao.KategoriDao;
import id.ac.budiluhur.pustaka.model.Buku;
import id.ac.budiluhur.pustaka.util.AppException;
import id.ac.budiluhur.pustaka.util.Db;
import id.ac.budiluhur.pustaka.util.ValidationUtil;

import java.util.List;

public class BukuService {

    private final BukuDao dao = new BukuDao();
    private final KategoriDao kategoriDao = new KategoriDao();
    private final LogService logService = new LogService();

    public List<Buku> cari(String q, Integer idKategori, int page, int perPage) {
        int offset = Math.max(0, (page - 1) * perPage);
        return Db.withConnection(c -> dao.search(c, q, idKategori, offset, perPage));
    }

    public long hitung(String q, Integer idKategori) {
        return Db.withConnection(c -> dao.count(c, q, idKategori));
    }

    public Buku find(int id) {
        return Db.withConnection(c -> dao.findById(c, id));
    }

    public List<Buku> populer(int limit) {
        return Db.withConnection(c -> dao.popular(c, limit));
    }

    public List<Buku> terbaru(int limit) {
        return Db.withConnection(c -> dao.terbaru(c, limit));
    }

    public long totalJudul() {
        return Db.withConnection(dao::countAll);
    }

    public long totalStok() {
        return Db.withConnection(dao::totalStok);
    }

    public long totalTersedia() {
        return Db.withConnection(dao::totalTersedia);
    }

    public Buku simpan(Integer id, int idKategori, String kode, String judul, String penulis,
                       String penerbit, Integer tahun, String isbn, String rak, int stokTotal) {
        kode = ValidationUtil.trim(kode);
        judul = ValidationUtil.trim(judul);
        if (idKategori <= 0) {
            throw new AppException("Kategori wajib dipilih.");
        }
        if (ValidationUtil.isBlank(kode) || !ValidationUtil.isKodeBuku(kode)) {
            throw new AppException("Kode buku wajib diisi (huruf/angka, maksimal 30 karakter).");
        }
        if (ValidationUtil.isBlank(judul) || judul.length() < 2 || judul.length() > 150) {
            throw new AppException("Judul buku wajib diisi (2-150 karakter).");
        }
        if (tahun != null && (tahun < 1000 || tahun > 2100)) {
            throw new AppException("Tahun terbit tidak valid.");
        }
        if (stokTotal < 0) {
            throw new AppException("Stok tidak boleh negatif.");
        }
        final int stokFinal = stokTotal;
        final String kodeFinal = kode;
        final String judulFinal = judul;
        final String penulisFinal = ValidationUtil.nullIfBlank(penulis);
        final String penerbitFinal = ValidationUtil.nullIfBlank(penerbit);
        final String isbnFinal = ValidationUtil.nullIfBlank(isbn);
        final String rakFinal = ValidationUtil.nullIfBlank(rak);

        return Db.tx(c -> {
            if (kategoriDao.findById(c, idKategori) == null) {
                throw new AppException("Kategori tidak ditemukan.");
            }
            if (dao.existsKode(c, kodeFinal, id)) {
                throw new AppException("Kode buku sudah digunakan.");
            }
            Buku b = new Buku();
            b.setIdKategori(idKategori);
            b.setKodeBuku(kodeFinal);
            b.setJudulBuku(judulFinal);
            b.setPenulis(penulisFinal);
            b.setPenerbit(penerbitFinal);
            b.setTahunTerbit(tahun);
            b.setIsbn(isbnFinal);
            b.setLokasiRak(rakFinal);

            if (id == null) {
                b.setStokTotal(stokFinal);
                b.setStokTersedia(stokFinal);
                int newId = dao.insert(c, b);
                b.setIdBuku(newId);
                logService.record(c, "PETUGAS", null, "TAMBAH_BUKU", "buku", newId,
                        "Menambahkan buku " + judulFinal, null);
            } else {
                Buku lama = dao.findById(c, id);
                if (lama == null) {
                    throw new AppException("Buku tidak ditemukan.");
                }
                int dipinjam = lama.getStokDipinjam();
                if (stokFinal < dipinjam) {
                    throw new AppException("Stok total tidak boleh lebih kecil dari jumlah buku yang sedang dipinjam ("
                            + dipinjam + ").");
                }
                b.setIdBuku(id);
                b.setStokTotal(stokFinal);
                b.setStokTersedia(stokFinal - dipinjam);
                dao.update(c, b);
                logService.record(c, "PETUGAS", null, "UBAH_BUKU", "buku", id,
                        "Mengubah data buku " + judulFinal, null);
            }
            return b;
        });
    }

    public void hapus(int id) {
        Db.tx(c -> {
            Buku b = dao.findById(c, id);
            if (b == null) {
                throw new AppException("Buku tidak ditemukan.");
            }
            long dipakai = Db.count(c, "SELECT COUNT(*) FROM detail_peminjaman WHERE id_buku = ?", id);
            if (dipakai > 0) {
                throw new AppException("Buku tidak dapat dihapus karena sudah memiliki riwayat peminjaman. "
                        + "Nonaktifkan dengan mengubah stok menjadi 0 bila sudah tidak digunakan.");
            }
            dao.delete(c, id);
            logService.record(c, "PETUGAS", null, "HAPUS_BUKU", "buku", id,
                    "Menghapus buku " + b.getJudulBuku(), null);
            return null;
        });
    }
}
