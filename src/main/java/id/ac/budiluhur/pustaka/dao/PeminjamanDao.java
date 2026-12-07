package id.ac.budiluhur.pustaka.dao;

import id.ac.budiluhur.pustaka.model.DetailPeminjaman;
import id.ac.budiluhur.pustaka.model.Peminjaman;
import id.ac.budiluhur.pustaka.util.Db;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class PeminjamanDao {

    private static final String SELECT =
            "SELECT p.id_peminjaman, p.kode_peminjaman, p.id_anggota, p.id_petugas, p.tanggal_pinjam, "
            + "p.tanggal_jatuh_tempo, p.status_peminjaman, p.tanggal_pengajuan, p.tanggal_persetujuan, "
            + "p.tanggal_diserahkan, p.catatan, p.alasan_penolakan, p.created_at, "
            + "a.nama_anggota, a.nim, a.universitas, pt.nama_petugas "
            + "FROM peminjaman p "
            + "JOIN anggota a ON a.id_anggota = p.id_anggota "
            + "LEFT JOIN petugas pt ON pt.id_petugas = p.id_petugas ";

    public Peminjaman findById(Connection c, int id) throws SQLException {
        Peminjaman p = Db.one(c, SELECT + "WHERE p.id_peminjaman = ?", PeminjamanDao::map, id);
        if (p != null) {
            p.setDetails(findDetails(c, id));
        }
        return p;
    }

    public List<Peminjaman> list(Connection c, String status, String q, Integer idAnggota,
                                 int offset, int limit) throws SQLException {
        StringBuilder sql = new StringBuilder(SELECT + "WHERE 1=1");
        List<Object> params = new ArrayList<>();
        appendFilter(sql, params, status, q, idAnggota);
        sql.append(" ORDER BY p.tanggal_pengajuan DESC, p.id_peminjaman DESC LIMIT ?, ?");
        params.add(offset);
        params.add(limit);
        List<Peminjaman> rows = Db.list(c, sql.toString(), PeminjamanDao::map, params.toArray());
        for (Peminjaman p : rows) {
            p.setDetails(findDetails(c, p.getIdPeminjaman()));
        }
        return rows;
    }

    public long count(Connection c, String status, String q, Integer idAnggota) throws SQLException {
        StringBuilder sql = new StringBuilder(
                "SELECT COUNT(*) FROM peminjaman p JOIN anggota a ON a.id_anggota = p.id_anggota WHERE 1=1");
        List<Object> params = new ArrayList<>();
        appendFilter(sql, params, status, q, idAnggota);
        return Db.count(c, sql.toString(), params.toArray());
    }

    private void appendFilter(StringBuilder sql, List<Object> params, String status, String q, Integer idAnggota) {
        if (status != null && !status.isBlank()) {
            if ("AKTIF".equals(status)) {
                sql.append(" AND p.status_peminjaman IN ('DISETUJUI','DIPINJAM','TERLAMBAT','SEBAGIAN_DIKEMBALIKAN')");
            } else {
                sql.append(" AND p.status_peminjaman = ?");
                params.add(status);
            }
        }
        if (q != null && !q.isBlank()) {
            sql.append(" AND (p.kode_peminjaman LIKE ? OR a.nama_anggota LIKE ? OR a.nim LIKE ?)");
            String like = "%" + q.trim() + "%";
            params.add(like);
            params.add(like);
            params.add(like);
        }
        if (idAnggota != null) {
            sql.append(" AND p.id_anggota = ?");
            params.add(idAnggota);
        }
    }

    public int insert(Connection c, Peminjaman p) throws SQLException {
        long id = Db.insert(c,
                "INSERT INTO peminjaman (kode_peminjaman, id_anggota, id_petugas, tanggal_pinjam, "
                + "tanggal_jatuh_tempo, status_peminjaman, catatan) VALUES (?, ?, ?, ?, ?, ?, ?)",
                p.getKodePeminjaman(), p.getIdAnggota(), p.getIdPetugas(), p.getTanggalPinjam(),
                p.getTanggalJatuhTempo(), p.getStatusPeminjaman(), p.getCatatan());
        return (int) id;
    }

    public void insertDetail(Connection c, int idPeminjaman, int idBuku, int jumlah) throws SQLException {
        Db.insert(c,
                "INSERT INTO detail_peminjaman (id_peminjaman, id_buku, jumlah_pinjam, jumlah_kembali, status_detail) "
                + "VALUES (?, ?, ?, 0, 'MENUNGGU')",
                idPeminjaman, idBuku, jumlah);
    }

    public List<DetailPeminjaman> findDetails(Connection c, int idPeminjaman) throws SQLException {
        String sql = "SELECT d.id_detail, d.id_peminjaman, d.id_buku, d.jumlah_pinjam, d.jumlah_kembali, "
                + "d.status_detail, b.judul_buku, b.kode_buku "
                + "FROM detail_peminjaman d JOIN buku b ON b.id_buku = d.id_buku "
                + "WHERE d.id_peminjaman = ? ORDER BY d.id_detail";
        return Db.list(c, sql, PeminjamanDao::mapDetail, idPeminjaman);
    }

    public int approve(Connection c, int idPeminjaman, int idPetugas) throws SQLException {
        return Db.update(c,
                "UPDATE peminjaman SET status_peminjaman = 'DISETUJUI', id_petugas = ?, "
                + "tanggal_persetujuan = NOW() WHERE id_peminjaman = ? AND status_peminjaman = 'MENUNGGU_PERSETUJUAN'",
                idPetugas, idPeminjaman);
    }

    public int reject(Connection c, int idPeminjaman, int idPetugas, String alasan) throws SQLException {
        return Db.update(c,
                "UPDATE peminjaman SET status_peminjaman = 'DITOLAK', id_petugas = ?, "
                + "tanggal_persetujuan = NOW(), alasan_penolakan = ? "
                + "WHERE id_peminjaman = ? AND status_peminjaman = 'MENUNGGU_PERSETUJUAN'",
                idPetugas, alasan, idPeminjaman);
    }

    public int handover(Connection c, int idPeminjaman, LocalDate tanggalPinjam, LocalDate jatuhTempo)
            throws SQLException {
        return Db.update(c,
                "UPDATE peminjaman SET status_peminjaman = 'DIPINJAM', tanggal_diserahkan = NOW(), "
                + "tanggal_pinjam = ?, tanggal_jatuh_tempo = ? "
                + "WHERE id_peminjaman = ? AND status_peminjaman = 'DISETUJUI'",
                tanggalPinjam, jatuhTempo, idPeminjaman);
    }

    public void updateStatus(Connection c, int idPeminjaman, String status) throws SQLException {
        Db.update(c, "UPDATE peminjaman SET status_peminjaman = ? WHERE id_peminjaman = ?",
                status, idPeminjaman);
    }

    /** Mengunci baris peminjaman dan mengembalikan statusnya saat ini. */
    public String lockStatus(Connection c, int idPeminjaman) throws SQLException {
        return Db.one(c,
                "SELECT status_peminjaman FROM peminjaman WHERE id_peminjaman = ? FOR UPDATE",
                rs -> rs.getString(1), idPeminjaman);
    }

    public int[] lockDetailAmounts(Connection c, int idDetail) throws SQLException {
        Integer pinjam = Db.one(c,
                "SELECT jumlah_pinjam FROM detail_peminjaman WHERE id_detail = ? FOR UPDATE",
                rs -> rs.getInt(1), idDetail);
        if (pinjam == null) {
            return null;
        }
        Integer kembali = Db.one(c,
                "SELECT jumlah_kembali FROM detail_peminjaman WHERE id_detail = ?", rs -> rs.getInt(1), idDetail);
        return new int[]{pinjam, kembali == null ? 0 : kembali};
    }

    public int addReturned(Connection c, int idDetail, int jumlah) throws SQLException {
        return Db.update(c,
                "UPDATE detail_peminjaman SET "
                + "status_detail = CASE WHEN jumlah_kembali + ? >= jumlah_pinjam THEN 'DIKEMBALIKAN' "
                + "WHEN jumlah_kembali + ? > 0 THEN 'SEBAGIAN_DIKEMBALIKAN' ELSE status_detail END, "
                + "jumlah_kembali = jumlah_kembali + ? "
                + "WHERE id_detail = ? AND jumlah_kembali + ? <= jumlah_pinjam",
                jumlah, jumlah, jumlah, idDetail, jumlah);
    }

    public void updateDetailStatus(Connection c, int idDetail, String status) throws SQLException {
        Db.update(c, "UPDATE detail_peminjaman SET status_detail = ? WHERE id_detail = ?", status, idDetail);
    }

    public void markAllDetailsDipinjam(Connection c, int idPeminjaman) throws SQLException {
        Db.update(c,
                "UPDATE detail_peminjaman SET status_detail = 'DIPINJAM' WHERE id_peminjaman = ?",
                idPeminjaman);
    }

    public int refreshTerlambat(Connection c) throws SQLException {
        return Db.update(c,
                "UPDATE peminjaman p SET p.status_peminjaman = 'TERLAMBAT' "
                + "WHERE p.status_peminjaman = 'DIPINJAM' AND p.tanggal_jatuh_tempo < CURDATE() "
                + "AND EXISTS (SELECT 1 FROM detail_peminjaman d WHERE d.id_peminjaman = p.id_peminjaman "
                + "AND d.jumlah_kembali < d.jumlah_pinjam)");
    }

    public long countAll(Connection c) throws SQLException {
        return Db.count(c, "SELECT COUNT(*) FROM peminjaman");
    }

    public long countByStatus(Connection c, String status) throws SQLException {
        return Db.count(c, "SELECT COUNT(*) FROM peminjaman WHERE status_peminjaman = ?", status);
    }

    public long countAktif(Connection c) throws SQLException {
        return Db.count(c,
                "SELECT COUNT(*) FROM peminjaman WHERE status_peminjaman IN "
                + "('DISETUJUI','DIPINJAM','TERLAMBAT','SEBAGIAN_DIKEMBALIKAN')");
    }

    public long countTerlambat(Connection c) throws SQLException {
        return Db.count(c,
                "SELECT COUNT(*) FROM peminjaman WHERE status_peminjaman IN "
                + "('DIPINJAM','TERLAMBAT','SEBAGIAN_DIKEMBALIKAN') AND tanggal_jatuh_tempo < CURDATE()");
    }

    public long countMenunggu(Connection c) throws SQLException {
        return Db.count(c, "SELECT COUNT(*) FROM peminjaman WHERE status_peminjaman = 'MENUNGGU_PERSETUJUAN'");
    }

    static Peminjaman map(ResultSet rs) throws SQLException {
        Peminjaman p = new Peminjaman();
        p.setIdPeminjaman(rs.getInt("id_peminjaman"));
        p.setKodePeminjaman(rs.getString("kode_peminjaman"));
        p.setIdAnggota(rs.getInt("id_anggota"));
        p.setIdPetugas(RowSupport.integer(rs, "id_petugas"));
        p.setTanggalPinjam(RowSupport.date(rs, "tanggal_pinjam"));
        p.setTanggalJatuhTempo(RowSupport.date(rs, "tanggal_jatuh_tempo"));
        p.setStatusPeminjaman(rs.getString("status_peminjaman"));
        p.setTanggalPengajuan(RowSupport.dateTime(rs, "tanggal_pengajuan"));
        p.setTanggalPersetujuan(RowSupport.dateTime(rs, "tanggal_persetujuan"));
        p.setTanggalDiserahkan(RowSupport.dateTime(rs, "tanggal_diserahkan"));
        p.setCatatan(rs.getString("catatan"));
        p.setAlasanPenolakan(rs.getString("alasan_penolakan"));
        p.setCreatedAt(RowSupport.dateTime(rs, "created_at"));
        p.setNamaAnggota(rs.getString("nama_anggota"));
        p.setNim(rs.getString("nim"));
        p.setUniversitas(rs.getString("universitas"));
        p.setNamaPetugas(rs.getString("nama_petugas"));
        return p;
    }

    static DetailPeminjaman mapDetail(ResultSet rs) throws SQLException {
        DetailPeminjaman d = new DetailPeminjaman();
        d.setIdDetail(rs.getInt("id_detail"));
        d.setIdPeminjaman(rs.getInt("id_peminjaman"));
        d.setIdBuku(rs.getInt("id_buku"));
        d.setJumlahPinjam(rs.getInt("jumlah_pinjam"));
        d.setJumlahKembali(rs.getInt("jumlah_kembali"));
        d.setStatusDetail(rs.getString("status_detail"));
        d.setJudulBuku(rs.getString("judul_buku"));
        d.setKodeBuku(rs.getString("kode_buku"));
        return d;
    }
}
