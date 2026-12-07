package id.ac.budiluhur.pustaka.util;

import id.ac.budiluhur.pustaka.model.SessionUser;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.security.SecureRandom;
import java.util.HexFormat;

public final class WebUtil {

    public static final String FLASH_ATTR = "flash";
    public static final String CSRF_ATTR = "csrfToken";

    private static final SecureRandom RANDOM = new SecureRandom();

    private WebUtil() {
    }

    public static String param(HttpServletRequest req, String name) {
        String v = req.getParameter(name);
        return v == null ? null : v.trim();
    }

    public static String param(HttpServletRequest req, String name, String def) {
        String v = param(req, name);
        return (v == null || v.isEmpty()) ? def : v;
    }

    public static int intParam(HttpServletRequest req, String name, int def) {
        return ValidationUtil.toInt(param(req, name, String.valueOf(def)), def);
    }

    public static Integer intParamOrNull(HttpServletRequest req, String name) {
        String v = param(req, name);
        return v == null || v.isEmpty() ? null : ValidationUtil.toInteger(v);
    }

    public static boolean boolParam(HttpServletRequest req, String name) {
        String v = param(req, name);
        return "1".equals(v) || "true".equalsIgnoreCase(v) || "on".equalsIgnoreCase(v);
    }

    public static SessionUser currentUser(HttpServletRequest req) {
        HttpSession session = req.getSession(false);
        if (session == null) {
            return null;
        }
        Object u = session.getAttribute(SessionUser.ATTR);
        return u instanceof SessionUser su ? su : null;
    }

    public static String csrfToken(HttpServletRequest req) {
        HttpSession session = req.getSession(true);
        String token = (String) session.getAttribute(CSRF_ATTR);
        if (token == null) {
            byte[] bytes = new byte[24];
            RANDOM.nextBytes(bytes);
            token = HexFormat.of().formatHex(bytes);
            session.setAttribute(CSRF_ATTR, token);
        }
        return token;
    }

    public static void flash(HttpServletRequest req, String type, String message) {
        FlashMessage fm = new FlashMessage(type, message);
        req.getSession(true).setAttribute(FLASH_ATTR, fm);
    }

    public static void flashSuccess(HttpServletRequest req, String message) {
        flash(req, "success", message);
    }

    public static void flashError(HttpServletRequest req, String message) {
        flash(req, "danger", message);
    }

    public static void redirect(HttpServletRequest req, HttpServletResponse resp, String path) throws IOException {
        resp.sendRedirect(req.getContextPath() + path);
    }

    public static String clientIp(HttpServletRequest req) {
        String xff = req.getHeader("X-Forwarded-For");
        if (xff != null && !xff.isBlank()) {
            return xff.split(",")[0].trim();
        }
        return req.getRemoteAddr();
    }

    public static String safeNext(String next) {
        if (next == null || next.isBlank()) {
            return null;
        }
        if (!next.startsWith("/") || next.startsWith("//") || next.contains("..")) {
            return null;
        }
        return next;
    }
}
