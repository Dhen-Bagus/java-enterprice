package id.ac.budiluhur.pustaka.dao;

import id.ac.budiluhur.pustaka.model.Anggota;
import id.ac.budiluhur.pustaka.util.Db;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class AnggotaDao {

    private static final String COLS =
            "id_anggota, nim, nama_anggota, universitas, jenis_anggota, program_studi, fakultas, "
            + "email, no_telepon, password_hash, tanggal_daftar, status_anggota, last_login_at, created_at";

    public Anggota findById(Connection c, int id) throws SQLException {
        return Db.one(c, "SELECT " + COLS + " FROM anggota WHERE id_anggota = ?", AnggotaDao::map, id);
    }

    public Anggota findByNim(Connection c, String nim) throws SQLException {
        return Db.one(c, "SELECT " + COLS + " FROM anggota WHERE nim = ?", AnggotaDao::map, nim);
    }

    public boolean existsNim(Connection c, String nim, Integer excludeId) throws SQLException {
        if (excludeId == null) {
            return Db.count(c, "SELECT COUNT(*) FROM anggota WHERE nim = ?", nim) > 0;
        }
        return Db.count(c, "SELECT COUNT(*) FROM anggota WHERE nim = ? AND id_anggota <> ?", nim, excludeId) > 0;
    }

    public List<Anggota> search(Connection c, String q, String jenis, int offset, int limit) throws SQLException {
        StringBuilder sql = new StringBuilder("SELECT " + COLS + " FROM anggota WHERE 1=1");
        List<Object> params = new ArrayList<>();
        appendFilter(sql, params, q, jenis);
        sql.append(" ORDER BY nama_anggota ASC LIMIT ?, ?");
        params.add(offset);
        params.add(limit);
        return Db.list(c, sql.toString(), AnggotaDao::map, params.toArray());
    }

    public long count(Connection c, String q, String jenis) throws SQLException {
        StringBuilder sql = new StringBuilder("SELECT COUNT(*) FROM anggota WHERE 1=1");
        List<Object> params = new ArrayList<>();
        appendFilter(sql, params, q, jenis);
        return Db.count(c, sql.toString(), params.toArray());
    }

    private void appendFilter(StringBuilder sql, List<Object> params, String q, String jenis) {
        if (q != null && !q.isBlank()) {
            sql.append(" AND (nim LIKE ? OR nama_anggota LIKE ? OR universitas LIKE ?)");
            String like = "%" + q.trim() + "%";
            params.add(like);
            params.add(like);
            params.add(like);
        }
        if (jenis != null && !jenis.isBlank()) {
            sql.append(" AND jenis_anggota = ?");
            params.add(jenis);
        }
    }

    public int insert(Connection c, Anggota a) throws SQLException {
        long id = Db.insert(c,
                "INSERT INTO anggota (nim, nama_anggota, universitas, jenis_anggota, program_studi, "
                + "fakultas, email, no_telepon, password_hash, tanggal_daftar, status_anggota) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)",
                a.getNim(), a.getNamaAnggota(), a.getUniversitas(), a.getJenisAnggota(),
                a.getProgramStudi(), a.getFakultas(), a.getEmail(), a.getNoTelepon(),
                a.getPasswordHash(), a.getTanggalDaftar(), a.getStatusAnggota());
        return (int) id;
    }

    public void updateByAdmin(Connection c, Anggota a) throws SQLException {
        Db.update(c,
                "UPDATE anggota SET nim = ?, nama_anggota = ?, universitas = ?, jenis_anggota = ?, "
                + "program_studi = ?, fakultas = ?, email = ?, no_telepon = ?, status_anggota = ? "
                + "WHERE id_anggota = ?",
                a.getNim(), a.getNamaAnggota(), a.getUniversitas(), a.getJenisAnggota(),
                a.getProgramStudi(), a.getFakultas(), a.getEmail(), a.getNoTelepon(),
                a.getStatusAnggota(), a.getIdAnggota());
    }

    public void updateProfile(Connection c, int id, String nama, String email, String telepon,
                              String programStudi, String fakultas) throws SQLException {
        Db.update(c,
                "UPDATE anggota SET nama_anggota = ?, email = ?, no_telepon = ?, "
                + "program_studi = ?, fakultas = ? WHERE id_anggota = ?",
                nama, email, telepon, programStudi, fakultas, id);
    }

    public void updatePassword(Connection c, int id, String hash) throws SQLException {
        Db.update(c, "UPDATE anggota SET password_hash = ? WHERE id_anggota = ?", hash, id);
    }

    public void updateStatus(Connection c, int id, String status) throws SQLException {
        Db.update(c, "UPDATE anggota SET status_anggota = ? WHERE id_anggota = ?", status, id);
    }

    public void touchLogin(Connection c, int id) throws SQLException {
        Db.update(c, "UPDATE anggota SET last_login_at = NOW() WHERE id_anggota = ?", id);
    }

    public long countAll(Connection c) throws SQLException {
        return Db.count(c, "SELECT COUNT(*) FROM anggota");
    }

    public long countByJenis(Connection c, String jenis) throws SQLException {
        return Db.count(c, "SELECT COUNT(*) FROM anggota WHERE jenis_anggota = ?", jenis);
    }

    static Anggota map(ResultSet rs) throws SQLException {
        Anggota a = new Anggota();
        a.setIdAnggota(rs.getInt("id_anggota"));
        a.setNim(rs.getString("nim"));
        a.setNamaAnggota(rs.getString("nama_anggota"));
        a.setUniversitas(rs.getString("universitas"));
        a.setJenisAnggota(rs.getString("jenis_anggota"));
        a.setProgramStudi(rs.getString("program_studi"));
        a.setFakultas(rs.getString("fakultas"));
        a.setEmail(rs.getString("email"));
        a.setNoTelepon(rs.getString("no_telepon"));
        a.setPasswordHash(rs.getString("password_hash"));
        a.setTanggalDaftar(RowSupport.date(rs, "tanggal_daftar"));
        a.setStatusAnggota(rs.getString("status_anggota"));
        a.setLastLoginAt(RowSupport.dateTime(rs, "last_login_at"));
        a.setCreatedAt(RowSupport.dateTime(rs, "created_at"));
        return a;
    }
}
