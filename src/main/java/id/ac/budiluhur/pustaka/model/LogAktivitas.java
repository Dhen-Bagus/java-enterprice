package id.ac.budiluhur.pustaka.model;

import java.time.LocalDateTime;

public class LogAktivitas {

    private long idLog;
    private String aktorTipe;
    private Integer idAktor;
    private String aksi;
    private String entitas;
    private Integer idEntitas;
    private String deskripsi;
    private String ipAddress;
    private LocalDateTime createdAt;

    /* Kolom join */
    private String namaAktor;

    public long getIdLog() { return idLog; }
    public void setIdLog(long idLog) { this.idLog = idLog; }

    public String getAktorTipe() { return aktorTipe; }
    public void setAktorTipe(String aktorTipe) { this.aktorTipe = aktorTipe; }

    public Integer getIdAktor() { return idAktor; }
    public void setIdAktor(Integer idAktor) { this.idAktor = idAktor; }

    public String getAksi() { return aksi; }
    public void setAksi(String aksi) { this.aksi = aksi; }

    public String getEntitas() { return entitas; }
    public void setEntitas(String entitas) { this.entitas = entitas; }

    public Integer getIdEntitas() { return idEntitas; }
    public void setIdEntitas(Integer idEntitas) { this.idEntitas = idEntitas; }

    public String getDeskripsi() { return deskripsi; }
    public void setDeskripsi(String deskripsi) { this.deskripsi = deskripsi; }

    public String getIpAddress() { return ipAddress; }
    public void setIpAddress(String ipAddress) { this.ipAddress = ipAddress; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public String getNamaAktor() { return namaAktor; }
    public void setNamaAktor(String namaAktor) { this.namaAktor = namaAktor; }
}
