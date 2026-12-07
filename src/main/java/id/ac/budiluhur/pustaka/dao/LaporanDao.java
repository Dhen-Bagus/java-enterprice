package id.ac.budiluhur.pustaka.dao;

import id.ac.budiluhur.pustaka.util.Db;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class LaporanDao {

    public Map<String, Object> ringkasan(Connection c) throws SQLException {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("totalBuku", Db.count(c, "SELECT COUNT(*) FROM buku"));
        m.put("totalStok", Db.count(c, "SELECT COALESCE(SUM(stok_total),0) FROM buku"));
        m.put("stokTersedia", Db.count(c, "SELECT COALESCE(SUM(stok_tersedia),0) FROM buku"));
        m.put("totalAnggota", Db.count(c, "SELECT COUNT(*) FROM anggota"));
        m.put("internal", Db.count(c, "SELECT COUNT(*) FROM anggota WHERE jenis_anggota='INTERNAL'"));
        m.put("eksternal", Db.count(c, "SELECT COUNT(*) FROM anggota WHERE jenis_anggota='EKSTERNAL'"));
        m.put("totalPetugas", Db.count(c, "SELECT COUNT(*) FROM petugas"));
        m.put("totalAdmin", Db.count(c, "SELECT COUNT(*) FROM petugas WHERE role_petugas='ADMIN'"));
        m.put("totalPeminjaman", Db.count(c, "SELECT COUNT(*) FROM peminjaman"));
        m.put("peminjamanAktif", Db.count(c,
                "SELECT COUNT(*) FROM peminjaman WHERE status_peminjaman IN "
                + "('DISETUJUI','DIPINJAM','TERLAMBAT','SEBAGIAN_DIKEMBALIKAN')"));
        m.put("peminjamanSelesai", Db.count(c,
                "SELECT COUNT(*) FROM peminjaman WHERE status_peminjaman='SELESAI'"));
        m.put("peminjamanTerlambat", Db.count(c,
                "SELECT COUNT(*) FROM peminjaman WHERE status_peminjaman IN "
                + "('DIPINJAM','TERLAMBAT','SEBAGIAN_DIKEMBALIKAN') AND tanggal_jatuh_tempo < CURDATE()"));
        m.put("menungguPersetujuan", Db.count(c,
                "SELECT COUNT(*) FROM peminjaman WHERE status_peminjaman='MENUNGGU_PERSETUJUAN'"));
        m.put("menungguKonfirmasi", Db.count(c,
                "SELECT COUNT(*) FROM pengembalian WHERE status_pengembalian='MENUNGGU_KONFIRMASI'"));
        m.put("totalDenda", Db.count(c,
                "SELECT COALESCE(SUM(denda),0) FROM pengembalian WHERE status_pengembalian IN "
                + "('DITERIMA','SEBAGIAN_DIKEMBALIKAN','SELESAI')"));
        m.put("bukuDipinjam", Db.count(c,
                "SELECT COALESCE(SUM(d.jumlah_pinjam - d.jumlah_kembali),0) FROM detail_peminjaman d "
                + "JOIN peminjaman p ON p.id_peminjaman = d.id_peminjaman "
                + "WHERE p.status_peminjaman IN ('DISETUJUI','DIPINJAM','TERLAMBAT','SEBAGIAN_DIKEMBALIKAN')"));
        return m;
    }

    public List<Map<String, Object>> peminjamanPerStatus(Connection c) throws SQLException {
        String sql = "SELECT status_peminjaman AS status, COUNT(*) AS jumlah "
                + "FROM peminjaman GROUP BY status_peminjaman ORDER BY jumlah DESC";
        return Db.list(c, sql, rs -> {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("status", rs.getString("status"));
            row.put("jumlah", rs.getLong("jumlah"));
            return row;
        });
    }

    public List<Map<String, Object>> bukuPopuler(Connection c, int limit) throws SQLException {
        String sql = "SELECT b.judul_buku AS judul, b.penulis AS penulis, "
                + "COALESCE(SUM(d.jumlah_pinjam),0) AS jumlah, COUNT(d.id_detail) AS transaksi "
                + "FROM buku b LEFT JOIN detail_peminjaman d ON d.id_buku = b.id_buku "
                + "GROUP BY b.id_buku, b.judul_buku, b.penulis "
                + "ORDER BY jumlah DESC, transaksi DESC, b.judul_buku LIMIT ?";
        return Db.list(c, sql, rs -> {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("judul", rs.getString("judul"));
            row.put("penulis", rs.getString("penulis"));
            row.put("jumlah", rs.getLong("jumlah"));
            row.put("transaksi", rs.getLong("transaksi"));
            return row;
        }, limit);
    }

    public List<Map<String, Object>> distribusiKategori(Connection c) throws SQLException {
        String sql = "SELECT k.nama_kategori AS kategori, COUNT(b.id_buku) AS jumlah_buku, "
                + "COALESCE(SUM(b.stok_total),0) AS total_stok "
                + "FROM kategori k LEFT JOIN buku b ON b.id_kategori = k.id_kategori "
                + "GROUP BY k.id_kategori, k.nama_kategori ORDER BY total_stok DESC, k.nama_kategori";
        return Db.list(c, sql, rs -> {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("kategori", rs.getString("kategori"));
            row.put("jumlahBuku", rs.getLong("jumlah_buku"));
            row.put("totalStok", rs.getLong("total_stok"));
            return row;
        });
    }

    public List<Map<String, Object>> trenBulanan(Connection c, int bulan) throws SQLException {
        String sql = "SELECT DATE_FORMAT(tanggal_pengajuan, '%Y-%m') AS bulan, COUNT(*) AS jumlah "
                + "FROM peminjaman WHERE tanggal_pengajuan >= DATE_SUB(DATE_FORMAT(CURDATE(), '%Y-%m-01'), INTERVAL ? MONTH) "
                + "GROUP BY bulan ORDER BY bulan";
        return Db.list(c, sql, rs -> {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("bulan", rs.getString("bulan"));
            row.put("jumlah", rs.getLong("jumlah"));
            return row;
        }, bulan - 1);
    }

    public List<Map<String, Object>> transaksiTerbaru(Connection c, int limit) throws SQLException {
        String sql = "SELECT p.kode_peminjaman AS kode, a.nama_anggota AS nama, a.nim AS nim, "
                + "p.tanggal_pinjam AS tanggal, p.tanggal_jatuh_tempo AS jatuh_tempo, "
                + "p.status_peminjaman AS status, COUNT(d.id_detail) AS jumlah_judul "
                + "FROM peminjaman p JOIN anggota a ON a.id_anggota = p.id_anggota "
                + "LEFT JOIN detail_peminjaman d ON d.id_peminjaman = p.id_peminjaman "
                + "GROUP BY p.id_peminjaman, p.kode_peminjaman, a.nama_anggota, a.nim, "
                + "p.tanggal_pinjam, p.tanggal_jatuh_tempo, p.status_peminjaman "
                + "ORDER BY p.id_peminjaman DESC LIMIT ?";
        return Db.list(c, sql, rs -> {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("kode", rs.getString("kode"));
            row.put("nama", rs.getString("nama"));
            row.put("nim", rs.getString("nim"));
            row.put("tanggal", RowSupport.date(rs, "tanggal"));
            row.put("jatuhTempo", RowSupport.date(rs, "jatuh_tempo"));
            row.put("status", rs.getString("status"));
            row.put("jumlahJudul", rs.getLong("jumlah_judul"));
            return row;
        }, limit);
    }

    public long dendaBulanIni(Connection c) throws SQLException {
        return Db.count(c,
                "SELECT COALESCE(SUM(denda),0) FROM pengembalian "
                + "WHERE status_pengembalian IN ('DITERIMA','SEBAGIAN_DIKEMBALIKAN','SELESAI') "
                + "AND DATE_FORMAT(tanggal_konfirmasi, '%Y-%m') = DATE_FORMAT(CURDATE(), '%Y-%m')");
    }
}
