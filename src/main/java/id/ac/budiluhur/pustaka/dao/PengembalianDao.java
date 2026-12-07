package id.ac.budiluhur.pustaka.dao;

import id.ac.budiluhur.pustaka.model.DetailPengembalian;
import id.ac.budiluhur.pustaka.model.Pengembalian;
import id.ac.budiluhur.pustaka.util.Db;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class PengembalianDao {

    private static final String SELECT =
            "SELECT g.id_pengembalian, g.kode_pengembalian, g.id_peminjaman, g.id_petugas, "
            + "g.status_pengembalian, g.tanggal_kembali, g.tanggal_pengajuan, g.tanggal_konfirmasi, "
            + "g.keterlambatan_hari, g.denda, g.status_pembayaran_denda, g.catatan, g.created_at, "
            + "p.kode_peminjaman, a.nama_anggota, a.nim "
            + "FROM pengembalian g "
            + "JOIN peminjaman p ON p.id_peminjaman = g.id_peminjaman "
            + "JOIN anggota a ON a.id_anggota = p.id_anggota ";

    public Pengembalian findById(Connection c, int id) throws SQLException {
        Pengembalian g = Db.one(c, SELECT + "WHERE g.id_pengembalian = ?", PengembalianDao::map, id);
        if (g != null) {
            g.setDetails(findDetails(c, id));
        }
        return g;
    }

    public List<Pengembalian> list(Connection c, String status, String q, Integer idAnggota,
                                   int offset, int limit) throws SQLException {
        StringBuilder sql = new StringBuilder(SELECT + "WHERE 1=1");
        List<Object> params = new ArrayList<>();
        appendFilter(sql, params, status, q, idAnggota);
        sql.append(" ORDER BY g.tanggal_pengajuan DESC, g.id_pengembalian DESC LIMIT ?, ?");
        params.add(offset);
        params.add(limit);
        List<Pengembalian> rows = Db.list(c, sql.toString(), PengembalianDao::map, params.toArray());
        for (Pengembalian g : rows) {
            g.setDetails(findDetails(c, g.getIdPengembalian()));
        }
        return rows;
    }

    public long count(Connection c, String status, String q, Integer idAnggota) throws SQLException {
        StringBuilder sql = new StringBuilder(
                "SELECT COUNT(*) FROM pengembalian g JOIN peminjaman p ON p.id_peminjaman = g.id_peminjaman "
                + "JOIN anggota a ON a.id_anggota = p.id_anggota WHERE 1=1");
        List<Object> params = new ArrayList<>();
        appendFilter(sql, params, status, q, idAnggota);
        return Db.count(c, sql.toString(), params.toArray());
    }

    private void appendFilter(StringBuilder sql, List<Object> params, String status, String q, Integer idAnggota) {
        if (status != null && !status.isBlank()) {
            sql.append(" AND g.status_pengembalian = ?");
            params.add(status);
        }
        if (q != null && !q.isBlank()) {
            sql.append(" AND (g.kode_pengembalian LIKE ? OR p.kode_peminjaman LIKE ? OR a.nama_anggota LIKE ? OR a.nim LIKE ?)");
            String like = "%" + q.trim() + "%";
            params.add(like);
            params.add(like);
            params.add(like);
            params.add(like);
        }
        if (idAnggota != null) {
            sql.append(" AND p.id_anggota = ?");
            params.add(idAnggota);
        }
    }

    public int insert(Connection c, Pengembalian g) throws SQLException {
        long id = Db.insert(c,
                "INSERT INTO pengembalian (kode_pengembalian, id_peminjaman, id_petugas, status_pengembalian, "
                + "tanggal_kembali, catatan, keterlambatan_hari, denda, status_pembayaran_denda) "
                + "VALUES (?, ?, NULL, 'MENUNGGU_KONFIRMASI', ?, ?, ?, 0, 'TIDAK_ADA')",
                g.getKodePengembalian(), g.getIdPeminjaman(), g.getTanggalKembali(), g.getCatatan(),
                g.getKeterlambatanHari());
        return (int) id;
    }

    public void insertDetail(Connection c, int idPengembalian, int idDetailPeminjaman,
                             int jumlahDiajukan, String catatan) throws SQLException {
        Db.insert(c,
                "INSERT INTO detail_pengembalian (id_pengembalian, id_detail_peminjaman, jumlah_diajukan, "
                + "jumlah_diterima, kondisi, catatan) VALUES (?, ?, ?, 0, 'BAIK', ?)",
                idPengembalian, idDetailPeminjaman, jumlahDiajukan, catatan);
    }

    public List<DetailPengembalian> findDetails(Connection c, int idPengembalian) throws SQLException {
        String sql = "SELECT dp.id_detail_pengembalian, dp.id_pengembalian, dp.id_detail_peminjaman, "
                + "dp.jumlah_diajukan, dp.jumlah_diterima, dp.kondisi, dp.catatan, "
                + "d.id_buku, b.judul_buku, b.kode_buku "
                + "FROM detail_pengembalian dp "
                + "JOIN detail_peminjaman d ON d.id_detail = dp.id_detail_peminjaman "
                + "JOIN buku b ON b.id_buku = d.id_buku "
                + "WHERE dp.id_pengembalian = ? ORDER BY dp.id_detail_pengembalian";
        return Db.list(c, sql, PengembalianDao::mapDetail, idPengembalian);
    }

    public int confirm(Connection c, int idPengembalian, int idPetugas, String status,
                       int keterlambatanHari, BigDecimal denda, String statusDenda, String catatan)
            throws SQLException {
        return Db.update(c,
                "UPDATE pengembalian SET status_pengembalian = ?, id_petugas = ?, tanggal_konfirmasi = NOW(), "
                + "keterlambatan_hari = ?, denda = ?, status_pembayaran_denda = ?, catatan = ? "
                + "WHERE id_pengembalian = ? AND status_pengembalian = 'MENUNGGU_KONFIRMASI'",
                status, idPetugas, keterlambatanHari, denda, statusDenda, catatan, idPengembalian);
    }

    public void updateDetail(Connection c, int idDetailPengembalian, int jumlahDiterima,
                             String kondisi, String catatan) throws SQLException {
        Db.update(c,
                "UPDATE detail_pengembalian SET jumlah_diterima = ?, kondisi = ?, catatan = ? "
                + "WHERE id_detail_pengembalian = ? AND jumlah_diterima = 0",
                jumlahDiterima, kondisi, catatan, idDetailPengembalian);
    }

    public String lockStatus(Connection c, int idPengembalian) throws SQLException {
        return Db.one(c,
                "SELECT status_pengembalian FROM pengembalian WHERE id_pengembalian = ? FOR UPDATE",
                rs -> rs.getString(1), idPengembalian);
    }

    public long countPendingByPeminjaman(Connection c, int idPeminjaman) throws SQLException {
        return Db.count(c,
                "SELECT COUNT(*) FROM pengembalian WHERE id_peminjaman = ? AND status_pengembalian = 'MENUNGGU_KONFIRMASI'",
                idPeminjaman);
    }

    public long countByStatus(Connection c, String status) throws SQLException {
        return Db.count(c, "SELECT COUNT(*) FROM pengembalian WHERE status_pengembalian = ?", status);
    }

    public long countAll(Connection c) throws SQLException {
        return Db.count(c, "SELECT COUNT(*) FROM pengembalian");
    }

    static Pengembalian map(ResultSet rs) throws SQLException {
        Pengembalian g = new Pengembalian();
        g.setIdPengembalian(rs.getInt("id_pengembalian"));
        g.setKodePengembalian(rs.getString("kode_pengembalian"));
        g.setIdPeminjaman(rs.getInt("id_peminjaman"));
        g.setIdPetugas(RowSupport.integer(rs, "id_petugas"));
        g.setStatusPengembalian(rs.getString("status_pengembalian"));
        g.setTanggalKembali(RowSupport.date(rs, "tanggal_kembali"));
        g.setTanggalPengajuan(RowSupport.dateTime(rs, "tanggal_pengajuan"));
        g.setTanggalKonfirmasi(RowSupport.dateTime(rs, "tanggal_konfirmasi"));
        g.setKeterlambatanHari(rs.getInt("keterlambatan_hari"));
        BigDecimal denda = rs.getBigDecimal("denda");
        g.setDenda(denda == null ? BigDecimal.ZERO : denda);
        g.setStatusPembayaranDenda(rs.getString("status_pembayaran_denda"));
        g.setCatatan(rs.getString("catatan"));
        g.setCreatedAt(RowSupport.dateTime(rs, "created_at"));
        g.setKodePeminjaman(rs.getString("kode_peminjaman"));
        g.setNamaAnggota(rs.getString("nama_anggota"));
        g.setNim(rs.getString("nim"));
        return g;
    }

    static DetailPengembalian mapDetail(ResultSet rs) throws SQLException {
        DetailPengembalian d = new DetailPengembalian();
        d.setIdDetailPengembalian(rs.getInt("id_detail_pengembalian"));
        d.setIdPengembalian(rs.getInt("id_pengembalian"));
        d.setIdDetailPeminjaman(rs.getInt("id_detail_peminjaman"));
        d.setJumlahDiajukan(rs.getInt("jumlah_diajukan"));
        d.setJumlahDiterima(rs.getInt("jumlah_diterima"));
        d.setKondisi(rs.getString("kondisi"));
        d.setCatatan(rs.getString("catatan"));
        d.setIdBuku(rs.getInt("id_buku"));
        d.setJudulBuku(rs.getString("judul_buku"));
        d.setKodeBuku(rs.getString("kode_buku"));
        return d;
    }
}
