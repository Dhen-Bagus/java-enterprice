package id.ac.budiluhur.pustaka.model;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class Anggota {

    private int idAnggota;
    private String nim;
    private String namaAnggota;
    private String universitas;
    private String jenisAnggota;
    private String programStudi;
    private String fakultas;
    private String email;
    private String noTelepon;
    private String passwordHash;
    private LocalDate tanggalDaftar;
    private String statusAnggota;
    private LocalDateTime lastLoginAt;
    private LocalDateTime createdAt;

    public boolean isInternal() {
        return "INTERNAL".equals(jenisAnggota);
    }

    public boolean isEksternal() {
        return "EKSTERNAL".equals(jenisAnggota);
    }

    public boolean isAktif() {
        return "AKTIF".equals(statusAnggota);
    }

    public String getLabelJenis() {
        return isInternal() ? "Mahasiswa Internal" : "Mahasiswa Eksternal";
    }

    public int getIdAnggota() { return idAnggota; }
    public void setIdAnggota(int idAnggota) { this.idAnggota = idAnggota; }

    public String getNim() { return nim; }
    public void setNim(String nim) { this.nim = nim; }

    public String getNamaAnggota() { return namaAnggota; }
    public void setNamaAnggota(String namaAnggota) { this.namaAnggota = namaAnggota; }

    public String getUniversitas() { return universitas; }
    public void setUniversitas(String universitas) { this.universitas = universitas; }

    public String getJenisAnggota() { return jenisAnggota; }
    public void setJenisAnggota(String jenisAnggota) { this.jenisAnggota = jenisAnggota; }

    public String getProgramStudi() { return programStudi; }
    public void setProgramStudi(String programStudi) { this.programStudi = programStudi; }

    public String getFakultas() { return fakultas; }
    public void setFakultas(String fakultas) { this.fakultas = fakultas; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getNoTelepon() { return noTelepon; }
    public void setNoTelepon(String noTelepon) { this.noTelepon = noTelepon; }

    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }

    public LocalDate getTanggalDaftar() { return tanggalDaftar; }
    public void setTanggalDaftar(LocalDate tanggalDaftar) { this.tanggalDaftar = tanggalDaftar; }

    public String getStatusAnggota() { return statusAnggota; }
    public void setStatusAnggota(String statusAnggota) { this.statusAnggota = statusAnggota; }

    public LocalDateTime getLastLoginAt() { return lastLoginAt; }
    public void setLastLoginAt(LocalDateTime lastLoginAt) { this.lastLoginAt = lastLoginAt; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
