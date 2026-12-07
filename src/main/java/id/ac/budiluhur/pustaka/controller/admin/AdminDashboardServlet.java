package id.ac.budiluhur.pustaka.controller.admin;

import id.ac.budiluhur.pustaka.controller.BaseServlet;
import id.ac.budiluhur.pustaka.service.BukuService;
import id.ac.budiluhur.pustaka.service.LogService;
import id.ac.budiluhur.pustaka.service.PeminjamanService;
import id.ac.budiluhur.pustaka.service.PengembalianService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

@WebServlet("/admin/dashboard")
public class AdminDashboardServlet extends BaseServlet {

    private final BukuService bukuService = new BukuService();
    private final PeminjamanService peminjamanService = new PeminjamanService();
    private final PengembalianService pengembalianService = new PengembalianService();
    private final LogService logService = new LogService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        execute(req, resp, "/admin/dashboard", () -> {
            peminjamanService.refreshTerlambat();
            req.setAttribute("aktivitas", logService.recent(8));
            req.setAttribute("menungguPeminjaman", peminjamanService.countMenunggu());
            req.setAttribute("menungguPengembalian", pengembalianService.countMenunggu());
            req.setAttribute("peminjamanAktif", peminjamanService.countAktif());
            req.setAttribute("totalBuku", bukuService.totalJudul());
            req.setAttribute("peminjamanTerbaru", peminjamanService.cari(null, null, 1, 5));
            render(req, resp, "admin/dashboard.jsp");
        });
    }
}
