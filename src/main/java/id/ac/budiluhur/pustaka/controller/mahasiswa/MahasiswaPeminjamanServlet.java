package id.ac.budiluhur.pustaka.controller.mahasiswa;

import id.ac.budiluhur.pustaka.controller.BaseServlet;
import id.ac.budiluhur.pustaka.model.SessionUser;
import id.ac.budiluhur.pustaka.service.PeminjamanService;
import id.ac.budiluhur.pustaka.util.WebUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

@WebServlet("/mahasiswa/peminjaman")
public class MahasiswaPeminjamanServlet extends BaseServlet {

    private final PeminjamanService service = new PeminjamanService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        execute(req, resp, "/mahasiswa/peminjaman", () -> {
            SessionUser user = currentUser(req);
            service.refreshTerlambat();
            String status = WebUtil.param(req, "status");
            int page = page(req);
            int size = 6;
            long total = service.hitungMilik(user.getId(), status);
            req.setAttribute("peminjamanList", service.milik(user.getId(), status, page, size));
            req.setAttribute("statusDipilih", status);
            req.setAttribute("page", page);
            req.setAttribute("totalPage", (int) Math.ceil(total / (double) size));
            req.setAttribute("totalData", total);
            render(req, resp, "mahasiswa/peminjaman.jsp");
        });
    }
}
