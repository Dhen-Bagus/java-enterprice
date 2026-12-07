package id.ac.budiluhur.pustaka.controller.mahasiswa;

import id.ac.budiluhur.pustaka.controller.BaseServlet;
import id.ac.budiluhur.pustaka.service.PeminjamanService;
import id.ac.budiluhur.pustaka.util.WebUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

@WebServlet("/mahasiswa/pinjam")
public class MahasiswaPinjamServlet extends BaseServlet {

    private final PeminjamanService service = new PeminjamanService();

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        execute(req, resp, "/mahasiswa/katalog", () -> {
            int idBuku = WebUtil.intParam(req, "id_buku", 0);
            int jumlah = WebUtil.intParam(req, "jumlah", 1);
            String kode = service.ajukan(currentUser(req), idBuku, jumlah,
                    WebUtil.param(req, "catatan"), WebUtil.clientIp(req));
            WebUtil.flashSuccess(req, "Pengajuan peminjaman " + kode
                    + " terkirim. Tunggu persetujuan petugas.");
            redirect(req, resp, "/mahasiswa/peminjaman");
        });
    }
}
