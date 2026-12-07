package id.ac.budiluhur.pustaka.service;

import id.ac.budiluhur.pustaka.dao.KategoriDao;
import id.ac.budiluhur.pustaka.model.Kategori;
import id.ac.budiluhur.pustaka.util.AppException;
import id.ac.budiluhur.pustaka.util.Db;
import id.ac.budiluhur.pustaka.util.ValidationUtil;

import java.util.List;

public class KategoriService {

    private final KategoriDao dao = new KategoriDao();

    public List<Kategori> semua() {
        return Db.withConnection(dao::listAll);
    }

    public Kategori find(int id) {
        return Db.withConnection(c -> dao.findById(c, id));
    }

    public void simpan(Integer id, String nama, String keterangan) {
        nama = ValidationUtil.trim(nama);
        if (ValidationUtil.isBlank(nama) || nama.length() < 2 || nama.length() > 100) {
            throw new AppException("Nama kategori wajib diisi (2-100 karakter).");
        }
        final String namaFinal = nama;
        final String ketFinal = ValidationUtil.nullIfBlank(keterangan);
        Db.tx(c -> {
            if (dao.existsNama(c, namaFinal, id)) {
                throw new AppException("Nama kategori sudah ada.");
            }
            if (id == null) {
                dao.insert(c, namaFinal, ketFinal);
            } else {
                if (dao.findById(c, id) == null) {
                    throw new AppException("Kategori tidak ditemukan.");
                }
                dao.update(c, id, namaFinal, ketFinal);
            }
            return null;
        });
    }

    public void hapus(int id) {
        Db.tx(c -> {
            if (dao.findById(c, id) == null) {
                throw new AppException("Kategori tidak ditemukan.");
            }
            if (dao.countBooks(c, id) > 0) {
                throw new AppException("Kategori tidak dapat dihapus karena masih memiliki buku.");
            }
            dao.delete(c, id);
            return null;
        });
    }

    public long total() {
        return Db.withConnection(dao::countAll);
    }
}
