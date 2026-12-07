package id.ac.budiluhur.pustaka.model;

import java.time.LocalDateTime;

public class Petugas {

    private int idPetugas;
    private String namaPetugas;
    private String emailPetugas;
    private String passwordHash;
    private String rolePetugas;
    private boolean mustChangePassword;
    private String statusPetugas;
    private LocalDateTime lastLoginAt;
    private LocalDateTime createdAt;

    public boolean isAdmin() {
        return "ADMIN".equals(rolePetugas);
    }

    public boolean isAktif() {
        return "AKTIF".equals(statusPetugas);
    }

    public int getIdPetugas() { return idPetugas; }
    public void setIdPetugas(int idPetugas) { this.idPetugas = idPetugas; }

    public String getNamaPetugas() { return namaPetugas; }
    public void setNamaPetugas(String namaPetugas) { this.namaPetugas = namaPetugas; }

    public String getEmailPetugas() { return emailPetugas; }
    public void setEmailPetugas(String emailPetugas) { this.emailPetugas = emailPetugas; }

    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }

    public String getRolePetugas() { return rolePetugas; }
    public void setRolePetugas(String rolePetugas) { this.rolePetugas = rolePetugas; }

    public boolean isMustChangePassword() { return mustChangePassword; }
    public void setMustChangePassword(boolean mustChangePassword) { this.mustChangePassword = mustChangePassword; }

    public String getStatusPetugas() { return statusPetugas; }
    public void setStatusPetugas(String statusPetugas) { this.statusPetugas = statusPetugas; }

    public LocalDateTime getLastLoginAt() { return lastLoginAt; }
    public void setLastLoginAt(LocalDateTime lastLoginAt) { this.lastLoginAt = lastLoginAt; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
