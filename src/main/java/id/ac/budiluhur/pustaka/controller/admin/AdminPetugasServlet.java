package id.ac.budiluhur.pustaka.controller.admin;

import id.ac.budiluhur.pustaka.controller.BaseServlet;
import id.ac.budiluhur.pustaka.model.Petugas;
import id.ac.budiluhur.pustaka.model.SessionUser;
import id.ac.budiluhur.pustaka.service.PetugasService;
import id.ac.budiluhur.pustaka.util.AppException;
import id.ac.budiluhur.pustaka.util.WebUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

@WebServlet(urlPatterns = {"/admin/petugas", "/admin/petugas/simpan", "/admin/petugas/reset"})
public class AdminPetugasServlet extends BaseServlet {

    private final PetugasService petugasService = new PetugasService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        execute(req, resp, "/admin/petugas", () -> {
            String q = WebUtil.param(req, "q");
            String role = WebUtil.param(req, "role");
            int page = page(req);
            int size = 10;
            long total = petugasService.hitung(q, role);
            req.setAttribute("petugasList", petugasService.cari(q, role, page, size));
            Integer edit = WebUtil.intParamOrNull(req, "edit");
            if (edit != null) {
                req.setAttribute("editPetugas", petugasService.find(edit));
            }
            req.setAttribute("q", q);
            req.setAttribute("roleDipilih", role);
            req.setAttribute("page", page);
            req.setAttribute("totalPage", (int) Math.ceil(total / (double) size));
            req.setAttribute("totalData", total);
            render(req, resp, "admin/petugas.jsp");
        });
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String path = req.getServletPath();
        execute(req, resp, "/admin/petugas", () -> {
            SessionUser actor = currentUser(req);
            Integer id = WebUtil.intParamOrNull(req, "id");
            if ("/admin/petugas/reset".equals(path)) {
                if (id == null) {
                    throw new AppException("Petugas tidak ditemukan.");
                }
                String generated = petugasService.resetPassword(id, WebUtil.param(req, "password_baru"), actor.getId());
                WebUtil.flash(req, "warning", "Password baru petugas #" + id + " : " + generated
                        + " — catat dan sampaikan sekali, lalu minta pengguna menggantinya.");
                redirect(req, resp, "/admin/petugas");
                return;
            }
            if (id == null) {
                petugasService.tambah(WebUtil.param(req, "nama"), WebUtil.param(req, "email"),
                        WebUtil.param(req, "role"), req.getParameter("password"), actor.getId());
                WebUtil.flashSuccess(req, "Petugas baru berhasil ditambahkan. Password awal wajib diganti saat login.");
            } else {
                petugasService.update(id, WebUtil.param(req, "nama"), WebUtil.param(req, "email"),
                        WebUtil.param(req, "role"), WebUtil.param(req, "status", "AKTIF"), actor.getId());
                WebUtil.flashSuccess(req, "Data petugas berhasil diperbarui.");
            }
            redirect(req, resp, "/admin/petugas");
        });
    }
}
