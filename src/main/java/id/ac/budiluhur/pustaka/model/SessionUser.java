package id.ac.budiluhur.pustaka.model;

import java.io.Serializable;

/**
 * Identitas pengguna yang disimpan di HttpSession.
 * Dibuat ulang dari database saat login, bukan dari input browser.
 */
public class SessionUser implements Serializable {

    private static final long serialVersionUID = 1L;

    public static final String ATTR = "currentUser";

    private String tipe;          // PETUGAS / ANGGOTA
    private int id;
    private String nama;
    private String role;          // ADMIN / PETUGAS (untuk staff)
    private String nim;           // untuk mahasiswa
    private String universitas;
    private String jenisAnggota;  // INTERNAL / EKSTERNAL
    private boolean mustChangePassword;

    public static SessionUser fromPetugas(Petugas p) {
        SessionUser u = new SessionUser();
        u.tipe = "PETUGAS";
        u.id = p.getIdPetugas();
        u.nama = p.getNamaPetugas();
        u.role = p.getRolePetugas();
        u.mustChangePassword = p.isMustChangePassword();
        return u;
    }

    public static SessionUser fromAnggota(Anggota a) {
        SessionUser u = new SessionUser();
        u.tipe = "ANGGOTA";
        u.id = a.getIdAnggota();
        u.nama = a.getNamaAnggota();
        u.nim = a.getNim();
        u.universitas = a.getUniversitas();
        u.jenisAnggota = a.getJenisAnggota();
        u.role = "MAHASISWA";
        return u;
    }

    public boolean isPetugas() {
        return "PETUGAS".equals(tipe);
    }

    public boolean isMahasiswa() {
        return "ANGGOTA".equals(tipe);
    }

    public boolean isAdmin() {
        return isPetugas() && "ADMIN".equals(role);
    }

    public boolean isInternal() {
        return isMahasiswa() && "INTERNAL".equals(jenisAnggota);
    }

    public boolean isEksternal() {
        return isMahasiswa() && "EKSTERNAL".equals(jenisAnggota);
    }

    public String getTipe() { return tipe; }
    public void setTipe(String tipe) { this.tipe = tipe; }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getNama() { return nama; }
    public void setNama(String nama) { this.nama = nama; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    public String getNim() { return nim; }
    public void setNim(String nim) { this.nim = nim; }

    public String getUniversitas() { return universitas; }
    public void setUniversitas(String universitas) { this.universitas = universitas; }

    public String getJenisAnggota() { return jenisAnggota; }
    public void setJenisAnggota(String jenisAnggota) { this.jenisAnggota = jenisAnggota; }

    public boolean isMustChangePassword() { return mustChangePassword; }
    public void setMustChangePassword(boolean mustChangePassword) { this.mustChangePassword = mustChangePassword; }
}
