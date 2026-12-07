package id.ac.budiluhur.pustaka.controller;

import id.ac.budiluhur.pustaka.model.Anggota;
import id.ac.budiluhur.pustaka.service.AuthService;
import id.ac.budiluhur.pustaka.util.AppException;
import id.ac.budiluhur.pustaka.util.WebUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

@WebServlet("/register")
public class RegisterServlet extends BaseServlet {

    private final AuthService authService = new AuthService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        if (currentUser(req) != null) {
            redirect(req, resp, currentUser(req).isPetugas() ? "/admin/dashboard" : "/mahasiswa/dashboard");
            return;
        }
        render(req, resp, "auth/register.jsp");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String nim = WebUtil.param(req, "nim");
        String nama = WebUtil.param(req, "nama");
        String jenis = WebUtil.param(req, "jenis");
        String universitas = WebUtil.param(req, "universitas");
        String universitasLain = WebUtil.param(req, "universitas_lain");
        String email = WebUtil.param(req, "email");
        String telepon = WebUtil.param(req, "telepon");
        String prodi = WebUtil.param(req, "program_studi");
        String fakultas = WebUtil.param(req, "fakultas");
        String password = req.getParameter("password");
        String confirm = req.getParameter("confirm");

        String univFinal = "INTERNAL".equals(jenis) ? "Universitas Budi Luhur" : universitasLain;

        try {
            Anggota a = authService.register(nim, nama, jenis, univFinal, email, telepon,
                    prodi, fakultas, password, confirm);
            WebUtil.flashSuccess(req, "Pendaftaran berhasil. Silakan masuk dengan NIM " + a.getNim() + ".");
            redirect(req, resp, "/login");
        } catch (AppException e) {
            req.setAttribute("error", e.getMessage());
            req.setAttribute("nim", nim);
            req.setAttribute("nama", nama);
            req.setAttribute("jenis", jenis);
            req.setAttribute("universitasLain", universitasLain);
            req.setAttribute("email", email);
            req.setAttribute("telepon", telepon);
            req.setAttribute("programStudi", prodi);
            req.setAttribute("fakultas", fakultas);
            render(req, resp, "auth/register.jsp");
        }
    }
}
