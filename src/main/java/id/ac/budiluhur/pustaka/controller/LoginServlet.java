package id.ac.budiluhur.pustaka.controller;

import id.ac.budiluhur.pustaka.model.SessionUser;
import id.ac.budiluhur.pustaka.service.AuthService;
import id.ac.budiluhur.pustaka.util.AppException;
import id.ac.budiluhur.pustaka.util.WebUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

@WebServlet("/login")
public class LoginServlet extends BaseServlet {

    private final AuthService authService = new AuthService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        if (currentUser(req) != null) {
            redirect(req, resp, currentUser(req).isPetugas() ? "/admin/dashboard" : "/mahasiswa/dashboard");
            return;
        }
        req.setAttribute("next", WebUtil.safeNext(WebUtil.param(req, "next")));
        render(req, resp, "auth/login.jsp");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String identifier = WebUtil.param(req, "identifier");
        String password = req.getParameter("password");
        String next = WebUtil.safeNext(WebUtil.param(req, "next"));
        req.setAttribute("identifier", identifier);
        try {
            SessionUser user = authService.login(identifier, password, WebUtil.clientIp(req));

            HttpSession old = req.getSession(false);
            String csrf = old == null ? null : (String) old.getAttribute(WebUtil.CSRF_ATTR);
            if (old != null) {
                old.invalidate();
            }
            HttpSession session = req.getSession(true);
            if (csrf != null) {
                session.setAttribute(WebUtil.CSRF_ATTR, csrf);
            }
            session.setAttribute(SessionUser.ATTR, user);

            if (user.isMustChangePassword()) {
                WebUtil.flash(req, "warning", "Demi keamanan, ganti password awal Anda sekarang.");
                redirect(req, resp, "/akun/password?wajib=1");
                return;
            }
            String target = user.isPetugas() ? "/admin/dashboard" : "/mahasiswa/dashboard";
            if (next != null) {
                if (user.isPetugas() && next.startsWith("/admin/")) {
                    target = next;
                } else if (user.isMahasiswa() && next.startsWith("/mahasiswa/")) {
                    target = next;
                }
            }
            redirect(req, resp, target);
        } catch (AppException e) {
            req.setAttribute("error", e.getMessage());
            req.setAttribute("next", next);
            render(req, resp, "auth/login.jsp");
        }
    }
}
