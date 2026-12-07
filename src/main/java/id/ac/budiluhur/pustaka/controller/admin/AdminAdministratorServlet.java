package id.ac.budiluhur.pustaka.controller.admin;

import id.ac.budiluhur.pustaka.controller.BaseServlet;
import id.ac.budiluhur.pustaka.model.SessionUser;
import id.ac.budiluhur.pustaka.service.PetugasService;
import id.ac.budiluhur.pustaka.util.AppException;
import id.ac.budiluhur.pustaka.util.WebUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

@WebServlet(urlPatterns = {"/admin/administrator", "/admin/administrator/simpan", "/admin/administrator/reset"})
public class AdminAdministratorServlet extends BaseServlet {

    private final PetugasService petugasService = new PetugasService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        execute(req, resp, "/admin/administrator", () -> {
            String q = WebUtil.param(req, "q");
            int page = page(req);
            int size = 10;
            long total = petugasService.hitung(q, "ADMIN");
            req.setAttribute("adminList", petugasService.cari(q, "ADMIN", page, size));
            Integer edit = WebUtil.intParamOrNull(req, "edit");
            if (edit != null) {
                req.setAttribute("editAdmin", petugasService.find(edit));
            }
            req.setAttribute("q", q);
            req.setAttribute("page", page);
            req.setAttribute("totalPage", (int) Math.ceil(total / (double) size));
            req.setAttribute("totalData", total);
            render(req, resp, "admin/administrator.jsp");
        });
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String path = req.getServletPath();
        execute(req, resp, "/admin/administrator", () -> {
            SessionUser actor = currentUser(req);
            Integer id = WebUtil.intParamOrNull(req, "id");
            if ("/admin/administrator/reset".equals(path)) {
                if (id == null) {
                    throw new AppException("Administrator tidak ditemukan.");
                }
                String generated = petugasService.resetPassword(id, WebUtil.param(req, "password_baru"), actor.getId());
                WebUtil.flash(req, "warning", "Password baru administrator #" + id + " : " + generated
                        + " — catat dan sampaikan sekali.");
                redirect(req, resp, "/admin/administrator");
                return;
            }
            if (id == null) {
                petugasService.tambah(WebUtil.param(req, "nama"), WebUtil.param(req, "email"),
                        "ADMIN", req.getParameter("password"), actor.getId());
                WebUtil.flashSuccess(req, "Administrator baru berhasil dibuat.");
            } else {
                petugasService.update(id, WebUtil.param(req, "nama"), WebUtil.param(req, "email"),
                        "ADMIN", WebUtil.param(req, "status", "AKTIF"), actor.getId());
                WebUtil.flashSuccess(req, "Data administrator berhasil diperbarui.");
            }
            redirect(req, resp, "/admin/administrator");
        });
    }
}
