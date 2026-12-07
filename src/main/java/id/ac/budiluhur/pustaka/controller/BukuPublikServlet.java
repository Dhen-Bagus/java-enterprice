package id.ac.budiluhur.pustaka.controller;

import id.ac.budiluhur.pustaka.model.Buku;
import id.ac.budiluhur.pustaka.service.BukuService;
import id.ac.budiluhur.pustaka.util.WebUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

@WebServlet("/buku")
public class BukuPublikServlet extends BaseServlet {

    private final BukuService bukuService = new BukuService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        execute(req, resp, "/katalog", () -> {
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
            render(req, resp, "landing/buku.jsp");
        });
    }
}
