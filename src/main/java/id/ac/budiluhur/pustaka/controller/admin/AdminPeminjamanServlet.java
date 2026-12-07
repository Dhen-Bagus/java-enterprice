package id.ac.budiluhur.pustaka.controller.admin;

import id.ac.budiluhur.pustaka.controller.BaseServlet;
import id.ac.budiluhur.pustaka.model.Peminjaman;
import id.ac.budiluhur.pustaka.model.SessionUser;
import id.ac.budiluhur.pustaka.service.PeminjamanService;
import id.ac.budiluhur.pustaka.util.AppException;
import id.ac.budiluhur.pustaka.util.WebUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

@WebServlet(urlPatterns = {"/admin/peminjaman", "/admin/peminjaman/aksi"})
public class AdminPeminjamanServlet extends BaseServlet {

    private final PeminjamanService service = new PeminjamanService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        execute(req, resp, "/admin/peminjaman", () -> {
            service.refreshTerlambat();
            Integer id = WebUtil.intParamOrNull(req, "id");
            if (id != null) {
                Peminjaman p = service.find(id);
                if (p == null) {
                    throw new AppException("Peminjaman tidak ditemukan.");
                }
                req.setAttribute("peminjaman", p);
                render(req, resp, "admin/peminjaman-detail.jsp");
                return;
            }
            String status = WebUtil.param(req, "status");
            String q = WebUtil.param(req, "q");
            int page = page(req);
            int size = 10;
            long total = service.hitung(status, q);
            req.setAttribute("peminjamanList", service.cari(status, q, page, size));
            req.setAttribute("statusDipilih", status);
            req.setAttribute("q", q);
            req.setAttribute("page", page);
            req.setAttribute("totalPage", (int) Math.ceil(total / (double) size));
            req.setAttribute("totalData", total);
            render(req, resp, "admin/peminjaman-list.jsp");
        });
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        execute(req, resp, "/admin/peminjaman", () -> {
            SessionUser user = currentUser(req);
            Integer id = WebUtil.intParamOrNull(req, "id");
            String aksi = WebUtil.param(req, "aksi");
            if (id == null || aksi == null) {
                throw new AppException("Aksi peminjaman tidak valid.");
            }
            switch (aksi) {
                case "setujui" -> {
                    service.setujui(id, user, WebUtil.clientIp(req));
                    WebUtil.flashSuccess(req, "Peminjaman disetujui. Serahkan buku untuk mengurangi stok.");
                }
                case "tolak" -> {
                    service.tolak(id, user, WebUtil.param(req, "alasan"), WebUtil.clientIp(req));
                    WebUtil.flashSuccess(req, "Peminjaman ditolak.");
                }
                case "serahkan" -> {
                    service.serahkan(id, user, WebUtil.clientIp(req));
                    WebUtil.flashSuccess(req, "Buku telah diserahkan dan stok diperbarui.");
                }
                default -> throw new AppException("Aksi tidak dikenal.");
            }
            redirect(req, resp, "/admin/peminjaman?id=" + id);
        });
    }
}
