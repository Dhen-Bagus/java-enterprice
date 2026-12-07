package id.ac.budiluhur.pustaka.controller;

import id.ac.budiluhur.pustaka.model.SessionUser;
import id.ac.budiluhur.pustaka.service.AuthService;
import id.ac.budiluhur.pustaka.util.WebUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

@WebServlet("/akun/password")
public class AkunPasswordServlet extends BaseServlet {

    private final AuthService authService = new AuthService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        SessionUser user = currentUser(req);
        if (user == null) {
            redirect(req, resp, "/login");
            return;
        }
        req.setAttribute("wajib", "1".equals(WebUtil.param(req, "wajib")) || user.isMustChangePassword());
        render(req, resp, "auth/password.jsp");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        execute(req, resp, "/akun/password", () -> {
            SessionUser user = currentUser(req);
            authService.changePassword(user, req.getParameter("password_lama"),
                    req.getParameter("password_baru"), req.getParameter("confirm"));
            WebUtil.flashSuccess(req, "Password berhasil diperbarui.");
            redirect(req, resp, user.isPetugas() ? "/admin/dashboard" : "/mahasiswa/dashboard");
        });
    }
}
