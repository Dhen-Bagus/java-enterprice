package id.ac.budiluhur.pustaka.service;

import id.ac.budiluhur.pustaka.dao.AnggotaDao;
import id.ac.budiluhur.pustaka.dao.BukuDao;
import id.ac.budiluhur.pustaka.dao.PeminjamanDao;
import id.ac.budiluhur.pustaka.model.Anggota;
import id.ac.budiluhur.pustaka.model.Buku;
import id.ac.budiluhur.pustaka.model.DetailPeminjaman;
import id.ac.budiluhur.pustaka.model.Peminjaman;
import id.ac.budiluhur.pustaka.model.SessionUser;
import id.ac.budiluhur.pustaka.util.AppException;
import id.ac.budiluhur.pustaka.util.Db;
import id.ac.budiluhur.pustaka.util.KodeGenerator;

import java.time.LocalDate;
import java.util.List;

public class PeminjamanService {

    private final PeminjamanDao dao = new PeminjamanDao();
    private final BukuDao bukuDao = new BukuDao();
    private final AnggotaDao anggotaDao = new AnggotaDao();
    private final PengaturanService pengaturan = new PengaturanService();
    private final LogService log = new LogService();

    public List<Peminjaman> cari(String status, String q, int page, int perPage) {
        int offset = Math.max(0, (page - 1) * perPage);
        return Db.withConnection(c -> dao.list(c, status, q, null, offset, perPage));
    }

    public long hitung(String status, String q) {
        return Db.withConnection(c -> dao.count(c, status, q, null));
    }

    public List<Peminjaman> milik(int idAnggota, String status, int page, int perPage) {
        int offset = Math.max(0, (page - 1) * perPage);
        return Db.withConnection(c -> dao.list(c, status, null, idAnggota, offset, perPage));
    }

    public long hitungMilik(int idAnggota, String status) {
        return Db.withConnection(c -> dao.count(c, status, null, idAnggota));
    }

    public Peminjaman find(int id) {
        return Db.withConnection(c -> dao.findById(c, id));
    }

    public Peminjaman findMilik(int id, int idAnggota) {
        Peminjaman p = find(id);
        if (p == null || p.getIdAnggota() != idAnggota) {
            throw new AppException("Data peminjaman tidak ditemukan.");
        }
        return p;
    }

    public void refreshTerlambat() {
        Db.tx(c -> {
            dao.refreshTerlambat(c);
            return null;
        });
    }

