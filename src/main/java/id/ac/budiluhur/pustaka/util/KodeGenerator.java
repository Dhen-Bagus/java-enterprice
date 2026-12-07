package id.ac.budiluhur.pustaka.util;

import java.security.SecureRandom;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.HexFormat;
import java.util.Locale;

public final class KodeGenerator {

    private static final SecureRandom RANDOM = new SecureRandom();
    private static final DateTimeFormatter DAY = DateTimeFormatter.ofPattern("yyyyMMdd");

    private KodeGenerator() {
    }

    /** Contoh: PJM-20261207-A1B2C3 */
    public static String generate(String prefix) {
        byte[] bytes = new byte[3];
        RANDOM.nextBytes(bytes);
        return prefix + "-" + LocalDate.now().format(DAY) + "-"
                + HexFormat.of().withUpperCase().formatHex(bytes);
    }

    public static String randomPassword(int length) {
        final String chars = "ABCDEFGHJKLMNPQRSTUVWXYZabcdefghijkmnopqrstuvwxyz23456789";
        StringBuilder sb = new StringBuilder(length);
        for (int i = 0; i < length; i++) {
            sb.append(chars.charAt(RANDOM.nextInt(chars.length())));
        }
        return sb.toString();
    }

    public static String normalizeUniversitas(String value) {
        return value == null ? "" : value.trim().replaceAll("\\s+", " ");
    }

    public static String formatTanggal(LocalDate date) {
        return date == null ? "-" : date.format(DateTimeFormatter.ofPattern("dd MMMM yyyy", new Locale("id", "ID")));
    }
}
