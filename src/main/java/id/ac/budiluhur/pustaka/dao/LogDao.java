package id.ac.budiluhur.pustaka.dao;

import id.ac.budiluhur.pustaka.model.LogAktivitas;
import id.ac.budiluhur.pustaka.util.Db;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

public class LogDao {

    public void insert(Connection c, String aktorTipe, Integer idAktor, String aksi, String entitas,
                       Integer idEntitas, String deskripsi, String ip) throws SQLException {
        Db.insert(c,
                "INSERT INTO log_aktivitas (aktor_tipe, id_aktor, aksi, entitas, id_entitas, deskripsi, ip_address) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)",
                aktorTipe, idAktor, aksi, entitas, idEntitas, deskripsi, ip);
    }

    public List<LogAktivitas> recent(Connection c, int limit) throws SQLException {
        String sql = "SELECT l.*, COALESCE(pt.nama_petugas, a.nama_anggota) AS nama_aktor "
                + "FROM log_aktivitas l "
                + "LEFT JOIN petugas pt ON l.aktor_tipe = 'PETUGAS' AND pt.id_petugas = l.id_aktor "
                + "LEFT JOIN anggota a ON l.aktor_tipe = 'ANGGOTA' AND a.id_anggota = l.id_aktor "
                + "ORDER BY l.id_log DESC LIMIT ?";
        return Db.list(c, sql, LogDao::map, limit);
    }

    public long countAll(Connection c) throws SQLException {
        return Db.count(c, "SELECT COUNT(*) FROM log_aktivitas");
    }

    static LogAktivitas map(ResultSet rs) throws SQLException {
        LogAktivitas l = new LogAktivitas();
        l.setIdLog(rs.getLong("id_log"));
        l.setAktorTipe(rs.getString("aktor_tipe"));
        l.setIdAktor(RowSupport.integer(rs, "id_aktor"));
        l.setAksi(rs.getString("aksi"));
        l.setEntitas(rs.getString("entitas"));
        l.setIdEntitas(RowSupport.integer(rs, "id_entitas"));
        l.setDeskripsi(rs.getString("deskripsi"));
        l.setIpAddress(rs.getString("ip_address"));
        l.setCreatedAt(RowSupport.dateTime(rs, "created_at"));
        l.setNamaAktor(rs.getString("nama_aktor"));
        return l;
    }
}
