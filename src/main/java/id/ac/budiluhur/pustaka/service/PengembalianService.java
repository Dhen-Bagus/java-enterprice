package id.ac.budiluhur.pustaka.service;

import id.ac.budiluhur.pustaka.dao.BukuDao;
import id.ac.budiluhur.pustaka.dao.PengembalianDao;
import id.ac.budiluhur.pustaka.dao.PeminjamanDao;
import id.ac.budiluhur.pustaka.model.Buku;
import id.ac.budiluhur.pustaka.model.DetailPeminjaman;
import id.ac.budiluhur.pustaka.model.DetailPengembalian;
import id.ac.budiluhur.pustaka.model.Peminjaman;
import id.ac.budiluhur.pustaka.model.Pengembalian;
import id.ac.budiluhur.pustaka.model.SessionUser;
import id.ac.budiluhur.pustaka.util.AppException;
import id.ac.budiluhur.pustaka.util.Db;
import id.ac.budiluhur.pustaka.util.KodeGenerator;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;

public class PengembalianService {

    private final PengembalianDao dao = new PengembalianDao();
    private final PeminjamanDao peminjamanDao = new PeminjamanDao();
    private final BukuDao bukuDao = new BukuDao();
    private final PengaturanService pengaturan = new PengaturanService();
    private final LogService log = new LogService();

    public List<Pengembalian> cari(String status, String q, int page, int perPage) {
        int offset = Math.max(0, (page - 1) * perPage);
        return Db.withConnection(c -> dao.list(c, status, q, null, offset, perPage));
    }

    public long hitung(String status, String q) {
        return Db.withConnection(c -> dao.count(c, status, q, null));
    }

    public List<Pengembalian> milik(int idAnggota, int page, int perPage) {
        int offset = Math.max(0, (page - 1) * perPage);
        return Db.withConnection(c -> dao.list(c, null, null, idAnggota, offset, perPage));
    }

    public long hitungMilik(int idAnggota) {
        return Db.withConnection(c -> dao.count(c, null, null, idAnggota));
    }

    public Pengembalian find(int id) {
        return Db.withConnection(c -> dao.findById(c, id));
    }

    public Pengembalian findMilik(int id, int idAnggota) {
        return Db.withConnection(c -> {
            Pengembalian g = dao.findById(c, id);
            if (g == null) {
                throw new AppException("Data pengembalian tidak ditemukan.");
            }
            Peminjaman p = peminjamanDao.findById(c, g.getIdPeminjaman());
            if (p == null || p.getIdAnggota() != idAnggota) {
                throw new AppException("Data pengembalian tidak ditemukan.");
            }
            return g;
        });
    }

    /**
     * Mahasiswa mengajukan pengembalian. Stok TIDAK berubah pada tahap ini.
     */
    public String ajukan(SessionUser user, int idPeminjaman, Map<Integer, Integer> jumlahPerDetail,
                         String catatan, String ip) {
        if (user == null || !user.isMahasiswa()) {
            throw new AppException("Anda harus masuk sebagai mahasiswa.");
        }
        return Db.tx(c -> {
            Peminjaman p = peminjamanDao.findById(c, idPeminjaman);
            if (p == null || p.getIdAnggota() != user.getId()) {
                throw new AppException("Peminjaman tidak ditemukan.");
            }
            if (!List.of("DIPINJAM", "TERLAMBAT", "SEBAGIAN_DIKEMBALIKAN").contains(p.getStatusPeminjaman())) {
                throw new AppException("Peminjaman ini belum dapat dikembalikan.");
            }
            if (dao.countPendingByPeminjaman(c, idPeminjaman) > 0) {
                throw new AppException("Sudah ada pengajuan pengembalian yang menunggu konfirmasi.");
            }
            List<DetailPeminjaman> details = peminjamanDao.findDetails(c, idPeminjaman);
            int total = 0;
            for (DetailPeminjaman d : details) {
                Integer q = jumlahPerDetail.get(d.getIdDetail());
                int jumlah = q == null ? 0 : q;
                if (jumlah < 0) {
                    throw new AppException("Jumlah pengembalian tidak valid.");
                }
                if (jumlah > d.getSisa()) {
                    throw new AppException("Jumlah pengembalian melebihi sisa pinjaman untuk \"" + d.getJudulBuku() + "\".");
                }
                total += jumlah;
            }
            if (total == 0) {
                throw new AppException("Pilih minimal satu buku yang akan dikembalikan.");
            }

            Pengembalian g = new Pengembalian();
            g.setKodePengembalian(KodeGenerator.generate("PGB"));
            g.setIdPeminjaman(idPeminjaman);
            g.setTanggalKembali(LocalDate.now());
            g.setCatatan(catatan);
            g.setKeterlambatanHari(p.getTerlambatHari());
            int id = dao.insert(c, g);
            for (DetailPeminjaman d : details) {
                Integer q = jumlahPerDetail.get(d.getIdDetail());
                int jumlah = q == null ? 0 : q;
                if (jumlah > 0) {
                    dao.insertDetail(c, id, d.getIdDetail(), jumlah, null);
                }
            }
            log.record(c, "ANGGOTA", user.getId(), "AJUKAN_PENGEMBALIAN", "pengembalian", id,
                    "Mengajukan pengembalian untuk " + p.getKodePeminjaman() + " (" + total + " buku)", ip);
            return g.getKodePengembalian();
        });
    }

