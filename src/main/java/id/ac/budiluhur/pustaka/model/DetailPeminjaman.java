package id.ac.budiluhur.pustaka.model;

public class DetailPeminjaman {

    private int idDetail;
    private int idPeminjaman;
    private int idBuku;
    private int jumlahPinjam;
    private int jumlahKembali;
    private String statusDetail;

    /* Kolom join */
    private String judulBuku;
    private String kodeBuku;

    public int getSisa() {
        return Math.max(0, jumlahPinjam - jumlahKembali);
    }

    public boolean isTuntas() {
        return jumlahKembali >= jumlahPinjam;
    }

    public int getIdDetail() { return idDetail; }
    public void setIdDetail(int idDetail) { this.idDetail = idDetail; }

    public int getIdPeminjaman() { return idPeminjaman; }
    public void setIdPeminjaman(int idPeminjaman) { this.idPeminjaman = idPeminjaman; }

    public int getIdBuku() { return idBuku; }
    public void setIdBuku(int idBuku) { this.idBuku = idBuku; }

    public int getJumlahPinjam() { return jumlahPinjam; }
    public void setJumlahPinjam(int jumlahPinjam) { this.jumlahPinjam = jumlahPinjam; }

    public int getJumlahKembali() { return jumlahKembali; }
    public void setJumlahKembali(int jumlahKembali) { this.jumlahKembali = jumlahKembali; }

    public String getStatusDetail() { return statusDetail; }
    public void setStatusDetail(String statusDetail) { this.statusDetail = statusDetail; }

    public String getJudulBuku() { return judulBuku; }
    public void setJudulBuku(String judulBuku) { this.judulBuku = judulBuku; }

    public String getKodeBuku() { return kodeBuku; }
    public void setKodeBuku(String kodeBuku) { this.kodeBuku = kodeBuku; }
}
