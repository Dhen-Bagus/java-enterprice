package id.ac.budiluhur.pustaka.controller.mahasiswa;

import id.ac.budiluhur.pustaka.controller.BaseServlet;
import id.ac.budiluhur.pustaka.model.Peminjaman;
import id.ac.budiluhur.pustaka.model.SessionUser;
import id.ac.budiluhur.pustaka.service.PeminjamanService;
import id.ac.budiluhur.pustaka.service.PengembalianService;
import id.ac.budiluhur.pustaka.util.WebUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;

@WebServlet("/mahasiswa/pengembalian")
public class MahasiswaPengembalianServlet extends BaseServlet {

    private final PengembalianService service = new PengembalianService();
    private final PeminjamanService peminjamanService = new PeminjamanService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        execute(req, resp, "/mahasiswa/pengembalian", () -> {
            SessionUser user = currentUser(req);
            int page = page(req);
            int size = 6;
            long total = service.hitungMilik(user.getId());
            req.setAttribute("pengembalianList", service.milik(user.getId(), page, size));
            req.setAttribute("page", page);
            req.setAttribute("totalPage", (int) Math.ceil(total / (double) size));
            req.setAttribute("totalData", total);
            render(req, resp, "mahasiswa/pengembalian.jsp");
        });
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        execute(req, resp, "/mahasiswa/peminjaman", () -> {
            SessionUser user = currentUser(req);
            int idPeminjaman = WebUtil.intParam(req, "id_peminjaman", 0);
            Peminjaman p = peminjamanService.findMilik(idPeminjaman, user.getId());
            Map<Integer, Integer> qty = new LinkedHashMap<>();
            for (var d : p.getDetails()) {
                String value = WebUtil.param(req, "qty_" + d.getIdDetail(), "0");
                int n = 0;
                try {
                    n = Integer.parseInt(value);
                } catch (NumberFormatException e) {
                    throw new id.ac.budiluhur.pustaka.util.AppException("Jumlah pengembalian harus berupa angka.");
                }
                qty.put(d.getIdDetail(), n);
            }
            String kode = service.ajukan(user, idPeminjaman, qty,
                    WebUtil.param(req, "catatan"), WebUtil.clientIp(req));
            WebUtil.flashSuccess(req, "Pengajuan pengembalian " + kode
                    + " terkirim. Petugas akan memeriksa buku Anda.");
            redirect(req, resp, "/mahasiswa/pengembalian");
        });
    }
}
