package id.ac.budiluhur.pustaka.service;

import id.ac.budiluhur.pustaka.dao.LaporanDao;
import id.ac.budiluhur.pustaka.model.Peminjaman;
import id.ac.budiluhur.pustaka.util.Db;

import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class LaporanService {

    private final LaporanDao dao = new LaporanDao();

    public Map<String, Object> ringkasan() {
        return Db.withConnection(dao::ringkasan);
    }

    public List<Map<String, Object>> perStatus() {
        return Db.withConnection(dao::peminjamanPerStatus);
    }

    public List<Map<String, Object>> bukuPopuler(int limit) {
        return Db.withConnection(c -> dao.bukuPopuler(c, limit));
    }

    public List<Map<String, Object>> kategori() {
        return Db.withConnection(dao::distribusiKategori);
    }

    public List<Map<String, Object>> trenBulanan(int bulan) {
        List<Map<String, Object>> raw = Db.withConnection(c -> dao.trenBulanan(c, bulan));
        Map<String, Long> byMonth = new HashMap<>();
        for (Map<String, Object> row : raw) {
            Object key = row.get("bulan");
            Object value = row.get("jumlah");
            if (key != null && value instanceof Number n) {
                byMonth.put(String.valueOf(key), n.longValue());
            }
        }
        List<Map<String, Object>> result = new ArrayList<>();
        YearMonth start = YearMonth.now().minusMonths(Math.max(0, bulan - 1L));
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("MMM yy", new Locale("id", "ID"));
        for (int i = 0; i < bulan; i++) {
            YearMonth ym = start.plusMonths(i);
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("bulan", ym.format(fmt));
            row.put("jumlah", byMonth.getOrDefault(ym.toString(), 0L));
            result.add(row);
        }
        return result;
    }

    public List<Map<String, Object>> transaksiTerbaru(int limit) {
        return Db.withConnection(c -> dao.transaksiTerbaru(c, limit));
    }

    public List<Peminjaman> riwayat(int limit) {
        return Db.withConnection(c -> new id.ac.budiluhur.pustaka.dao.PeminjamanDao()
                .list(c, null, null, null, 0, limit));
    }
}