    /**
     * Petugas mengonfirmasi pengembalian. Stok bertambah di sini, sekali saja.
     */
    public String konfirmasi(int idPengembalian, SessionUser petugas,
                             Map<Integer, Integer> diterimaPerDetail, Map<Integer, String> kondisiPerDetail,
                             String catatan, String ip) {
        if (petugas == null || !petugas.isPetugas()) {
            throw new AppException("Hanya petugas yang dapat mengonfirmasi pengembalian.");
        }
        int dendaPerHari = pengaturan.getInt("denda_per_hari", 1000);
        int dendaMaks = pengaturan.getInt("denda_maksimal", 50000);

        return Db.tx(c -> {
            String status = dao.lockStatus(c, idPengembalian);
            if (status == null) {
                throw new AppException("Pengembalian tidak ditemukan.");
            }
            if (!"MENUNGGU_KONFIRMASI".equals(status)) {
                throw new AppException("Pengembalian ini sudah diproses sebelumnya.");
            }
            Pengembalian g = dao.findById(c, idPengembalian);
            if (g == null) {
                throw new AppException("Pengembalian tidak ditemukan.");
            }
            List<DetailPengembalian> details = g.getDetails();
            int totalDiterima = 0;
            boolean adaKurang = false;
            for (DetailPengembalian gd : details) {
                Integer accObj = diterimaPerDetail.get(gd.getIdDetailPengembalian());
                int acc = accObj == null ? 0 : accObj;
                if (acc < 0 || acc > gd.getJumlahDiajukan()) {
                    throw new AppException("Jumlah diterima tidak boleh melebihi jumlah yang diajukan.");
                }
                String kondisi = kondisiPerDetail.getOrDefault(gd.getIdDetailPengembalian(), "BAIK");
                if (!List.of("BAIK", "RUSAK_RINGAN", "RUSAK_BERAT", "HILANG").contains(kondisi)) {
                    kondisi = "BAIK";
                }
                if (acc > 0) {
                    int[] amounts = peminjamanDao.lockDetailAmounts(c, gd.getIdDetailPeminjaman());
                    if (amounts == null) {
                        throw new AppException("Detail peminjaman tidak ditemukan.");
                    }
                    int sisa = amounts[0] - amounts[1];
                    if (acc > sisa) {
                        throw new AppException("Jumlah diterima melebihi sisa pinjaman yang belum dikembalikan.");
                    }
                    Buku b = bukuDao.findByIdForUpdate(c, gd.getIdBuku());
                    if (b == null) {
                        throw new AppException("Buku tidak ditemukan.");
                    }
                    if (!bukuDao.adjustStokTersedia(c, gd.getIdBuku(), acc)) {
                        throw new AppException("Gagal menambah stok \"" + b.getJudulBuku() + "\".");
                    }
                    if (peminjamanDao.addReturned(c, gd.getIdDetailPeminjaman(), acc) != 1) {
                        throw new AppException("Gagal memperbarui jumlah kembali untuk \"" + b.getJudulBuku() + "\".");
                    }
                    totalDiterima += acc;
                }
                if (acc < gd.getJumlahDiajukan()) {
                    adaKurang = true;
                }
                dao.updateDetail(c, gd.getIdDetailPengembalian(), acc, kondisi, null);
            }
            if (totalDiterima == 0) {
                throw new AppException("Isi minimal satu jumlah buku yang diterima, atau gunakan tombol Tolak.");
            }

            Peminjaman p = peminjamanDao.findById(c, g.getIdPeminjaman());
            boolean semuaKembali = true;
            for (DetailPeminjaman d : p.getDetails()) {
                if (d.getJumlahKembali() < d.getJumlahPinjam()) {
                    semuaKembali = false;
                    break;
                }
            }
            String statusPeminjaman = semuaKembali ? "SELESAI" : "SEBAGIAN_DIKEMBALIKAN";
            peminjamanDao.updateStatus(c, g.getIdPeminjaman(), statusPeminjaman);

            LocalDate hariIni = LocalDate.now();
            int terlambat = 0;
            if (p.getTanggalJatuhTempo() != null) {
                long hari = ChronoUnit.DAYS.between(p.getTanggalJatuhTempo(), hariIni);
                terlambat = hari > 0 ? (int) hari : 0;
            }
            BigDecimal denda = BigDecimal.valueOf((long) terlambat * dendaPerHari);
            if (dendaMaks > 0 && denda.compareTo(BigDecimal.valueOf(dendaMaks)) > 0) {
                denda = BigDecimal.valueOf(dendaMaks);
            }
            String statusDenda = denda.signum() > 0 ? "BELUM_DIBAYAR" : "TIDAK_ADA";
            String statusPengembalian = semuaKembali ? "SELESAI"
                    : (adaKurang ? "SEBAGIAN_DIKEMBALIKAN" : "DITERIMA");

            if (dao.confirm(c, idPengembalian, petugas.getId(), statusPengembalian, terlambat, denda,
                    statusDenda, catatan) != 1) {
                throw new AppException("Pengembalian sudah diproses. Muat ulang halaman.");
            }
            log.record(c, "PETUGAS", petugas.getId(), "KONFIRMASI_PENGEMBALIAN", "pengembalian", idPengembalian,
                    "Mengonfirmasi " + totalDiterima + " buku kembali; stok bertambah; status peminjaman "
                            + statusPeminjaman, ip);
            return statusPengembalian;
        });
    }

