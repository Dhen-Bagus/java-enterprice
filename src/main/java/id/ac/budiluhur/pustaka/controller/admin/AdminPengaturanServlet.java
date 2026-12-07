package id.ac.budiluhur.pustaka.controller.admin;

import id.ac.budiluhur.pustaka.controller.BaseServlet;
import id.ac.budiluhur.pustaka.service.PengaturanService;
import id.ac.budiluhur.pustaka.util.WebUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@WebServlet("/admin/pengaturan")
public class AdminPengaturanServlet extends BaseServlet {

    private final PengaturanService service = new PengaturanService();

    private static final List<String> KEYS = List.of(
            "nama_perpustakaan", "universitas", "alamat", "telepon", "email",
            "jam_buka", "jam_tutup", "hari_libur", "lama_pinjam_hari",
            "maks_pinjam_buku", "denda_per_hari", "denda_maksimal");

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        execute(req, resp, "/admin/pengaturan", () -> {
            req.setAttribute("pengaturanRows", service.allRows());
            render(req, resp, "admin/pengaturan.jsp");
        });
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        execute(req, resp, "/admin/pengaturan", () -> {
            Map<String, String> values = new LinkedHashMap<>();
            for (String key : KEYS) {
                values.put(key, WebUtil.param(req, key, ""));
            }
            service.simpan(values);
            WebUtil.flashSuccess(req, "Pengaturan berhasil disimpan.");
            redirect(req, resp, "/admin/pengaturan");
        });
    }
}
