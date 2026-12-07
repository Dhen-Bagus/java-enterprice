package id.ac.budiluhur.pustaka.dao;

import id.ac.budiluhur.pustaka.model.Buku;
import id.ac.budiluhur.pustaka.util.Db;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class BukuDao {

    private static final String SELECT =
            "SELECT b.id_buku, b.id_kategori, b.kode_buku, b.judul_buku, b.penulis, b.penerbit, "
            + "b.tahun_terbit, b.isbn, b.lokasi_rak, b.stok_total, b.stok_tersedia, k.nama_kategori "
            + "FROM buku b JOIN kategori k ON k.id_kategori = b.id_kategori ";

    public Buku findById(Connection c, int id) throws SQLException {
        return Db.one(c, SELECT + "WHERE b.id_buku = ?", BukuDao::map, id);
    }

    public Buku findByKode(Connection c, String kode) throws SQLException {
        return Db.one(c, SELECT + "WHERE b.kode_buku = ?", BukuDao::map, kode);
    }

    public boolean existsKode(Connection c, String kode, Integer excludeId) throws SQLException {
        if (excludeId == null) {
            return Db.count(c, "SELECT COUNT(*) FROM buku WHERE kode_buku = ?", kode) > 0;
        }
        return Db.count(c, "SELECT COUNT(*) FROM buku WHERE kode_buku = ? AND id_buku <> ?",
                kode, excludeId) > 0;
    }

    public List<Buku> search(Connection c, String q, Integer idKategori, int offset, int limit) throws SQLException {
        StringBuilder sql = new StringBuilder(SELECT + "WHERE 1=1");
        List<Object> params = new ArrayList<>();
        appendFilter(sql, params, q, idKategori);
        sql.append(" ORDER BY b.judul_buku ASC LIMIT ?, ?");
        params.add(offset);
        params.add(limit);
        return Db.list(c, sql.toString(), BukuDao::map, params.toArray());
    }

    public long count(Connection c, String q, Integer idKategori) throws SQLException {
        StringBuilder sql = new StringBuilder(
                "SELECT COUNT(*) FROM buku b JOIN kategori k ON k.id_kategori = b.id_kategori WHERE 1=1");
        List<Object> params = new ArrayList<>();
        appendFilter(sql, params, q, idKategori);
        return Db.count(c, sql.toString(), params.toArray());
    }

    private void appendFilter(StringBuilder sql, List<Object> params, String q, Integer idKategori) {
        if (q != null && !q.isBlank()) {
            sql.append(" AND (b.judul_buku LIKE ? OR b.penulis LIKE ? OR b.kode_buku LIKE ? OR b.penerbit LIKE ?)");
            String like = "%" + q.trim() + "%";
            params.add(like);
            params.add(like);
            params.add(like);
            params.add(like);
        }
        if (idKategori != null && idKategori > 0) {
            sql.append(" AND b.id_kategori = ?");
            params.add(idKategori);
        }
    }

    public int insert(Connection c, Buku b) throws SQLException {
        long id = Db.insert(c,
                "INSERT INTO buku (id_kategori, kode_buku, judul_buku, penulis, penerbit, tahun_terbit, "
                + "isbn, lokasi_rak, stok_total, stok_tersedia) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)",
                b.getIdKategori(), b.getKodeBuku(), b.getJudulBuku(), b.getPenulis(), b.getPenerbit(),
                b.getTahunTerbit(), b.getIsbn(), b.getLokasiRak(), b.getStokTotal(), b.getStokTersedia());
        return (int) id;
    }

    public void update(Connection c, Buku b) throws SQLException {
        Db.update(c,
                "UPDATE buku SET id_kategori = ?, kode_buku = ?, judul_buku = ?, penulis = ?, penerbit = ?, "
                + "tahun_terbit = ?, isbn = ?, lokasi_rak = ?, stok_total = ?, stok_tersedia = ? "
                + "WHERE id_buku = ?",
                b.getIdKategori(), b.getKodeBuku(), b.getJudulBuku(), b.getPenulis(), b.getPenerbit(),
                b.getTahunTerbit(), b.getIsbn(), b.getLokasiRak(), b.getStokTotal(), b.getStokTersedia(),
                b.getIdBuku());
    }

    /** Menyesuaikan stok_total saat admin menambah/mengurangi koleksi. */
    public void updateStokTotal(Connection c, int idBuku, int stokTotal, int stokTersedia) throws SQLException {
        Db.update(c, "UPDATE buku SET stok_total = ?, stok_tersedia = ? WHERE id_buku = ?",
                stokTotal, stokTersedia, idBuku);
    }

    public void delete(Connection c, int idBuku) throws SQLException {
        Db.update(c, "DELETE FROM buku WHERE id_buku = ?", idBuku);
    }

    /**
     * Menyesuaikan stok_tersedia secara atomik dan aman.
     * @return true bila berhasil (stok tidak minus / melebihi total)
     */
    public boolean adjustStokTersedia(Connection c, int idBuku, int delta) throws SQLException {
        int rows = Db.update(c,
                "UPDATE buku SET stok_tersedia = stok_tersedia + ? "
                + "WHERE id_buku = ? AND stok_tersedia + ? >= 0 AND stok_tersedia + ? <= stok_total",
                delta, idBuku, delta, delta);
        return rows == 1;
    }

    /** Kunci baris buku untuk transaksi (SELECT ... FOR UPDATE). */
    public Buku findByIdForUpdate(Connection c, int idBuku) throws SQLException {
        return Db.one(c, SELECT + "WHERE b.id_buku = ? FOR UPDATE", BukuDao::map, idBuku);
    }

    public List<Buku> popular(Connection c, int limit) throws SQLException {
        String sql = "SELECT b.id_buku, b.id_kategori, b.kode_buku, b.judul_buku, b.penulis, b.penerbit, "
                + "b.tahun_terbit, b.isbn, b.lokasi_rak, b.stok_total, b.stok_tersedia, k.nama_kategori, "
                + "COALESCE(SUM(dp.jumlah_pinjam), 0) AS total_dipinjam "
                + "FROM buku b JOIN kategori k ON k.id_kategori = b.id_kategori "
                + "LEFT JOIN detail_peminjaman dp ON dp.id_buku = b.id_buku "
                + "GROUP BY b.id_buku, k.nama_kategori "
                + "ORDER BY total_dipinjam DESC, b.judul_buku ASC LIMIT ?";
        return Db.list(c, sql, BukuDao::map, limit);
    }

    public List<Buku> terbaru(Connection c, int limit) throws SQLException {
        return Db.list(c, SELECT + "ORDER BY b.id_buku DESC LIMIT ?", BukuDao::map, limit);
    }

    public long countAll(Connection c) throws SQLException {
        return Db.count(c, "SELECT COUNT(*) FROM buku");
    }

    public long totalStok(Connection c) throws SQLException {
        return Db.count(c, "SELECT COALESCE(SUM(stok_total), 0) FROM buku");
    }

    public long totalTersedia(Connection c) throws SQLException {
        return Db.count(c, "SELECT COALESCE(SUM(stok_tersedia), 0) FROM buku");
    }

    static Buku map(ResultSet rs) throws SQLException {
        Buku b = new Buku();
        b.setIdBuku(rs.getInt("id_buku"));
        b.setIdKategori(rs.getInt("id_kategori"));
        b.setKodeBuku(rs.getString("kode_buku"));
        b.setJudulBuku(rs.getString("judul_buku"));
        b.setPenulis(rs.getString("penulis"));
        b.setPenerbit(rs.getString("penerbit"));
        b.setTahunTerbit(RowSupport.integer(rs, "tahun_terbit"));
        b.setIsbn(rs.getString("isbn"));
        b.setLokasiRak(rs.getString("lokasi_rak"));
        b.setStokTotal(rs.getInt("stok_total"));
        b.setStokTersedia(rs.getInt("stok_tersedia"));
        b.setKategoriNama(rs.getString("nama_kategori"));
        return b;
    }
}
