package id.ac.budiluhur.pustaka.controller.admin;

import id.ac.budiluhur.pustaka.controller.BaseServlet;
import id.ac.budiluhur.pustaka.service.KategoriService;
import id.ac.budiluhur.pustaka.util.AppException;
import id.ac.budiluhur.pustaka.util.WebUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

@WebServlet(urlPatterns = {"/admin/kategori", "/admin/kategori/simpan", "/admin/kategori/hapus"})
public class AdminKategoriServlet extends BaseServlet {

    private final KategoriService kategoriService = new KategoriService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        execute(req, resp, "/admin/kategori", () -> {
            req.setAttribute("kategoriList", kategoriService.semua());
            Integer edit = WebUtil.intParamOrNull(req, "edit");
            if (edit != null) {
                req.setAttribute("editKategori", kategoriService.find(edit));
            }
            render(req, resp, "admin/kategori.jsp");
        });
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String path = req.getServletPath();
        execute(req, resp, "/admin/kategori", () -> {
            if ("/admin/kategori/hapus".equals(path)) {
                Integer id = WebUtil.intParamOrNull(req, "id");
                if (id == null) {
                    throw new AppException("Kategori tidak ditemukan.");
                }
                kategoriService.hapus(id);
                WebUtil.flashSuccess(req, "Kategori berhasil dihapus.");
            } else {
                Integer id = WebUtil.intParamOrNull(req, "id");
                kategoriService.simpan(id, WebUtil.param(req, "nama_kategori"),
                        WebUtil.param(req, "keterangan"));
                WebUtil.flashSuccess(req, id == null ? "Kategori berhasil ditambahkan." : "Kategori berhasil diperbarui.");
            }
            redirect(req, resp, "/admin/kategori");
        });
    }
}
