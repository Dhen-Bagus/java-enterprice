package id.ac.budiluhur.pustaka.controller;

import id.ac.budiluhur.pustaka.model.SessionUser;
import id.ac.budiluhur.pustaka.util.AppException;
import id.ac.budiluhur.pustaka.util.WebUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

public abstract class BaseServlet extends HttpServlet {

    @FunctionalInterface
    protected interface Action {
        void run() throws Exception;
    }

    protected SessionUser currentUser(HttpServletRequest req) {
        return WebUtil.currentUser(req);
    }

    protected void render(HttpServletRequest req, HttpServletResponse resp, String view)
            throws ServletException, IOException {
        req.setAttribute("ctx", req.getContextPath());
        req.setAttribute("currentUser", WebUtil.currentUser(req));
        req.setAttribute("csrfToken", WebUtil.csrfToken(req));
        req.getRequestDispatcher("/WEB-INF/views/" + view).forward(req, resp);
    }

    protected int page(HttpServletRequest req) {
        int p = WebUtil.intParam(req, "page", 1);
        return Math.max(1, p);
    }

    protected int perPage(HttpServletRequest req) {
        int p = WebUtil.intParam(req, "perPage", 10);
        if (p < 5 || p > 100) {
            return 10;
        }
        return p;
    }

    protected void redirect(HttpServletRequest req, HttpServletResponse resp, String path) throws IOException {
        resp.sendRedirect(req.getContextPath() + path);
    }

    /**
     * Menjalankan aksi dengan penanganan error seragam.
     * Bila gagal, pengguna dikembalikan ke halaman fallback dengan pesan.
     */
    protected void execute(HttpServletRequest req, HttpServletResponse resp, String fallback, Action action)
            throws IOException, ServletException {
        try {
            action.run();
        } catch (AppException e) {
            // Validasi bisnis bukan error sistem: catat pesan tanpa stack trace.
            getServletContext().log("Permintaan ditolak pada " + req.getRequestURI() + " : " + e.getMessage());
            WebUtil.flashError(req, e.getMessage());
            resp.sendRedirect(req.getContextPath() + fallback);
        } catch (Exception e) {
            getServletContext().log("Kesalahan tak terduga pada " + req.getRequestURI(), e);
            WebUtil.flashError(req, "Terjadi kesalahan sistem. Silakan coba lagi.");
            resp.sendRedirect(req.getContextPath() + fallback);
        }
    }

    protected void execute(HttpServletRequest req, HttpServletResponse resp, Action action)
            throws IOException, ServletException {
        execute(req, resp, "/", action);
    }
}
