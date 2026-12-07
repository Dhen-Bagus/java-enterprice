package id.ac.budiluhur.pustaka.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class Pengembalian {

    private int idPengembalian;
    private String kodePengembalian;
    private int idPeminjaman;
    private Integer idPetugas;
    private String statusPengembalian;
    private LocalDate tanggalKembali;
    private LocalDateTime tanggalPengajuan;
    private LocalDateTime tanggalKonfirmasi;
    private int keterlambatanHari;
    private BigDecimal denda = BigDecimal.ZERO;
    private String statusPembayaranDenda;
    private String catatan;
    private LocalDateTime createdAt;

    /* Kolom join */
    private String namaAnggota;
    private String nim;
    private String kodePeminjaman;

    private List<DetailPengembalian> details = new ArrayList<>();

    public int getTotalDiajukan() {
        int total = 0;
        for (DetailPengembalian d : details) {
            total += d.getJumlahDiajukan();
        }
        return total;
    }

    public int getTotalDiterima() {
        int total = 0;
        for (DetailPengembalian d : details) {
            total += d.getJumlahDiterima();
        }
        return total;
    }

    public boolean isMenunggu() {
        return "MENUNGGU_KONFIRMASI".equals(statusPengembalian);
    }

    public int getIdPengembalian() { return idPengembalian; }
    public void setIdPengembalian(int idPengembalian) { this.idPengembalian = idPengembalian; }

    public String getKodePengembalian() { return kodePengembalian; }
    public void setKodePengembalian(String kodePengembalian) { this.kodePengembalian = kodePengembalian; }

    public int getIdPeminjaman() { return idPeminjaman; }
    public void setIdPeminjaman(int idPeminjaman) { this.idPeminjaman = idPeminjaman; }

    public Integer getIdPetugas() { return idPetugas; }
    public void setIdPetugas(Integer idPetugas) { this.idPetugas = idPetugas; }

    public String getStatusPengembalian() { return statusPengembalian; }
    public void setStatusPengembalian(String statusPengembalian) { this.statusPengembalian = statusPengembalian; }

    public LocalDate getTanggalKembali() { return tanggalKembali; }
    public void setTanggalKembali(LocalDate tanggalKembali) { this.tanggalKembali = tanggalKembali; }

    public LocalDateTime getTanggalPengajuan() { return tanggalPengajuan; }
    public void setTanggalPengajuan(LocalDateTime tanggalPengajuan) { this.tanggalPengajuan = tanggalPengajuan; }

    public LocalDateTime getTanggalKonfirmasi() { return tanggalKonfirmasi; }
    public void setTanggalKonfirmasi(LocalDateTime tanggalKonfirmasi) { this.tanggalKonfirmasi = tanggalKonfirmasi; }

    public int getKeterlambatanHari() { return keterlambatanHari; }
    public void setKeterlambatanHari(int keterlambatanHari) { this.keterlambatanHari = keterlambatanHari; }

    public BigDecimal getDenda() { return denda; }
    public void setDenda(BigDecimal denda) { this.denda = denda; }

    public String getStatusPembayaranDenda() { return statusPembayaranDenda; }
    public void setStatusPembayaranDenda(String statusPembayaranDenda) { this.statusPembayaranDenda = statusPembayaranDenda; }

    public String getCatatan() { return catatan; }
    public void setCatatan(String catatan) { this.catatan = catatan; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public String getNamaAnggota() { return namaAnggota; }
    public void setNamaAnggota(String namaAnggota) { this.namaAnggota = namaAnggota; }

    public String getNim() { return nim; }
    public void setNim(String nim) { this.nim = nim; }

    public String getKodePeminjaman() { return kodePeminjaman; }
    public void setKodePeminjaman(String kodePeminjaman) { this.kodePeminjaman = kodePeminjaman; }

    public List<DetailPengembalian> getDetails() { return details; }
    public void setDetails(List<DetailPengembalian> details) { this.details = details; }
}
