package id.ac.budiluhur.pustaka.service;

import id.ac.budiluhur.pustaka.dao.LogDao;
import id.ac.budiluhur.pustaka.model.LogAktivitas;
import id.ac.budiluhur.pustaka.util.Db;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

public class LogService {

    private final LogDao dao = new LogDao();

    public void record(Connection c, String aktorTipe, Integer idAktor, String aksi, String entitas,
                       Integer idEntitas, String deskripsi, String ip) {
        try {
            dao.insert(c, aktorTipe, idAktor, aksi, entitas, idEntitas, deskripsi, ip);
        } catch (SQLException e) {
            // Log tidak boleh menggagalkan transaksi bisnis utama
            System.err.println("Gagal menulis log aktivitas: " + e.getMessage());
        }
    }

    public void record(String aktorTipe, Integer idAktor, String aksi, String entitas,
                       Integer idEntitas, String deskripsi, String ip) {
        Db.withConnection(c -> {
            dao.insert(c, aktorTipe, idAktor, aksi, entitas, idEntitas, deskripsi, ip);
            return null;
        });
    }

    public List<LogAktivitas> recent(int limit) {
        return Db.withConnection(c -> dao.recent(c, limit));
    }

    public long total() {
        return Db.withConnection(dao::countAll);
    }
}
