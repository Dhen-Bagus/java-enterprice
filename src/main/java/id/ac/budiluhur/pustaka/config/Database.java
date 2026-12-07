package id.ac.budiluhur.pustaka.config;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;

import java.io.InputStream;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Konfigurasi database terpusat (HikariCP).
 * Kredensial dibaca dari /db.properties dan dapat ditimpa environment variable.
 */
public final class Database {

    private static HikariDataSource dataSource;
    private static String jdbcUrl;

    private Database() {
    }

    public static synchronized void init() {
        if (dataSource != null) {
            return;
        }
        Properties props = new Properties();
        try (InputStream in = Database.class.getClassLoader().getResourceAsStream("db.properties")) {
            if (in == null) {
                throw new IllegalStateException("db.properties tidak ditemukan di classpath");
            }
            props.load(in);
        } catch (Exception e) {
            throw new IllegalStateException("Gagal membaca konfigurasi database: " + e.getMessage(), e);
        }

        String url = envOr("PUSTAKA_DB_URL", props.getProperty("db.url"));
        String user = envOr("PUSTAKA_DB_USER", props.getProperty("db.user"));
        String pass = envOr("PUSTAKA_DB_PASSWORD", props.getProperty("db.password"));
        jdbcUrl = url;

        HikariConfig cfg = new HikariConfig();
        cfg.setJdbcUrl(url);
        cfg.setUsername(user);
        cfg.setPassword(pass);
        cfg.setDriverClassName("com.mysql.cj.jdbc.Driver");
        cfg.setMaximumPoolSize(intProp(props, "db.pool.maximumPoolSize", 10));
        cfg.setMinimumIdle(intProp(props, "db.pool.minimumIdle", 2));
        cfg.setConnectionTimeout(longProp(props, "db.pool.connectionTimeout", 10000));
        cfg.setIdleTimeout(longProp(props, "db.pool.idleTimeout", 600000));
        cfg.setMaxLifetime(longProp(props, "db.pool.maxLifetime", 1800000));
        cfg.setPoolName("pustaka-pool");
        cfg.addDataSourceProperty("cachePrepStmts", "true");
        cfg.addDataSourceProperty("prepStmtCacheSize", "250");
        cfg.addDataSourceProperty("prepStmtCacheSqlLimit", "2048");
        cfg.addDataSourceProperty("useServerPrepStmts", "true");

        dataSource = new HikariDataSource(cfg);

        // Uji koneksi lebih awal agar kesalahan konfigurasi terlihat saat startup
        try (Connection c = dataSource.getConnection()) {
            if (!c.isValid(5)) {
                throw new SQLException("Koneksi database tidak valid");
            }
        } catch (SQLException e) {
            dataSource.close();
            dataSource = null;
            throw new IllegalStateException("Tidak dapat terhubung ke database " + url + " : " + e.getMessage(), e);
        }
    }

    public static Connection getConnection() throws SQLException {
        if (dataSource == null) {
            throw new SQLException("Database belum diinisialisasi");
        }
        return dataSource.getConnection();
    }

    public static synchronized void shutdown() {
        if (dataSource != null) {
            dataSource.close();
            dataSource = null;
        }
    }

    public static String getJdbcUrl() {
        return jdbcUrl;
    }

    private static String envOr(String key, String fallback) {
        String v = System.getenv(key);
        return (v == null || v.isBlank()) ? fallback : v;
    }

    private static int intProp(Properties p, String key, int def) {
        try {
            return Integer.parseInt(p.getProperty(key, String.valueOf(def)).trim());
        } catch (NumberFormatException e) {
            return def;
        }
    }

    private static long longProp(Properties p, String key, long def) {
        try {
            return Long.parseLong(p.getProperty(key, String.valueOf(def)).trim());
        } catch (NumberFormatException e) {
            return def;
        }
    }
}
