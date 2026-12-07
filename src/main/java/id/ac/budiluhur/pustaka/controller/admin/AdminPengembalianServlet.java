package id.ac.budiluhur.pustaka.controller.admin;

import id.ac.budiluhur.pustaka.controller.BaseServlet;
import id.ac.budiluhur.pustaka.model.DetailPengembalian;
import id.ac.budiluhur.pustaka.model.Pengembalian;
import id.ac.budiluhur.pustaka.model.SessionUser;
import id.ac.budiluhur.pustaka.service.PeminjamanService;
import id.ac.budiluhur.pustaka.service.PengembalianService;
import id.ac.budiluhur.pustaka.util.AppException;
import id.ac.budiluhur.pustaka.util.WebUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;

@WebServlet(urlPatterns = {"/admin/pengembalian", "/admin/pengembalian/proses",
        "/admin/pengembalian/konfirmasi", "/admin/pengembalian/tolak"})
public class AdminPengembalianServlet extends BaseServlet {

    private final PengembalianService service = new PengembalianService();
    private final PeminjamanService peminjamanService = new PeminjamanService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String path = req.getServletPath();
        execute(req, resp, "/admin/pengembalian", () -> {
            if ("/admin/pengembalian/proses".equals(path)) {
                Integer id = WebUtil.intParamOrNull(req, "id");
                if (id == null) {
                    throw new AppException("Pengembalian tidak ditemukan.");
                }
                Pengembalian g = service.find(id);
                if (g == null) {
                    throw new AppException("Pengembalian tidak ditemukan.");
                }
                req.setAttribute("pengembalian", g);
                req.setAttribute("peminjaman", peminjamanService.find(g.getIdPeminjaman()));
                render(req, resp, "admin/pengembalian-proses.jsp");
                return;
            }
            String status = WebUtil.param(req, "status");
            String q = WebUtil.param(req, "q");
            int page = page(req);
            int size = 10;
            long total = service.hitung(status, q);
            req.setAttribute("pengembalianList", service.cari(status, q, page, size));
            req.setAttribute("statusDipilih", status);
            req.setAttribute("q", q);
            req.setAttribute("page", page);
            req.setAttribute("totalPage", (int) Math.ceil(total / (double) size));
            req.setAttribute("totalData", total);
            req.setAttribute("jumlahMenunggu", service.countMenunggu());
            render(req, resp, "admin/pengembalian-list.jsp");
        });
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String path = req.getServletPath();
        execute(req, resp, "/admin/pengembalian", () -> {
            SessionUser petugas = currentUser(req);
            Integer id = WebUtil.intParamOrNull(req, "id");
            if (id == null) {
                throw new AppException("Pengembalian tidak ditemukan.");
            }
            if ("/admin/pengembalian/tolak".equals(path)) {
                service.tolak(id, petugas, WebUtil.param(req, "alasan"), WebUtil.clientIp(req));
                WebUtil.flashSuccess(req, "Pengembalian ditolak. Stok tidak berubah.");
                redirect(req, resp, "/admin/pengembalian");
                return;
            }
            Pengembalian g = service.find(id);
            if (g == null) {
                throw new AppException("Pengembalian tidak ditemukan.");
            }
            Map<Integer, Integer> diterima = new LinkedHashMap<>();
            Map<Integer, String> kondisi = new LinkedHashMap<>();
            for (DetailPengembalian d : g.getDetails()) {
                String v = WebUtil.param(req, "diterima_" + d.getIdDetailPengembalian(), "0");
                int jumlah;
                try {
                    jumlah = Integer.parseInt(v);
                } catch (NumberFormatException e) {
                    throw new AppException("Jumlah diterima harus berupa angka.");
                }
                diterima.put(d.getIdDetailPengembalian(), jumlah);
                kondisi.put(d.getIdDetailPengembalian(),
                        WebUtil.param(req, "kondisi_" + d.getIdDetailPengembalian(), "BAIK"));
            }
            String status = service.konfirmasi(id, petugas, diterima, kondisi,
                    WebUtil.param(req, "catatan"), WebUtil.clientIp(req));
            WebUtil.flashSuccess(req, "Pengembalian dikonfirmasi (status: " + status
                    + "). Stok bertambah sesuai jumlah diterima.");
            redirect(req, resp, "/admin/pengembalian");
        });
    }
}
