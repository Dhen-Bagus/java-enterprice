package id.ac.budiluhur.pustaka.filter;

import id.ac.budiluhur.pustaka.model.SessionUser;
import id.ac.budiluhur.pustaka.service.PeminjamanService;
import id.ac.budiluhur.pustaka.util.WebUtil;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

/**
 * Kontrol akses berbasis role. Identitas selalu diambil dari session,
 * tidak pernah dari parameter browser.
 */
public class AuthFilter implements Filter {

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;
        String ctx = req.getContextPath();
        String path = req.getRequestURI().substring(ctx.length());
        SessionUser user = WebUtil.currentUser(req);

        if (user == null) {
            String next = req.getRequestURI().substring(ctx.length());
            if (req.getQueryString() != null) {
                next += "?" + req.getQueryString();
            }
            resp.sendRedirect(ctx + "/login?next=" + URLEncoder.encode(next, StandardCharsets.UTF_8));
            return;
        }

        // Wajib ganti password sebelum mengakses menu lain
        if (user.isMustChangePassword() && !path.startsWith("/akun/password")
                && !path.startsWith("/logout")) {
            resp.sendRedirect(ctx + "/akun/password?wajib=1");
            return;
        }

        if (path.startsWith("/admin")) {
            if (!user.isPetugas()) {
                resp.sendRedirect(ctx + "/mahasiswa/dashboard");
                return;
            }
            if (isAdminOnly(path) && !user.isAdmin()) {
                resp.sendError(HttpServletResponse.SC_FORBIDDEN,
                        "Halaman ini hanya dapat diakses administrator.");
                return;
            }
        } else if (path.startsWith("/mahasiswa")) {
            if (!user.isMahasiswa()) {
                resp.sendRedirect(ctx + "/admin/dashboard");
                return;
            }
        }

        if (path.startsWith("/admin") || path.startsWith("/mahasiswa")) {
            // Sinkronisasi status keterlambatan secara ringan saat halaman dibuka
            try {
                new PeminjamanService().refreshTerlambat();
            } catch (Exception ignored) {
                // tidak menggagalkan request pengguna
            }
        }
        chain.doFilter(request, response);
    }

    private boolean isAdminOnly(String path) {
        return path.startsWith("/admin/petugas")
                || path.startsWith("/admin/administrator")
                || path.startsWith("/admin/pengaturan");
    }
}
