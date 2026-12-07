package id.ac.budiluhur.pustaka.dao;

import id.ac.budiluhur.pustaka.model.Pengaturan;
import id.ac.budiluhur.pustaka.util.Db;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class PengaturanDao {

    public Map<String, String> findAll(Connection c) throws SQLException {
        List<Pengaturan> rows = Db.list(c,
                "SELECT nama_pengaturan, nilai, keterangan FROM pengaturan ORDER BY nama_pengaturan",
                PengaturanDao::map);
        Map<String, String> map = new LinkedHashMap<>();
        for (Pengaturan p : rows) {
            map.put(p.getNamaPengaturan(), p.getNilai());
        }
        return map;
    }

    public List<Pengaturan> findAllRows(Connection c) throws SQLException {
        return Db.list(c,
                "SELECT nama_pengaturan, nilai, keterangan FROM pengaturan ORDER BY nama_pengaturan",
                PengaturanDao::map);
    }

    public void update(Connection c, String nama, String nilai) throws SQLException {
        Db.update(c, "UPDATE pengaturan SET nilai = ? WHERE nama_pengaturan = ?", nilai, nama);
    }

    static Pengaturan map(java.sql.ResultSet rs) throws SQLException {
        Pengaturan p = new Pengaturan();
        p.setNamaPengaturan(rs.getString("nama_pengaturan"));
        p.setNilai(rs.getString("nilai"));
        p.setKeterangan(rs.getString("keterangan"));
        return p;
    }
}
