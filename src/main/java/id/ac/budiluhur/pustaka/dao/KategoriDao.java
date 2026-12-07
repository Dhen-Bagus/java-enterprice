package id.ac.budiluhur.pustaka.dao;

import id.ac.budiluhur.pustaka.model.Kategori;
import id.ac.budiluhur.pustaka.util.Db;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

public class KategoriDao {

    public List<Kategori> listAll(Connection c) throws SQLException {
        String sql = "SELECT k.id_kategori, k.nama_kategori, k.keterangan, "
                + "COUNT(b.id_buku) AS jumlah_buku "
                + "FROM kategori k LEFT JOIN buku b ON b.id_kategori = k.id_kategori "
                + "GROUP BY k.id_kategori, k.nama_kategori, k.keterangan "
                + "ORDER BY k.nama_kategori";
        return Db.list(c, sql, KategoriDao::map);
    }

    public Kategori findById(Connection c, int id) throws SQLException {
        String sql = "SELECT k.id_kategori, k.nama_kategori, k.keterangan, "
                + "COUNT(b.id_buku) AS jumlah_buku "
                + "FROM kategori k LEFT JOIN buku b ON b.id_kategori = k.id_kategori "
                + "WHERE k.id_kategori = ? GROUP BY k.id_kategori, k.nama_kategori, k.keterangan";
        return Db.one(c, sql, KategoriDao::map, id);
    }

    public boolean existsNama(Connection c, String nama, Integer excludeId) throws SQLException {
        if (excludeId == null) {
            return Db.count(c, "SELECT COUNT(*) FROM kategori WHERE nama_kategori = ?", nama) > 0;
        }
        return Db.count(c, "SELECT COUNT(*) FROM kategori WHERE nama_kategori = ? AND id_kategori <> ?",
                nama, excludeId) > 0;
    }

    public int insert(Connection c, String nama, String keterangan) throws SQLException {
        long id = Db.insert(c, "INSERT INTO kategori (nama_kategori, keterangan) VALUES (?, ?)",
                nama, keterangan);
        return (int) id;
    }

    public void update(Connection c, int id, String nama, String keterangan) throws SQLException {
        Db.update(c, "UPDATE kategori SET nama_kategori = ?, keterangan = ? WHERE id_kategori = ?",
                nama, keterangan, id);
    }

    public void delete(Connection c, int id) throws SQLException {
        Db.update(c, "DELETE FROM kategori WHERE id_kategori = ?", id);
    }

    public long countBooks(Connection c, int idKategori) throws SQLException {
        return Db.count(c, "SELECT COUNT(*) FROM buku WHERE id_kategori = ?", idKategori);
    }

    public long countAll(Connection c) throws SQLException {
        return Db.count(c, "SELECT COUNT(*) FROM kategori");
    }

    static Kategori map(ResultSet rs) throws SQLException {
        Kategori k = new Kategori();
        k.setIdKategori(rs.getInt("id_kategori"));
        k.setNamaKategori(rs.getString("nama_kategori"));
        k.setKeterangan(rs.getString("keterangan"));
        k.setJumlahBuku(rs.getInt("jumlah_buku"));
        return k;
    }
}
