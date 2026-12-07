package id.ac.budiluhur.pustaka.controller.mahasiswa;

import id.ac.budiluhur.pustaka.controller.BaseServlet;
import id.ac.budiluhur.pustaka.service.BukuService;
import id.ac.budiluhur.pustaka.service.KategoriService;
import id.ac.budiluhur.pustaka.util.WebUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

@WebServlet("/mahasiswa/katalog")
public class MahasiswaKatalogServlet extends BaseServlet {

    private final BukuService bukuService = new BukuService();
    private final KategoriService kategoriService = new KategoriService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        execute(req, resp, "/mahasiswa/katalog", () -> {
            String q = WebUtil.param(req, "q");
            Integer kategori = WebUtil.intParamOrNull(req, "kategori");
            int page = page(req);
            long total = bukuService.hitung(q, kategori);
            req.setAttribute("bukuList", bukuService.cari(q, kategori, page, 12));
            req.setAttribute("kategoriList", kategoriService.semua());
            req.setAttribute("q", q);
            req.setAttribute("kategoriDipilih", kategori);
            req.setAttribute("page", page);
            req.setAttribute("totalData", total);
            req.setAttribute("totalPage", (int) Math.ceil(total / 12.0));
            render(req, resp, "mahasiswa/katalog.jsp");
        });
    }
}
