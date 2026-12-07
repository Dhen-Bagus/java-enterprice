package id.ac.budiluhur.pustaka.filter;

import id.ac.budiluhur.pustaka.util.WebUtil;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

/**
 * Menyiapkan token CSRF dan memvalidasinya pada setiap request yang mengubah data.
 */
public class CsrfFilter implements Filter {

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;
        String uri = req.getRequestURI();
        String ctx = req.getContextPath();

        if (uri.startsWith(ctx + "/assets/")) {
            chain.doFilter(request, response);
            return;
        }

        WebUtil.csrfToken(req);

        String method = req.getMethod();
        if ("POST".equalsIgnoreCase(method) || "PUT".equalsIgnoreCase(method)
                || "DELETE".equalsIgnoreCase(method) || "PATCH".equalsIgnoreCase(method)) {
            HttpSession session = req.getSession(false);
            String expected = session == null ? null : (String) session.getAttribute(WebUtil.CSRF_ATTR);
            String actual = req.getParameter("_csrf");
            if (expected == null || actual == null || !constantTimeEquals(expected, actual)) {
                resp.sendError(HttpServletResponse.SC_FORBIDDEN,
                        "Token keamanan tidak valid. Muat ulang halaman lalu coba lagi.");
                return;
            }
        }
        chain.doFilter(request, response);
    }

    private boolean constantTimeEquals(String a, String b) {
        if (a.length() != b.length()) {
            return false;
        }
        int result = 0;
        for (int i = 0; i < a.length(); i++) {
            result |= a.charAt(i) ^ b.charAt(i);
        }
        return result == 0;
    }
}
