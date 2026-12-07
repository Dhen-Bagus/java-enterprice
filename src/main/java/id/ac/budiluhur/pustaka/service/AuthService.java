package id.ac.budiluhur.pustaka.service;

import id.ac.budiluhur.pustaka.dao.AnggotaDao;
import id.ac.budiluhur.pustaka.dao.PetugasDao;
import id.ac.budiluhur.pustaka.model.Anggota;
import id.ac.budiluhur.pustaka.model.Petugas;
import id.ac.budiluhur.pustaka.model.SessionUser;
import id.ac.budiluhur.pustaka.util.AppException;
import id.ac.budiluhur.pustaka.util.Db;
import id.ac.budiluhur.pustaka.util.KodeGenerator;
import id.ac.budiluhur.pustaka.util.PasswordUtil;
import id.ac.budiluhur.pustaka.util.ValidationUtil;

import java.time.LocalDate;

public class AuthService {

    private final AnggotaDao anggotaDao = new AnggotaDao();
    private final PetugasDao petugasDao = new PetugasDao();
    private final LogService logService = new LogService();

    /**
     * Login terpadu. Identifier berupa:
     *  - ID petugas (angka) untuk administrator/petugas
     *  - NIM untuk mahasiswa
     * Sistem mencoba petugas lebih dahulu, lalu anggota.
     */
    public SessionUser login(String identifier, String password, String ip) {
        if (ValidationUtil.isBlank(identifier) || ValidationUtil.isBlank(password)) {
            throw new AppException("ID/NIM dan password wajib diisi.");
        }
        String key = ip + "|" + identifier;
        if (!LoginThrottle.allowed(key)) {
            throw new AppException("Terlalu banyak percobaan login. Coba lagi dalam 10 menit.");
        }

        String id = identifier.trim();
        SessionUser user = null;

        // Auto-deteksi: bila identifier berupa angka yang valid sebagai ID petugas,
        // coba tabel petugas lebih dahulu. NIM 10 digit dapat melebihi Integer.MAX_VALUE,
        // sehingga konversi harus aman.
        Integer petugasId = null;
        if (id.matches("\\d{1,10}")) {
            try {
                petugasId = Integer.valueOf(id);
            } catch (NumberFormatException ignored) {
                petugasId = null;
            }
        }
        if (petugasId != null) {
            final int pid = petugasId;
            user = Db.withConnection(c -> {
                Petugas p = petugasDao.findById(c, pid);
                if (p == null || !p.isAktif() || !PasswordUtil.matches(password, p.getPasswordHash())) {
                    return null;
                }
                petugasDao.touchLogin(c, p.getIdPetugas());
                logService.record(c, "PETUGAS", p.getIdPetugas(), "LOGIN", "petugas",
                        p.getIdPetugas(), "Login berhasil sebagai " + p.getRolePetugas(), ip);
                return SessionUser.fromPetugas(p);
            });
        }

        if (user == null) {
            user = Db.withConnection(c -> {
                Anggota a = anggotaDao.findByNim(c, id);
                if (a == null || !PasswordUtil.matches(password, a.getPasswordHash())) {
                    return null;
                }
                if (!a.isAktif()) {
                    throw new AppException("Akun Anda tidak aktif. Hubungi petugas perpustakaan.");
                }
                anggotaDao.touchLogin(c, a.getIdAnggota());
                logService.record(c, "ANGGOTA", a.getIdAnggota(), "LOGIN", "anggota",
                        a.getIdAnggota(), "Login berhasil sebagai " + a.getJenisAnggota(), ip);
                return SessionUser.fromAnggota(a);
            });
        }

        if (user == null) {
            LoginThrottle.fail(key);
            throw new AppException("ID/NIM atau password salah.");
        }
        LoginThrottle.reset(key);
        return user;
    }

