package id.ac.budiluhur.pustaka.controller.admin;

import id.ac.budiluhur.pustaka.controller.BaseServlet;
import id.ac.budiluhur.pustaka.service.LaporanExportService;
import id.ac.budiluhur.pustaka.service.LaporanService;
import id.ac.budiluhur.pustaka.util.WebUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.List;
import java.util.Map;

@WebServlet(urlPatterns = {"/admin/laporan", "/admin/laporan/export"})
public class AdminLaporanServlet extends BaseServlet {

    private final LaporanService laporanService = new LaporanService();
    private final LaporanExportService exportService = new LaporanExportService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String path = req.getServletPath();
        execute(req, resp, "/admin/laporan", () -> {
            Map<String, Object> ringkasan = laporanService.ringkasan();
            List<Map<String, Object>> populer = laporanService.bukuPopuler(5);
            List<Map<String, Object>> kategori = laporanService.kategori();
            List<Map<String, Object>> tren = laporanService.trenBulanan(6);
            List<Map<String, Object>> transaksi = laporanService.transaksiTerbaru(15);

            if ("/admin/laporan/export".equals(path)) {
                String format = WebUtil.param(req, "format", "pdf");
                if ("xlsx".equalsIgnoreCase(format)) {
                    exportService.writeXlsx(resp, ringkasan, populer, kategori, tren, transaksi);
                } else {
                    exportService.writePdf(resp, ringkasan, populer, kategori, tren, transaksi);
                }
                return;
            }

            req.setAttribute("ringkasan", ringkasan);
            req.setAttribute("populer", populer);
            req.setAttribute("kategori", kategori);
            req.setAttribute("tren", tren);
            req.setAttribute("transaksi", transaksi);
            req.setAttribute("perStatus", laporanService.perStatus());
            render(req, resp, "admin/laporan.jsp");
        });
    }
}
