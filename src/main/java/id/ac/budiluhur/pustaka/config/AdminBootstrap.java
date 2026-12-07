package id.ac.budiluhur.pustaka.config;

import id.ac.budiluhur.pustaka.dao.PetugasDao;
import id.ac.budiluhur.pustaka.model.Petugas;
import id.ac.budiluhur.pustaka.util.Db;
import id.ac.budiluhur.pustaka.util.KodeGenerator;
import id.ac.budiluhur.pustaka.util.PasswordUtil;
import jakarta.servlet.ServletContext;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;

/**
 * Membuat akun administrator utama sekali saja, dengan password acak.
 * Password TIDAK pernah ditulis di source code maupun database dalam bentuk plaintext.
 */
public final class AdminBootstrap {

    private AdminBootstrap() {
    }

    public static void ensure(ServletContext ctx) {
        try {
            Db.withConnection(c -> {
                long adminCount = Db.count(c, "SELECT COUNT(*) FROM petugas WHERE role_petugas = 'ADMIN'");
                if (adminCount > 0) {
                    return null;
                }

                String password = System.getenv("PUSTAKA_ADMIN_PASSWORD");
                boolean fromEnv = password != null && PasswordUtil.validate(password) == null;
                if (!fromEnv) {
                    password = KodeGenerator.randomPassword(12);
                    while (PasswordUtil.validate(password) != null) {
                        password = KodeGenerator.randomPassword(12);
                    }
                }

                Petugas admin = new Petugas();
                admin.setNamaPetugas("Administrator Utama");
                admin.setEmailPetugas(null);
                admin.setPasswordHash(PasswordUtil.hash(password));
                admin.setRolePetugas("ADMIN");
                admin.setMustChangePassword(true);
                admin.setStatusPetugas("AKTIF");
                int id = new PetugasDao().insert(c, admin);

                if (!fromEnv) {
                    Path file = writePasswordFile(id, password);
                    String info = "[PUSTAKA KAMPUS] Akun administrator awal dibuat. ID petugas = " + id
                            + ". Password awal disimpan di: " + (file != null ? file.toAbsolutePath() : "(gagal menulis file)");
                    System.out.println(info);
                    ctx.log(info);
                    if (file == null) {
                        System.err.println("[PUSTAKA KAMPUS] PASSWORD AWAL ADMIN: " + password
                                + " (segera ganti setelah login)");
                    }
                } else {
                    String info = "[PUSTAKA KAMPUS] Akun administrator awal dibuat dari PUSTAKA_ADMIN_PASSWORD. ID = " + id;
                    System.out.println(info);
                    ctx.log(info);
                }
                return null;
            });
        } catch (Exception e) {
            ctx.log("Gagal membuat administrator awal", e);
            throw new IllegalStateException("Gagal membuat administrator awal: " + e.getMessage(), e);
        }
    }

    private static Path writePasswordFile(int id, String password) {
        try {
            String base = System.getProperty("catalina.base");
            Path dir = (base != null ? Paths.get(base) : Paths.get(System.getProperty("user.home")))
                    .resolve("logs");
            Files.createDirectories(dir);
            Path file = dir.resolve("ADMIN_INITIAL_PASSWORD.txt");
            String content = """
                    ============================================================
                    PUSTAKA KAMPUS - AKUN ADMINISTRATOR AWAL
                    ============================================================
                    ID Petugas : %d
                    Password   : %s

                    PENTING:
                    1. Login di /pustaka-kampus/login menggunakan ID dan password di atas.
                    2. Sistem akan meminta Anda mengganti password saat login pertama.
                    3. Hapus file ini setelah password diganti.
                    ============================================================
                    """.formatted(id, password);
            Files.writeString(file, content, StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
            return file;
        } catch (Exception e) {
            return null;
        }
    }
}
