package id.ac.budiluhur.pustaka.service;

import id.ac.budiluhur.pustaka.dao.PengaturanDao;
import id.ac.budiluhur.pustaka.util.AppException;
import id.ac.budiluhur.pustaka.util.Db;
import id.ac.budiluhur.pustaka.util.ValidationUtil;

import java.util.List;
import java.util.Map;

public class PengaturanService {

    private final PengaturanDao dao = new PengaturanDao();

    public Map<String, String> all() {
        return Db.withConnection(dao::findAll);
    }

    public String get(String nama, String fallback) {
        Map<String, String> map = all();
        String v = map.get(nama);
        return (v == null || v.isBlank()) ? fallback : v;
    }

    public int getInt(String nama, int fallback) {
        try {
            return Integer.parseInt(get(nama, String.valueOf(fallback)).trim());
        } catch (NumberFormatException e) {
            return fallback;
        }
    }

    public List<id.ac.budiluhur.pustaka.model.Pengaturan> allRows() {
        return Db.withConnection(dao::findAllRows);
    }

    public void simpan(Map<String, String> values) {
        Db.tx(c -> {
            for (Map.Entry<String, String> e : values.entrySet()) {
                String nama = e.getKey();
                String nilai = ValidationUtil.trim(e.getValue());
                if (nilai == null) {
                    nilai = "";
                }
                if (nama.equals("lama_pinjam_hari") || nama.equals("maks_pinjam_buku")
                        || nama.equals("denda_per_hari") || nama.equals("denda_maksimal")) {
                    try {
                        int n = Integer.parseInt(nilai);
                        if (n < 0 || n > 1_000_000) {
                            throw new AppException("Nilai " + nama + " tidak valid.");
                        }
                    } catch (NumberFormatException ex) {
                        throw new AppException("Nilai " + nama + " harus berupa angka.");
                    }
                }
                dao.update(c, nama, nilai);
            }
            return null;
        });
    }
}
