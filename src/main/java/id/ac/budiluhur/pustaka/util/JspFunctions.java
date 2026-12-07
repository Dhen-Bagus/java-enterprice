package id.ac.budiluhur.pustaka.util;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/**
 * Fungsi tampilan untuk JSP (lihat WEB-INF/tld/functions.tld).
 */
public final class JspFunctions {

    private static final Locale ID = new Locale("id", "ID");

    private JspFunctions() {
    }

    public static String formatDate(Object value, String pattern) {
        if (value == null) {
            return "-";
        }
        String p = (pattern == null || pattern.isBlank()) ? "dd MMM yyyy" : pattern;
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern(p, ID);
        if (value instanceof LocalDate d) {
            return d.format(fmt);
        }
        if (value instanceof LocalDateTime dt) {
            return dt.format(fmt);
        }
        if (value instanceof java.util.Date d) {
            return new java.sql.Date(d.getTime()).toLocalDate().format(fmt);
        }
        return String.valueOf(value);
    }

    public static String formatDateTime(Object value, String pattern) {
        if (value == null) {
            return "-";
        }
        String p = (pattern == null || pattern.isBlank()) ? "dd MMM yyyy HH:mm" : pattern;
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern(p, ID);
        if (value instanceof LocalDateTime dt) {
            return dt.format(fmt);
        }
        if (value instanceof LocalDate d) {
            return d.atStartOfDay().format(fmt);
        }
        return String.valueOf(value);
    }

    public static String rupiah(Object value) {
        if (value == null) {
            return "Rp 0";
        }
        BigDecimal amount;
        if (value instanceof BigDecimal b) {
            amount = b;
        } else if (value instanceof Number n) {
            amount = BigDecimal.valueOf(n.doubleValue());
        } else {
            try {
                amount = new BigDecimal(String.valueOf(value));
            } catch (NumberFormatException e) {
                return "Rp 0";
            }
        }
        NumberFormat nf = NumberFormat.getNumberInstance(ID);
        nf.setMaximumFractionDigits(0);
        return "Rp " + nf.format(amount);
    }

    public static String status(String code) {
        if (code == null) {
            return "-";
        }
        return switch (code) {
            case "MENUNGGU_PERSETUJUAN" -> "Menunggu Persetujuan";
            case "DISETUJUI" -> "Disetujui";
            case "DIPINJAM" -> "Dipinjam";
            case "SEBAGIAN_DIKEMBALIKAN" -> "Sebagian Dikembalikan";
            case "SELESAI" -> "Selesai";
            case "DITOLAK" -> "Ditolak";
            case "TERLAMBAT" -> "Terlambat";
            case "MENUNGGU_KONFIRMASI" -> "Menunggu Konfirmasi";
            case "DITERIMA" -> "Diterima";
            case "MENUNGGU" -> "Menunggu";
            case "DIKEMBALIKAN" -> "Dikembalikan";
            case "HILANG" -> "Hilang";
            case "AKTIF" -> "Aktif";
            case "NONAKTIF" -> "Nonaktif";
            case "DIBLOKIR" -> "Diblokir";
            case "INTERNAL" -> "Internal";
            case "EKSTERNAL" -> "Eksternal";
            case "ADMIN" -> "Administrator";
            case "PETUGAS" -> "Petugas";
            case "BAIK" -> "Baik";
            case "RUSAK_RINGAN" -> "Rusak Ringan";
            case "RUSAK_BERAT" -> "Rusak Berat";
            case "TIDAK_ADA" -> "Tidak Ada";
            case "BELUM_DIBAYAR" -> "Belum Dibayar";
            case "LUNAS" -> "Lunas";
            default -> code.replace('_', ' ');
        };
    }

    public static String badge(String code) {
        if (code == null) {
            return "badge-neutral";
        }
        return switch (code) {
            case "SELESAI", "AKTIF", "DITERIMA", "LUNAS", "DIKEMBALIKAN", "BAIK" -> "badge-success";
            case "DIPINJAM", "DISETUJUI", "INTERNAL" -> "badge-info";
            case "MENUNGGU_PERSETUJUAN", "MENUNGGU_KONFIRMASI", "MENUNGGU", "BELUM_DIBAYAR" -> "badge-warning";
            case "TERLAMBAT", "DITOLAK", "DIBLOKIR", "HILANG", "RUSAK_BERAT", "NONAKTIF" -> "badge-danger";
            case "SEBAGIAN_DIKEMBALIKAN", "RUSAK_RINGAN" -> "badge-accent";
            default -> "badge-neutral";
        };
    }

    /** Escape teks untuk disisipkan ke dalam string JavaScript. */
    public static String js(String value) {
        if (value == null) {
            return "";
        }
        StringBuilder sb = new StringBuilder(value.length() + 16);
        for (int i = 0; i < value.length(); i++) {
            char ch = value.charAt(i);
            switch (ch) {
                case '\\' -> sb.append("\\\\");
                case '"' -> sb.append("\\\"");
                case '\'' -> sb.append("\\'");
                case '\n' -> sb.append("\\n");
                case '\r' -> sb.append("\\r");
                case '<' -> sb.append("\\u003c");
                case '>' -> sb.append("\\u003e");
                case '&' -> sb.append("\\u0026");
                default -> sb.append(ch);
            }
        }
        return sb.toString();
    }

    public static String initials(String name) {        if (name == null || name.isBlank()) {
            return "PK";
        }
        String[] parts = name.trim().split("\\s+");
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < parts.length && sb.length() < 2; i++) {
            if (!parts[i].isEmpty()) {
                sb.append(Character.toUpperCase(parts[i].charAt(0)));
            }
        }
        return sb.toString();
    }
}