    public Anggota register(String nim, String nama, String jenis, String universitas,
                            String email, String telepon, String programStudi, String fakultas,
                            String password, String confirm) {
        nim = ValidationUtil.trim(nim);
        nama = ValidationUtil.trim(nama);
        email = ValidationUtil.nullIfBlank(email);
        telepon = ValidationUtil.nullIfBlank(telepon);

        if (ValidationUtil.isBlank(nim) || !ValidationUtil.isNim(nim)) {
            throw new AppException("NIM wajib diisi (3-20 karakter huruf/angka).");
        }
        if (ValidationUtil.isBlank(nama) || nama.length() < 3 || nama.length() > 100) {
            throw new AppException("Nama lengkap wajib diisi (3-100 karakter).");
        }
        boolean internal;
        if ("INTERNAL".equals(jenis)) {
            internal = true;
            universitas = "Universitas Budi Luhur";
        } else if ("EKSTERNAL".equals(jenis)) {
            internal = false;
            universitas = KodeGenerator.normalizeUniversitas(universitas);
            if (universitas.length() < 3 || universitas.length() > 150) {
                throw new AppException("Nama universitas wajib diisi (3-150 karakter).");
            }
        } else {
            throw new AppException("Jenis mahasiswa tidak valid.");
        }
        if (email != null && !ValidationUtil.isEmail(email)) {
            throw new AppException("Format email tidak valid.");
        }
        if (telepon != null && !ValidationUtil.isNomorTelepon(telepon)) {
            throw new AppException("Format nomor telepon tidak valid.");
        }
        if (password == null || !password.equals(confirm)) {
            throw new AppException("Password dan konfirmasi password tidak sama.");
        }
        String err = PasswordUtil.validate(password);
        if (err != null) {
            throw new AppException(err);
        }

        final String nimFinal = nim;
        final String namaFinal = nama;
        final String universitasFinal = universitas;
        final boolean internalFinal = internal;
        final String emailFinal = email;
        final String teleponFinal = telepon;
        final String prodiFinal = ValidationUtil.nullIfBlank(programStudi);
        final String fakultasFinal = ValidationUtil.nullIfBlank(fakultas);

        return Db.tx(c -> {
            if (anggotaDao.existsNim(c, nimFinal, null)) {
                throw new AppException("NIM sudah terdaftar. Gunakan NIM lain atau masuk ke akun Anda.");
            }
            Anggota a = new Anggota();
            a.setNim(nimFinal);
            a.setNamaAnggota(namaFinal);
            a.setUniversitas(universitasFinal);
            a.setJenisAnggota(internalFinal ? "INTERNAL" : "EKSTERNAL");
            a.setProgramStudi(prodiFinal);
            a.setFakultas(fakultasFinal);
            a.setEmail(emailFinal);
            a.setNoTelepon(teleponFinal);
            a.setPasswordHash(PasswordUtil.hash(password));
            a.setTanggalDaftar(LocalDate.now());
            a.setStatusAnggota("AKTIF");
            int id = anggotaDao.insert(c, a);
            a.setIdAnggota(id);
            logService.record(c, "ANGGOTA", id, "REGISTER", "anggota", id,
                    "Pendaftaran akun mahasiswa " + (internalFinal ? "internal" : "eksternal"), null);
            return a;
        });
    }

    public void changePassword(SessionUser user, String oldPassword, String newPassword, String confirm) {
        if (user == null) {
            throw new AppException("Sesi tidak valid.");
        }
        if (!newPassword.equals(confirm)) {
            throw new AppException("Password baru dan konfirmasi tidak sama.");
        }
        String err = PasswordUtil.validate(newPassword);
        if (err != null) {
            throw new AppException(err);
        }
        if (user.isPetugas()) {
            Db.tx(c -> {
                Petugas p = petugasDao.findById(c, user.getId());
                if (p == null || !PasswordUtil.matches(oldPassword, p.getPasswordHash())) {
                    throw new AppException("Password lama salah.");
                }
                if (PasswordUtil.matches(newPassword, p.getPasswordHash())) {
                    throw new AppException("Password baru tidak boleh sama dengan password lama.");
                }
                petugasDao.updatePassword(c, p.getIdPetugas(), PasswordUtil.hash(newPassword), false);
                logService.record(c, "PETUGAS", p.getIdPetugas(), "UBAH_PASSWORD", "petugas",
                        p.getIdPetugas(), "Mengubah password akun", null);
                return null;
            });
            user.setMustChangePassword(false);
        } else {
            Db.tx(c -> {
                Anggota a = anggotaDao.findById(c, user.getId());
                if (a == null || !PasswordUtil.matches(oldPassword, a.getPasswordHash())) {
                    throw new AppException("Password lama salah.");
                }
                if (PasswordUtil.matches(newPassword, a.getPasswordHash())) {
                    throw new AppException("Password baru tidak boleh sama dengan password lama.");
                }
                anggotaDao.updatePassword(c, a.getIdAnggota(), PasswordUtil.hash(newPassword));
                logService.record(c, "ANGGOTA", a.getIdAnggota(), "UBAH_PASSWORD", "anggota",
                        a.getIdAnggota(), "Mengubah password akun", null);
                return null;
            });
        }
    }
}
