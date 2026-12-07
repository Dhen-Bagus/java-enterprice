package id.ac.budiluhur.pustaka.util;

import java.math.BigDecimal;

public final class ValidationUtil {

    private ValidationUtil() {
    }

    public static boolean isBlank(String s) {
        return s == null || s.trim().isEmpty();
    }

    public static String trim(String s) {
        return s == null ? null : s.trim();
    }

    public static String nullIfBlank(String s) {
        return isBlank(s) ? null : s.trim();
    }

    public static boolean isEmail(String s) {
        return s != null && s.matches("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    }

    public static boolean isNomorTelepon(String s) {
        return s != null && s.matches("^[0-9+()\\-\\s]{6,20}$");
    }

    public static boolean isNim(String s) {
        return s != null && s.matches("^[A-Za-z0-9.\\-]{3,20}$");
    }

    public static boolean isKodeBuku(String s) {
        return s != null && s.matches("^[A-Za-z0-9._\\-]{1,30}$");
    }

    public static int toInt(String s, int def) {
        try {
            return Integer.parseInt(s.trim());
        } catch (Exception e) {
            return def;
        }
    }

    public static Integer toInteger(String s) {
        try {
            return Integer.valueOf(s.trim());
        } catch (Exception e) {
            return null;
        }
    }

    public static BigDecimal toDecimal(String s) {
        try {
            return new BigDecimal(s.trim().replace(".", "").replace(",", "."));
        } catch (Exception e) {
            return null;
        }
    }

    public static String truncate(String s, int max) {
        if (s == null) {
            return null;
        }
        return s.length() <= max ? s : s.substring(0, max);
    }
}
