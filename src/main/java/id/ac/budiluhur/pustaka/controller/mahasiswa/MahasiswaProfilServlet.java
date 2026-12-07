package id.ac.budiluhur.pustaka.controller.mahasiswa;

import id.ac.budiluhur.pustaka.controller.BaseServlet;
import id.ac.budiluhur.pustaka.model.Anggota;
import id.ac.budiluhur.pustaka.model.SessionUser;
import id.ac.budiluhur.pustaka.service.AnggotaService;
import id.ac.budiluhur.pustaka.util.WebUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

@WebServlet("/mahasiswa/profil")
public class MahasiswaProfilServlet extends BaseServlet {

    private final AnggotaService service = new AnggotaService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        execute(req, resp, "/mahasiswa/profil", () -> {
            SessionUser user = currentUser(req);
            req.setAttribute("anggota", service.find(user.getId()));
            render(req, resp, "mahasiswa/profil.jsp");
        });
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        execute(req, resp, "/mahasiswa/profil", () -> {
            SessionUser user = currentUser(req);
            String nama = WebUtil.param(req, "nama");
            service.updateProfil(user.getId(), nama, WebUtil.param(req, "email"),
                    WebUtil.param(req, "telepon"), WebUtil.param(req, "program_studi"),
                    WebUtil.param(req, "fakultas"));
            user.setNama(nama);
            WebUtil.flashSuccess(req, "Profil berhasil diperbarui.");
            redirect(req, resp, "/mahasiswa/profil");
        });
    }
}
