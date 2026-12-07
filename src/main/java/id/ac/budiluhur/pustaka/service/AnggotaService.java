package id.ac.budiluhur.pustaka.service;

import id.ac.budiluhur.pustaka.dao.AnggotaDao;
import id.ac.budiluhur.pustaka.dao.PeminjamanDao;
import id.ac.budiluhur.pustaka.model.Anggota;
import id.ac.budiluhur.pustaka.model.Peminjaman;
import id.ac.budiluhur.pustaka.util.AppException;
import id.ac.budiluhur.pustaka.util.Db;
import id.ac.budiluhur.pustaka.util.ValidationUtil;

import java.util.List;

public class AnggotaService {

    private final AnggotaDao dao = new AnggotaDao();
    private final PeminjamanDao peminjamanDao = new PeminjamanDao();

    public List<Anggota> cari(String q, String jenis, int page, int perPage) {
        int offset = Math.max(0, (page - 1) * perPage);
        return Db.withConnection(c -> dao.search(c, q, jenis, offset, perPage));
    }

    public long hitung(String q, String jenis) {
        return Db.withConnection(c -> dao.count(c, q, jenis));
    }

    public Anggota find(int id) {
        return Db.withConnection(c -> dao.findById(c, id));
    }

    public List<Peminjaman> riwayat(int idAnggota) {
        return Db.withConnection(c -> peminjamanDao.list(c, null, null, idAnggota, 0, 100));
    }

    public void updateByAdmin(int id, String nim, String nama, String jenis, String universitas,
                              String prodi, String fakultas, String email, String telepon, String status) {
        nim = ValidationUtil.trim(nim);
        nama = ValidationUtil.trim(nama);
        if (ValidationUtil.isBlank(nim) || !ValidationUtil.isNim(nim)) {
            throw new AppException("NIM tidak valid.");
        }
        if (ValidationUtil.isBlank(nama) || nama.length() < 3) {
            throw new AppException("Nama anggota wajib diisi.");
        }
        if (!"INTERNAL".equals(jenis) && !"EKSTERNAL".equals(jenis)) {
            throw new AppException("Jenis anggota tidak valid.");
        }
        if ("INTERNAL".equals(jenis)) {
            universitas = "Universitas Budi Luhur";
        } else {
            universitas = ValidationUtil.trim(universitas);
            if (ValidationUtil.isBlank(universitas)) {
                throw new AppException("Universitas wajib diisi untuk mahasiswa eksternal.");
            }
        }
        if (!List.of("AKTIF", "NONAKTIF", "DIBLOKIR").contains(status)) {
            throw new AppException("Status anggota tidak valid.");
        }
        if (!ValidationUtil.isBlank(email) && !ValidationUtil.isEmail(email)) {
            throw new AppException("Format email tidak valid.");
        }
        if (!ValidationUtil.isBlank(telepon) && !ValidationUtil.isNomorTelepon(telepon)) {
            throw new AppException("Format nomor telepon tidak valid.");
        }

        final String nimFinal = nim;
        final String namaFinal = nama;
        final String universitasFinal = universitas.trim();
        final String prodiFinal = ValidationUtil.nullIfBlank(prodi);
        final String fakultasFinal = ValidationUtil.nullIfBlank(fakultas);
        final String emailFinal = ValidationUtil.nullIfBlank(email);
        final String teleponFinal = ValidationUtil.nullIfBlank(telepon);

        Db.tx(c -> {
            Anggota a = dao.findById(c, id);
            if (a == null) {
                throw new AppException("Anggota tidak ditemukan.");
            }
            if (dao.existsNim(c, nimFinal, id)) {
                throw new AppException("NIM sudah digunakan anggota lain.");
            }
            a.setNim(nimFinal);
            a.setNamaAnggota(namaFinal);
            a.setJenisAnggota(jenis);
            a.setUniversitas(universitasFinal);
            a.setProgramStudi(prodiFinal);
            a.setFakultas(fakultasFinal);
            a.setEmail(emailFinal);
            a.setNoTelepon(teleponFinal);
            a.setStatusAnggota(status);
            dao.updateByAdmin(c, a);
            return null;
        });
    }

    public void ubahStatus(int id, String status) {
        if (!List.of("AKTIF", "NONAKTIF", "DIBLOKIR").contains(status)) {
            throw new AppException("Status anggota tidak valid.");
        }
        Db.tx(c -> {
            if (dao.findById(c, id) == null) {
                throw new AppException("Anggota tidak ditemukan.");
            }
            dao.updateStatus(c, id, status);
            return null;
        });
    }

    public void updateProfil(int id, String nama, String email, String telepon,
                             String prodi, String fakultas) {
        nama = ValidationUtil.trim(nama);
        if (ValidationUtil.isBlank(nama) || nama.length() < 3) {
            throw new AppException("Nama wajib diisi.");
        }
        if (!ValidationUtil.isBlank(email) && !ValidationUtil.isEmail(email)) {
            throw new AppException("Format email tidak valid.");
        }
        if (!ValidationUtil.isBlank(telepon) && !ValidationUtil.isNomorTelepon(telepon)) {
            throw new AppException("Format nomor telepon tidak valid.");
        }
        final String namaFinal = nama;
        final String emailFinal = ValidationUtil.nullIfBlank(email);
        final String teleponFinal = ValidationUtil.nullIfBlank(telepon);
        final String prodiFinal = ValidationUtil.nullIfBlank(prodi);
        final String fakultasFinal = ValidationUtil.nullIfBlank(fakultas);
        Db.tx(c -> {
            if (dao.findById(c, id) == null) {
                throw new AppException("Anggota tidak ditemukan.");
            }
            dao.updateProfile(c, id, namaFinal, emailFinal, teleponFinal, prodiFinal, fakultasFinal);
            return null;
        });
    }

    public long total() {
        return Db.withConnection(dao::countAll);
    }

    public long totalInternal() {
        return Db.withConnection(c -> dao.countByJenis(c, "INTERNAL"));
    }

    public long totalEksternal() {
        return Db.withConnection(c -> dao.countByJenis(c, "EKSTERNAL"));
    }
}
