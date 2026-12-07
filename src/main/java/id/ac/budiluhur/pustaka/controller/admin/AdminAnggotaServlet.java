package id.ac.budiluhur.pustaka.controller.admin;

import id.ac.budiluhur.pustaka.controller.BaseServlet;
import id.ac.budiluhur.pustaka.model.Anggota;
import id.ac.budiluhur.pustaka.service.AnggotaService;
import id.ac.budiluhur.pustaka.util.AppException;
import id.ac.budiluhur.pustaka.util.WebUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

@WebServlet(urlPatterns = {"/admin/anggota", "/admin/anggota/detail", "/admin/anggota/simpan", "/admin/anggota/status"})
public class AdminAnggotaServlet extends BaseServlet {

    private final AnggotaService anggotaService = new AnggotaService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String path = req.getServletPath();
        execute(req, resp, "/admin/anggota", () -> {
            if ("/admin/anggota/detail".equals(path)) {
                Integer id = WebUtil.intParamOrNull(req, "id");
                if (id == null) {
                    throw new AppException("Anggota tidak ditemukan.");
                }
                Anggota a = anggotaService.find(id);
                if (a == null) {
                    throw new AppException("Anggota tidak ditemukan.");
                }
                req.setAttribute("anggota", a);
                req.setAttribute("riwayat", anggotaService.riwayat(id));
                render(req, resp, "admin/anggota-detail.jsp");
                return;
            }
            String q = WebUtil.param(req, "q");
            String jenis = WebUtil.param(req, "jenis");
            int page = page(req);
            int size = 10;
            long total = anggotaService.hitung(q, jenis);
            req.setAttribute("anggotaList", anggotaService.cari(q, jenis, page, size));
            req.setAttribute("q", q);
            req.setAttribute("jenisDipilih", jenis);
            req.setAttribute("page", page);
            req.setAttribute("totalPage", (int) Math.ceil(total / (double) size));
            req.setAttribute("totalData", total);
            render(req, resp, "admin/anggota-list.jsp");
        });
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String path = req.getServletPath();
        execute(req, resp, "/admin/anggota", () -> {
            Integer id = WebUtil.intParamOrNull(req, "id");
            if (id == null) {
                throw new AppException("Anggota tidak ditemukan.");
            }
            if ("/admin/anggota/status".equals(path)) {
                anggotaService.ubahStatus(id, WebUtil.param(req, "status"));
                WebUtil.flashSuccess(req, "Status anggota diperbarui.");
                redirect(req, resp, "/admin/anggota/detail?id=" + id);
                return;
            }
            anggotaService.updateByAdmin(id, WebUtil.param(req, "nim"), WebUtil.param(req, "nama"),
                    WebUtil.param(req, "jenis"), WebUtil.param(req, "universitas"),
                    WebUtil.param(req, "program_studi"), WebUtil.param(req, "fakultas"),
                    WebUtil.param(req, "email"), WebUtil.param(req, "telepon"),
                    WebUtil.param(req, "status", "AKTIF"));
            WebUtil.flashSuccess(req, "Data anggota berhasil diperbarui.");
            redirect(req, resp, "/admin/anggota/detail?id=" + id);
        });
    }
}
