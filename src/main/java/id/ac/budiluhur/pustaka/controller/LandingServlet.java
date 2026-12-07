package id.ac.budiluhur.pustaka.controller;

import id.ac.budiluhur.pustaka.service.AnggotaService;
import id.ac.budiluhur.pustaka.service.BukuService;
import id.ac.budiluhur.pustaka.service.KategoriService;
import id.ac.budiluhur.pustaka.service.PengaturanService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

@WebServlet(urlPatterns = {"", "/beranda"})
public class LandingServlet extends BaseServlet {

    private final BukuService bukuService = new BukuService();
    private final KategoriService kategoriService = new KategoriService();
    private final AnggotaService anggotaService = new AnggotaService();
    private final PengaturanService pengaturanService = new PengaturanService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        execute(req, resp, "/", () -> {
            if (currentUser(req) != null) {
                redirect(req, resp, currentUser(req).isPetugas() ? "/admin/dashboard" : "/mahasiswa/dashboard");
                return;
            }
            req.setAttribute("bukuPilihan", bukuService.populer(4));
            req.setAttribute("kategoriList", kategoriService.semua());
            req.setAttribute("pengaturan", pengaturanService.all());
            req.setAttribute("totalJudul", bukuService.totalJudul());
            req.setAttribute("totalStok", bukuService.totalStok());
            req.setAttribute("totalAnggota", anggotaService.total());
            render(req, resp, "landing/index.jsp");
        });
    }
}
