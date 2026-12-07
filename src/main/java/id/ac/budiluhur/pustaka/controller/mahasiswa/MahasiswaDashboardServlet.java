package id.ac.budiluhur.pustaka.controller.mahasiswa;

import id.ac.budiluhur.pustaka.controller.BaseServlet;
import id.ac.budiluhur.pustaka.model.SessionUser;
import id.ac.budiluhur.pustaka.service.AnggotaService;
import id.ac.budiluhur.pustaka.service.BukuService;
import id.ac.budiluhur.pustaka.service.KategoriService;
import id.ac.budiluhur.pustaka.service.PeminjamanService;
import id.ac.budiluhur.pustaka.service.PengaturanService;
import id.ac.budiluhur.pustaka.service.PengembalianService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

@WebServlet("/mahasiswa/dashboard")
public class MahasiswaDashboardServlet extends BaseServlet {

    private final BukuService bukuService = new BukuService();
    private final KategoriService kategoriService = new KategoriService();
    private final PeminjamanService peminjamanService = new PeminjamanService();
    private final PengembalianService pengembalianService = new PengembalianService();
    private final PengaturanService pengaturanService = new PengaturanService();
    private final AnggotaService anggotaService = new AnggotaService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        execute(req, resp, "/mahasiswa/dashboard", () -> {
            SessionUser user = currentUser(req);
            peminjamanService.refreshTerlambat();
            req.setAttribute("anggota", anggotaService.find(user.getId()));
            req.setAttribute("bukuPopuler", bukuService.populer(4));
            req.setAttribute("kategoriList", kategoriService.semua());
            req.setAttribute("peminjamanAktif", peminjamanService.milik(user.getId(), "AKTIF", 1, 5));
            req.setAttribute("riwayat", peminjamanService.milik(user.getId(), null, 1, 5));
            req.setAttribute("pengembalianList", pengembalianService.milik(user.getId(), 1, 5));
            req.setAttribute("sisaPinjaman", peminjamanService.sisaPinjaman(user.getId()));
            req.setAttribute("maksPinjam", pengaturanService.getInt("maks_pinjam_buku", 3));
            req.setAttribute("lamaPinjam", pengaturanService.getInt("lama_pinjam_hari", 7));
            req.setAttribute("pengaturan", pengaturanService.all());
            render(req, resp, "mahasiswa/dashboard.jsp");
        });
    }
}
