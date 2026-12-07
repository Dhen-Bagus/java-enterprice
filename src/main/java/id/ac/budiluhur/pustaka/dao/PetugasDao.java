package id.ac.budiluhur.pustaka.dao;

import id.ac.budiluhur.pustaka.model.Petugas;
import id.ac.budiluhur.pustaka.util.Db;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class PetugasDao {

    private static final String COLS =
            "id_petugas, nama_petugas, email_petugas, password_hash, role_petugas, "
            + "must_change_password, status_petugas, last_login_at, created_at";

    public Petugas findById(Connection c, int id) throws SQLException {
        return Db.one(c, "SELECT " + COLS + " FROM petugas WHERE id_petugas = ?", PetugasDao::map, id);
    }

    public List<Petugas> search(Connection c, String q, String role, int offset, int limit) throws SQLException {
        StringBuilder sql = new StringBuilder("SELECT " + COLS + " FROM petugas WHERE 1=1");
        List<Object> params = new ArrayList<>();
        if (q != null && !q.isBlank()) {
            sql.append(" AND (nama_petugas LIKE ? OR email_petugas LIKE ? OR CAST(id_petugas AS CHAR) LIKE ?)");
            String like = "%" + q.trim() + "%";
            params.add(like);
            params.add(like);
            params.add(like);
        }
        if (role != null && !role.isBlank()) {
            sql.append(" AND role_petugas = ?");
            params.add(role);
        }
        sql.append(" ORDER BY (role_petugas = 'ADMIN') DESC, nama_petugas ASC LIMIT ?, ?");
        params.add(offset);
        params.add(limit);
        return Db.list(c, sql.toString(), PetugasDao::map, params.toArray());
    }

    public long count(Connection c, String q, String role) throws SQLException {
        StringBuilder sql = new StringBuilder("SELECT COUNT(*) FROM petugas WHERE 1=1");
        List<Object> params = new ArrayList<>();
        if (q != null && !q.isBlank()) {
            sql.append(" AND (nama_petugas LIKE ? OR email_petugas LIKE ? OR CAST(id_petugas AS CHAR) LIKE ?)");
            String like = "%" + q.trim() + "%";
            params.add(like);
            params.add(like);
            params.add(like);
        }
        if (role != null && !role.isBlank()) {
            sql.append(" AND role_petugas = ?");
            params.add(role);
        }
        return Db.count(c, sql.toString(), params.toArray());
    }

    public List<Petugas> findAdmins(Connection c) throws SQLException {
        return Db.list(c, "SELECT " + COLS + " FROM petugas WHERE role_petugas = 'ADMIN' ORDER BY id_petugas",
                PetugasDao::map);
    }

    public int insert(Connection c, Petugas p) throws SQLException {
        long id = Db.insert(c,
                "INSERT INTO petugas (nama_petugas, email_petugas, password_hash, role_petugas, "
                + "must_change_password, status_petugas) VALUES (?, ?, ?, ?, ?, ?)",
                p.getNamaPetugas(), p.getEmailPetugas(), p.getPasswordHash(), p.getRolePetugas(),
                p.isMustChangePassword(), p.getStatusPetugas());
        return (int) id;
    }

    public void update(Connection c, Petugas p) throws SQLException {
        Db.update(c,
                "UPDATE petugas SET nama_petugas = ?, email_petugas = ?, role_petugas = ?, "
                + "status_petugas = ? WHERE id_petugas = ?",
                p.getNamaPetugas(), p.getEmailPetugas(), p.getRolePetugas(),
                p.getStatusPetugas(), p.getIdPetugas());
    }

    public void updatePassword(Connection c, int id, String hash, boolean mustChange) throws SQLException {
        Db.update(c, "UPDATE petugas SET password_hash = ?, must_change_password = ? WHERE id_petugas = ?",
                hash, mustChange, id);
    }

    public void touchLogin(Connection c, int id) throws SQLException {
        Db.update(c, "UPDATE petugas SET last_login_at = NOW() WHERE id_petugas = ?", id);
    }

    public long countAll(Connection c) throws SQLException {
        return Db.count(c, "SELECT COUNT(*) FROM petugas");
    }

    public long countByRole(Connection c, String role) throws SQLException {
        return Db.count(c, "SELECT COUNT(*) FROM petugas WHERE role_petugas = ?", role);
    }

    static Petugas map(ResultSet rs) throws SQLException {
        Petugas p = new Petugas();
        p.setIdPetugas(rs.getInt("id_petugas"));
        p.setNamaPetugas(rs.getString("nama_petugas"));
        p.setEmailPetugas(rs.getString("email_petugas"));
        p.setPasswordHash(rs.getString("password_hash"));
        p.setRolePetugas(rs.getString("role_petugas"));
        p.setMustChangePassword(rs.getBoolean("must_change_password"));
        p.setStatusPetugas(rs.getString("status_petugas"));
        p.setLastLoginAt(RowSupport.dateTime(rs, "last_login_at"));
        p.setCreatedAt(RowSupport.dateTime(rs, "created_at"));
        return p;
    }
}
