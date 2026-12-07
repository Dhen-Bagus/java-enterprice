package id.ac.budiluhur.pustaka.controller.admin;

import id.ac.budiluhur.pustaka.controller.BaseServlet;
import id.ac.budiluhur.pustaka.model.Buku;
import id.ac.budiluhur.pustaka.service.BukuService;
import id.ac.budiluhur.pustaka.service.KategoriService;
import id.ac.budiluhur.pustaka.util.WebUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

@WebServlet(urlPatterns = {"/admin/buku", "/admin/buku/form", "/admin/buku/simpan", "/admin/buku/hapus"})
public class AdminBukuServlet extends BaseServlet {

    private final BukuService bukuService = new BukuService();
    private final KategoriService kategoriService = new KategoriService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String path = req.getServletPath();
        execute(req, resp, "/admin/buku", () -> {
            if ("/admin/buku/form".equals(path)) {
                Integer id = WebUtil.intParamOrNull(req, "id");
                Buku b = id == null ? null : bukuService.find(id);
                req.setAttribute("buku", b);
                req.setAttribute("kategoriList", kategoriService.semua());
                render(req, resp, "admin/buku-form.jsp");
                return;
            }
            String q = WebUtil.param(req, "q");
            Integer kategori = WebUtil.intParamOrNull(req, "kategori");
            int page = page(req);
            int size = 10;
            long total = bukuService.hitung(q, kategori);
            req.setAttribute("bukuList", bukuService.cari(q, kategori, page, size));
            req.setAttribute("kategoriList", kategoriService.semua());
            req.setAttribute("q", q);
            req.setAttribute("kategoriDipilih", kategori);
            req.setAttribute("page", page);
            req.setAttribute("totalPage", (int) Math.ceil(total / (double) size));
            req.setAttribute("totalData", total);
            render(req, resp, "admin/buku-list.jsp");
        });
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String path = req.getServletPath();
        execute(req, resp, "/admin/buku", () -> {
            if ("/admin/buku/hapus".equals(path)) {
                Integer id = WebUtil.intParamOrNull(req, "id");
                if (id == null) {
                    throw new id.ac.budiluhur.pustaka.util.AppException("Buku tidak ditemukan.");
                }
                bukuService.hapus(id);
                WebUtil.flashSuccess(req, "Buku berhasil dihapus.");
                redirect(req, resp, "/admin/buku");
                return;
            }
            Integer id = WebUtil.intParamOrNull(req, "id");
            Integer kategori = WebUtil.intParamOrNull(req, "id_kategori");
            String tahunStr = WebUtil.param(req, "tahun_terbit");
            Integer tahun = (tahunStr == null || tahunStr.isBlank()) ? null : Integer.valueOf(tahunStr);
            int stok = WebUtil.intParam(req, "stok_total", 0);
            bukuService.simpan(id, kategori == null ? 0 : kategori,
                    WebUtil.param(req, "kode_buku"), WebUtil.param(req, "judul_buku"),
                    WebUtil.param(req, "penulis"), WebUtil.param(req, "penerbit"), tahun,
                    WebUtil.param(req, "isbn"), WebUtil.param(req, "lokasi_rak"), stok);
            WebUtil.flashSuccess(req, id == null ? "Buku berhasil ditambahkan." : "Buku berhasil diperbarui.");
            redirect(req, resp, "/admin/buku");
        });
    }
}
