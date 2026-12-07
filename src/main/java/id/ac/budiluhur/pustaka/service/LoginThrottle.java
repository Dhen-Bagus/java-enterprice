package id.ac.budiluhur.pustaka.service;

import id.ac.budiluhur.pustaka.util.AppException;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

/** Pembatas percobaan login sederhana (in-memory, per instance). */
public final class LoginThrottle {

    private static final int MAX_ATTEMPTS = 5;
    private static final long WINDOW_MS = 10 * 60 * 1000L;

    private static final class Attempt {
        final AtomicInteger count = new AtomicInteger();
        volatile long firstAt = System.currentTimeMillis();
    }

    private static final Map<String, Attempt> ATTEMPTS = new ConcurrentHashMap<>();

    private LoginThrottle() {
    }

    public static boolean allowed(String key) {
        Attempt a = ATTEMPTS.get(key);
        if (a == null) {
            return true;
        }
        if (System.currentTimeMillis() - a.firstAt > WINDOW_MS) {
            ATTEMPTS.remove(key);
            return true;
        }
        return a.count.get() < MAX_ATTEMPTS;
    }

    public static void fail(String key) {
        Attempt a = ATTEMPTS.computeIfAbsent(key, k -> new Attempt());
        if (System.currentTimeMillis() - a.firstAt > WINDOW_MS) {
            a.firstAt = System.currentTimeMillis();
            a.count.set(0);
        }
        a.count.incrementAndGet();
    }

    public static void reset(String key) {
        ATTEMPTS.remove(key);
    }

    public static void assertAllowed(String key) {
        if (!allowed(key)) {
            throw new AppException("Terlalu banyak percobaan. Coba lagi nanti.");
        }
    }
}
