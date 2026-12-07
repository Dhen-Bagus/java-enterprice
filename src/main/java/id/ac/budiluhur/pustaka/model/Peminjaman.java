package id.ac.budiluhur.pustaka.model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

public class Peminjaman {

    private int idPeminjaman;
    private String kodePeminjaman;
    private int idAnggota;
    private Integer idPetugas;
    private LocalDate tanggalPinjam;
    private LocalDate tanggalJatuhTempo;
    private String statusPeminjaman;
    private LocalDateTime tanggalPengajuan;
    private LocalDateTime tanggalPersetujuan;
    private LocalDateTime tanggalDiserahkan;
    private String catatan;
    private String alasanPenolakan;
    private LocalDateTime createdAt;

    /* Kolom join */
    private String namaAnggota;
    private String nim;
    private String universitas;
    private String namaPetugas;

    private List<DetailPeminjaman> details = new ArrayList<>();

    public int getTotalBuku() {
        int total = 0;
        for (DetailPeminjaman d : details) {
            total += d.getJumlahPinjam();
        }
        return total;
    }

    public int getSisaBuku() {
        int sisa = 0;
        for (DetailPeminjaman d : details) {
            sisa += d.getSisa();
        }
        return sisa;
    }

    public int getTerlambatHari() {
        if (tanggalJatuhTempo == null || getSisaBuku() <= 0) {
            return 0;
        }
        long hari = ChronoUnit.DAYS.between(tanggalJatuhTempo, LocalDate.now());
        return hari > 0 ? (int) hari : 0;
    }

    public boolean isAktif() {
        return "DISETUJUI".equals(statusPeminjaman)
                || "DIPINJAM".equals(statusPeminjaman)
                || "TERLAMBAT".equals(statusPeminjaman)
                || "SEBAGIAN_DIKEMBALIKAN".equals(statusPeminjaman);
    }

    public boolean isTerlambat() {
        return getTerlambatHari() > 0 && isAktif();
    }

    public int getIdPeminjaman() { return idPeminjaman; }
    public void setIdPeminjaman(int idPeminjaman) { this.idPeminjaman = idPeminjaman; }

    public String getKodePeminjaman() { return kodePeminjaman; }
    public void setKodePeminjaman(String kodePeminjaman) { this.kodePeminjaman = kodePeminjaman; }

    public int getIdAnggota() { return idAnggota; }
    public void setIdAnggota(int idAnggota) { this.idAnggota = idAnggota; }

    public Integer getIdPetugas() { return idPetugas; }
    public void setIdPetugas(Integer idPetugas) { this.idPetugas = idPetugas; }

    public LocalDate getTanggalPinjam() { return tanggalPinjam; }
    public void setTanggalPinjam(LocalDate tanggalPinjam) { this.tanggalPinjam = tanggalPinjam; }

    public LocalDate getTanggalJatuhTempo() { return tanggalJatuhTempo; }
    public void setTanggalJatuhTempo(LocalDate tanggalJatuhTempo) { this.tanggalJatuhTempo = tanggalJatuhTempo; }

    public String getStatusPeminjaman() { return statusPeminjaman; }
    public void setStatusPeminjaman(String statusPeminjaman) { this.statusPeminjaman = statusPeminjaman; }

    public LocalDateTime getTanggalPengajuan() { return tanggalPengajuan; }
    public void setTanggalPengajuan(LocalDateTime tanggalPengajuan) { this.tanggalPengajuan = tanggalPengajuan; }

    public LocalDateTime getTanggalPersetujuan() { return tanggalPersetujuan; }
    public void setTanggalPersetujuan(LocalDateTime tanggalPersetujuan) { this.tanggalPersetujuan = tanggalPersetujuan; }

    public LocalDateTime getTanggalDiserahkan() { return tanggalDiserahkan; }
    public void setTanggalDiserahkan(LocalDateTime tanggalDiserahkan) { this.tanggalDiserahkan = tanggalDiserahkan; }

    public String getCatatan() { return catatan; }
    public void setCatatan(String catatan) { this.catatan = catatan; }

    public String getAlasanPenolakan() { return alasanPenolakan; }
    public void setAlasanPenolakan(String alasanPenolakan) { this.alasanPenolakan = alasanPenolakan; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public String getNamaAnggota() { return namaAnggota; }
    public void setNamaAnggota(String namaAnggota) { this.namaAnggota = namaAnggota; }

    public String getNim() { return nim; }
    public void setNim(String nim) { this.nim = nim; }

    public String getUniversitas() { return universitas; }
    public void setUniversitas(String universitas) { this.universitas = universitas; }

    public String getNamaPetugas() { return namaPetugas; }
    public void setNamaPetugas(String namaPetugas) { this.namaPetugas = namaPetugas; }

    public List<DetailPeminjaman> getDetails() { return details; }
    public void setDetails(List<DetailPeminjaman> details) { this.details = details; }
}
