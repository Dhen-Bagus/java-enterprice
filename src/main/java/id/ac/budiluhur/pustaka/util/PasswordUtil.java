package id.ac.budiluhur.pustaka.util;

import org.mindrot.jbcrypt.BCrypt;

/** Hashing password dengan BCrypt. */
public final class PasswordUtil {

    private static final int ROUNDS = 10;

    private PasswordUtil() {
    }

    public static String hash(String plain) {
        return BCrypt.hashpw(plain, BCrypt.gensalt(ROUNDS));
    }

    public static boolean matches(String plain, String hash) {
        if (plain == null || hash == null || hash.isBlank()) {
            return false;
        }
        try {
            return BCrypt.checkpw(plain, hash);
        } catch (IllegalArgumentException e) {
            // hash tidak valid (mis. akun lama dengan penanda '!')
            return false;
        }
    }

    /** Validasi kekuatan password: minimal 8 karakter, ada huruf dan angka. */
    public static String validate(String password) {
        if (password == null || password.length() < 8) {
            return "Password minimal 8 karakter.";
        }
        if (password.length() > 72) {
            return "Password maksimal 72 karakter.";
        }
        boolean hasLetter = false;
        boolean hasDigit = false;
        for (char ch : password.toCharArray()) {
            if (Character.isLetter(ch)) {
                hasLetter = true;
            } else if (Character.isDigit(ch)) {
                hasDigit = true;
            }
        }
        if (!hasLetter || !hasDigit) {
            return "Password harus mengandung huruf dan angka.";
        }
        return null;
    }
}
