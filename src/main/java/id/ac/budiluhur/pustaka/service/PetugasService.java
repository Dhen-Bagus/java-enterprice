package id.ac.budiluhur.pustaka.service;

import id.ac.budiluhur.pustaka.dao.PetugasDao;
import id.ac.budiluhur.pustaka.model.Petugas;
import id.ac.budiluhur.pustaka.util.AppException;
import id.ac.budiluhur.pustaka.util.Db;
import id.ac.budiluhur.pustaka.util.KodeGenerator;
import id.ac.budiluhur.pustaka.util.PasswordUtil;
import id.ac.budiluhur.pustaka.util.ValidationUtil;

import java.util.List;

public class PetugasService {

    private final PetugasDao dao = new PetugasDao();

    public List<Petugas> cari(String q, String role, int page, int perPage) {
        int offset = Math.max(0, (page - 1) * perPage);
        return Db.withConnection(c -> dao.search(c, q, role, offset, perPage));
    }

    public long hitung(String q, String role) {
        return Db.withConnection(c -> dao.count(c, q, role));
    }

    public Petugas find(int id) {
        return Db.withConnection(c -> dao.findById(c, id));
    }

    public int tambah(String nama, String email, String role, String password, int aktorId) {
        nama = ValidationUtil.trim(nama);
        if (ValidationUtil.isBlank(nama) || nama.length() < 3) {
            throw new AppException("Nama petugas wajib diisi.");
        }
        if (!List.of("ADMIN", "PETUGAS").contains(role)) {
            throw new AppException("Role tidak valid.");
        }
        if (!ValidationUtil.isBlank(email) && !ValidationUtil.isEmail(email)) {
            throw new AppException("Format email tidak valid.");
        }
        String err = PasswordUtil.validate(password);
        if (err != null) {
            throw new AppException(err);
        }
        final String namaFinal = nama;
        final String emailFinal = ValidationUtil.nullIfBlank(email);
        final String passwordFinal = password;
        return Db.tx(c -> {
            Petugas p = new Petugas();
            p.setNamaPetugas(namaFinal);
            p.setEmailPetugas(emailFinal);
            p.setPasswordHash(PasswordUtil.hash(passwordFinal));
            p.setRolePetugas(role);
            p.setMustChangePassword(true);
            p.setStatusPetugas("AKTIF");
            int id = dao.insert(c, p);
            new LogService().record(c, "PETUGAS", aktorId, "TAMBAH_AKUN", "petugas", id,
                    "Menambahkan akun " + role + " #" + id, null);
            return id;
        });
    }

    public void update(int id, String nama, String email, String role, String status, int aktorId) {
        nama = ValidationUtil.trim(nama);
        if (ValidationUtil.isBlank(nama) || nama.length() < 3) {
            throw new AppException("Nama petugas wajib diisi.");
        }
        if (!List.of("ADMIN", "PETUGAS").contains(role)) {
            throw new AppException("Role tidak valid.");
        }
        if (!List.of("AKTIF", "NONAKTIF").contains(status)) {
            throw new AppException("Status tidak valid.");
        }
        if (!ValidationUtil.isBlank(email) && !ValidationUtil.isEmail(email)) {
            throw new AppException("Format email tidak valid.");
        }
        final String namaFinal = nama;
        final String emailFinal = ValidationUtil.nullIfBlank(email);
        Db.tx(c -> {
            Petugas p = dao.findById(c, id);
            if (p == null) {
                throw new AppException("Petugas tidak ditemukan.");
            }
            if (p.isAdmin() && (!"ADMIN".equals(role) || !"AKTIF".equals(status))) {
                long adminAktif = Db.count(c,
                        "SELECT COUNT(*) FROM petugas WHERE role_petugas='ADMIN' AND status_petugas='AKTIF'");
                if (adminAktif <= 1) {
                    throw new AppException("Tidak dapat menonaktifkan atau menurunkan administrator terakhir.");
                }
            }
            if (id == aktorId && !"AKTIF".equals(status)) {
                throw new AppException("Anda tidak dapat menonaktifkan akun sendiri.");
            }
            p.setNamaPetugas(namaFinal);
            p.setEmailPetugas(emailFinal);
            p.setRolePetugas(role);
            p.setStatusPetugas(status);
            dao.update(c, p);
            return null;
        });
    }

    /**
     * Reset password. Bila newPassword kosong, dibuatkan password acak.
     * @return password plaintext yang harus disampaikan sekali kepada pengguna.
     */
    public String resetPassword(int id, String newPassword, int aktorId) {
        String plain;
        if (ValidationUtil.isBlank(newPassword)) {
            plain = KodeGenerator.randomPassword(10);
            while (PasswordUtil.validate(plain) != null) {
                plain = KodeGenerator.randomPassword(10);
            }
        } else {
            String err = PasswordUtil.validate(newPassword);
            if (err != null) {
                throw new AppException(err);
            }
            plain = newPassword;
        }
        final String plainFinal = plain;
        Db.tx(c -> {
            Petugas p = dao.findById(c, id);
            if (p == null) {
                throw new AppException("Petugas tidak ditemukan.");
            }
            dao.updatePassword(c, id, PasswordUtil.hash(plainFinal), true);
            new LogService().record(c, "PETUGAS", aktorId, "RESET_PASSWORD", "petugas", id,
                    "Mereset password akun #" + id, null);
            return null;
        });
        return plain;
    }

    public long total() {
        return Db.withConnection(dao::countAll);
    }

    public long totalAdminAktif() {
        return Db.withConnection(c -> Db.count(c,
                "SELECT COUNT(*) FROM petugas WHERE role_petugas='ADMIN' AND status_petugas='AKTIF'"));
    }

    public long totalPetugas() {
        return Db.withConnection(c -> dao.countByRole(c, "PETUGAS"));
    }
}
