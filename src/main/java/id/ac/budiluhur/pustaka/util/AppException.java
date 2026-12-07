package id.ac.budiluhur.pustaka.util;

/** Kesalahan bisnis yang aman ditampilkan kepada pengguna. */
public class AppException extends RuntimeException {

    public AppException(String message) {
        super(message);
    }

    public AppException(String message, Throwable cause) {
        super(message, cause);
    }
}