    public void tolak(int idPengembalian, SessionUser petugas, String alasan, String ip) {
        if (petugas == null || !petugas.isPetugas()) {
            throw new AppException("Hanya petugas yang dapat menolak pengembalian.");
        }
        if (alasan == null || alasan.isBlank()) {
            throw new AppException("Alasan penolakan wajib diisi.");
        }
        Db.tx(c -> {
            String status = dao.lockStatus(c, idPengembalian);
            if (status == null) {
                throw new AppException("Pengembalian tidak ditemukan.");
            }
            if (!"MENUNGGU_KONFIRMASI".equals(status)) {
                throw new AppException("Pengembalian ini sudah diproses sebelumnya.");
            }
            if (dao.confirm(c, idPengembalian, petugas.getId(), "DITOLAK", 0, BigDecimal.ZERO,
                    "TIDAK_ADA", alasan) != 1) {
                throw new AppException("Gagal menolak pengembalian.");
            }
            log.record(c, "PETUGAS", petugas.getId(), "TOLAK_PENGEMBALIAN", "pengembalian", idPengembalian,
                    "Menolak pengembalian: " + alasan, ip);
            return null;
        });
    }

    public long countMenunggu() {
        return Db.withConnection(c -> dao.countByStatus(c, "MENUNGGU_KONFIRMASI"));
    }

    public long countTotal() {
        return Db.withConnection(dao::countAll);
    }
}