    /**
     * Mahasiswa internal mengajukan peminjaman.
     * Stok belum berkurang pada tahap ini.
     */
    public String ajukan(SessionUser user, int idBuku, int jumlah, String catatan, String ip) {
        if (user == null || !user.isMahasiswa()) {
            throw new AppException("Anda harus masuk sebagai mahasiswa.");
        }
        if (!user.isInternal()) {
            throw new AppException("Mahasiswa universitas lain hanya dapat membaca buku di perpustakaan.");
        }
        if (jumlah < 1) {
            throw new AppException("Jumlah buku minimal 1.");
        }
        int maks = pengaturan.getInt("maks_pinjam_buku", 3);
        int lama = pengaturan.getInt("lama_pinjam_hari", 7);
        if (jumlah > maks) {
            throw new AppException("Maksimal " + maks + " buku per pengajuan.");
        }

        return Db.tx(c -> {
            Anggota a = anggotaDao.findById(c, user.getId());
            if (a == null || !a.isAktif()) {
                throw new AppException("Akun Anda tidak aktif.");
            }
            if (!a.isInternal()) {
                throw new AppException("Mahasiswa universitas lain tidak berhak meminjam buku.");
            }
            Buku b = bukuDao.findById(c, idBuku);
            if (b == null) {
                throw new AppException("Buku tidak ditemukan.");
            }
            if (b.getStokTersedia() <= 0) {
                throw new AppException("Stok buku ini sedang habis.");
            }

            long sisaPinjaman = Db.count(c,
                    "SELECT COALESCE(SUM(d.jumlah_pinjam - d.jumlah_kembali),0) "
                    + "FROM detail_peminjaman d JOIN peminjaman p ON p.id_peminjaman = d.id_peminjaman "
                    + "WHERE p.id_anggota = ? AND p.status_peminjaman IN "
                    + "('DISETUJUI','DIPINJAM','TERLAMBAT','SEBAGIAN_DIKEMBALIKAN')", a.getIdAnggota());
            if (sisaPinjaman + jumlah > maks) {
                throw new AppException("Batas maksimal " + maks + " buku. Anda masih meminjam "
                        + sisaPinjaman + " buku.");
            }

            long duplikat = Db.count(c,
                    "SELECT COUNT(*) FROM detail_peminjaman d "
                    + "JOIN peminjaman p ON p.id_peminjaman = d.id_peminjaman "
                    + "WHERE p.id_anggota = ? AND d.id_buku = ? AND d.jumlah_kembali < d.jumlah_pinjam "
                    + "AND p.status_peminjaman IN ('MENUNGGU_PERSETUJUAN','DISETUJUI','DIPINJAM','TERLAMBAT','SEBAGIAN_DIKEMBALIKAN')",
                    a.getIdAnggota(), idBuku);
            if (duplikat > 0) {
                throw new AppException("Buku ini sudah ada dalam peminjaman aktif Anda.");
            }

            long komitmen = Db.count(c,
                    "SELECT COALESCE(SUM(d.jumlah_pinjam),0) FROM detail_peminjaman d "
                    + "JOIN peminjaman p ON p.id_peminjaman = d.id_peminjaman "
                    + "WHERE d.id_buku = ? AND p.status_peminjaman = 'DISETUJUI'", idBuku);
            long tersediaEfektif = b.getStokTersedia() - komitmen;
            if (jumlah > tersediaEfektif) {
                throw new AppException("Stok tersedia tidak mencukupi (tersedia " + Math.max(0, tersediaEfektif)
                        + " buku).");
            }

            Peminjaman p = new Peminjaman();
            p.setKodePeminjaman(KodeGenerator.generate("PJM"));
            p.setIdAnggota(a.getIdAnggota());
            p.setIdPetugas(null);
            p.setTanggalPinjam(LocalDate.now());
            p.setTanggalJatuhTempo(LocalDate.now().plusDays(lama));
            p.setStatusPeminjaman("MENUNGGU_PERSETUJUAN");
            p.setCatatan(catatan);
            int id = dao.insert(c, p);
            dao.insertDetail(c, id, idBuku, jumlah);
            log.record(c, "ANGGOTA", a.getIdAnggota(), "AJUKAN_PEMINJAMAN", "peminjaman", id,
                    "Mengajukan peminjaman " + jumlah + " buku: " + b.getJudulBuku(), ip);
            return p.getKodePeminjaman();
        });
    }

    public void setujui(int idPeminjaman, SessionUser petugas, String ip) {
        if (petugas == null || !petugas.isPetugas()) {
            throw new AppException("Hanya petugas yang dapat menyetujui peminjaman.");
        }
        Db.tx(c -> {
            String status = dao.lockStatus(c, idPeminjaman);
            if (status == null) {
                throw new AppException("Peminjaman tidak ditemukan.");
            }
            if (!"MENUNGGU_PERSETUJUAN".equals(status)) {
                throw new AppException("Peminjaman tidak dalam status menunggu persetujuan.");
            }
            List<DetailPeminjaman> details = dao.findDetails(c, idPeminjaman);
            if (details.isEmpty()) {
                throw new AppException("Peminjaman tidak memiliki detail buku.");
            }
            for (DetailPeminjaman d : details) {
                Buku b = bukuDao.findById(c, d.getIdBuku());
                if (b == null) {
                    throw new AppException("Buku pada detail tidak ditemukan.");
                }
                long komitmen = Db.count(c,
                        "SELECT COALESCE(SUM(x.jumlah_pinjam),0) FROM detail_peminjaman x "
                        + "JOIN peminjaman p ON p.id_peminjaman = x.id_peminjaman "
                        + "WHERE x.id_buku = ? AND p.status_peminjaman = 'DISETUJUI'", d.getIdBuku());
                if (d.getJumlahPinjam() > b.getStokTersedia() - komitmen) {
                    throw new AppException("Stok \"" + b.getJudulBuku()
                            + "\" tidak mencukupi untuk disetujui.");
                }
            }
            if (dao.approve(c, idPeminjaman, petugas.getId()) != 1) {
                throw new AppException("Gagal menyetujui peminjaman.");
            }
            log.record(c, "PETUGAS", petugas.getId(), "SETUJUI_PEMINJAMAN", "peminjaman", idPeminjaman,
                    "Menyetujui peminjaman #" + idPeminjaman, ip);
            return null;
        });
    }

