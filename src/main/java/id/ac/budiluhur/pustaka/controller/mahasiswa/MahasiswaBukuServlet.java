package id.ac.budiluhur.pustaka.controller.mahasiswa;

import id.ac.budiluhur.pustaka.controller.BaseServlet;
import id.ac.budiluhur.pustaka.model.Buku;
import id.ac.budiluhur.pustaka.service.BukuService;
import id.ac.budiluhur.pustaka.service.PengaturanService;
import id.ac.budiluhur.pustaka.util.WebUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

@WebServlet("/mahasiswa/buku")
public class MahasiswaBukuServlet extends BaseServlet {

    private final BukuService bukuService = new BukuService();
    private final PengaturanService pengaturanService = new PengaturanService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        execute(req, resp, "/mahasiswa/katalog", () -> {
            Integer id = WebUtil.intParamOrNull(req, "id");
            if (id == null) {
                resp.sendError(404);
                return;
            }
            Buku b = bukuService.find(id);
            if (b == null) {
                resp.sendError(404);
                return;
            }
            req.setAttribute("buku", b);
            req.setAttribute("maksPinjam", pengaturanService.getInt("maks_pinjam_buku", 3));
            req.setAttribute("lamaPinjam", pengaturanService.getInt("lama_pinjam_hari", 7));
            render(req, resp, "mahasiswa/buku.jsp");
        });
    }
}