    public void tolak(int idPeminjaman, SessionUser petugas, String alasan, String ip) {
        if (petugas == null || !petugas.isPetugas()) {
            throw new AppException("Hanya petugas yang dapat menolak peminjaman.");
        }
        if (alasan == null || alasan.isBlank()) {
            throw new AppException("Alasan penolakan wajib diisi.");
        }
        Db.tx(c -> {
            String status = dao.lockStatus(c, idPeminjaman);
            if (status == null) {
                throw new AppException("Peminjaman tidak ditemukan.");
            }
            if (!"MENUNGGU_PERSETUJUAN".equals(status)) {
                throw new AppException("Peminjaman tidak dalam status menunggu persetujuan.");
            }
            if (dao.reject(c, idPeminjaman, petugas.getId(), alasan) != 1) {
                throw new AppException("Gagal menolak peminjaman.");
            }
            log.record(c, "PETUGAS", petugas.getId(), "TOLAK_PEMINJAMAN", "peminjaman", idPeminjaman,
                    "Menolak peminjaman #" + idPeminjaman + ": " + alasan, ip);
            return null;
        });
    }

    /**
     * Buku diserahkan kepada mahasiswa. Stok berkurang di sini.
     */
    public void serahkan(int idPeminjaman, SessionUser petugas, String ip) {
        if (petugas == null || !petugas.isPetugas()) {
            throw new AppException("Hanya petugas yang dapat menyerahkan buku.");
        }
        int lama = pengaturan.getInt("lama_pinjam_hari", 7);
        Db.tx(c -> {
            String status = dao.lockStatus(c, idPeminjaman);
            if (status == null) {
                throw new AppException("Peminjaman tidak ditemukan.");
            }
            if (!"DISETUJUI".equals(status)) {
                throw new AppException("Peminjaman harus disetujui terlebih dahulu.");
            }
            List<DetailPeminjaman> details = dao.findDetails(c, idPeminjaman);
            if (details.isEmpty()) {
                throw new AppException("Peminjaman tidak memiliki detail buku.");
            }
            for (DetailPeminjaman d : details) {
                Buku b = bukuDao.findByIdForUpdate(c, d.getIdBuku());
                if (b == null) {
                    throw new AppException("Buku tidak ditemukan.");
                }
                if (b.getStokTersedia() < d.getJumlahPinjam()) {
                    throw new AppException("Stok \"" + b.getJudulBuku() + "\" tidak cukup untuk diserahkan.");
                }
                if (!bukuDao.adjustStokTersedia(c, d.getIdBuku(), -d.getJumlahPinjam())) {
                    throw new AppException("Gagal memperbarui stok \"" + b.getJudulBuku() + "\".");
                }
            }
            dao.markAllDetailsDipinjam(c, idPeminjaman);
            LocalDate today = LocalDate.now();
            if (dao.handover(c, idPeminjaman, today, today.plusDays(lama)) != 1) {
                throw new AppException("Gagal menyerahkan buku.");
            }
            log.record(c, "PETUGAS", petugas.getId(), "SERAHKAN_BUKU", "peminjaman", idPeminjaman,
                    "Menyerahkan buku peminjaman #" + idPeminjaman + " (stok berkurang)", ip);
            return null;
        });
    }

    public long countMenunggu() {
        return Db.withConnection(dao::countMenunggu);
    }

    public long countAktif() {
        return Db.withConnection(dao::countAktif);
    }

    public long countTerlambat() {
        return Db.withConnection(dao::countTerlambat);
    }

    public long countTotal() {
        return Db.withConnection(dao::countAll);
    }

    public long countByStatus(String status) {
        return Db.withConnection(c -> dao.countByStatus(c, status));
    }

    public long sisaPinjaman(int idAnggota) {
        return Db.withConnection(c -> Db.count(c,
                "SELECT COALESCE(SUM(d.jumlah_pinjam - d.jumlah_kembali),0) "
                + "FROM detail_peminjaman d JOIN peminjaman p ON p.id_peminjaman = d.id_peminjaman "
                + "WHERE p.id_anggota = ? AND p.status_peminjaman IN "
                + "('DISETUJUI','DIPINJAM','TERLAMBAT','SEBAGIAN_DIKEMBALIKAN')", idAnggota));
    }
}
