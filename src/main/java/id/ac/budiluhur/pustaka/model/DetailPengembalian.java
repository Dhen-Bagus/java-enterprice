package id.ac.budiluhur.pustaka.model;

public class DetailPengembalian {

    private int idDetailPengembalian;
    private int idPengembalian;
    private int idDetailPeminjaman;
    private int jumlahDiajukan;
    private int jumlahDiterima;
    private String kondisi;
    private String catatan;

    /* Kolom join */
    private int idBuku;
    private String judulBuku;
    private String kodeBuku;

    public int getIdDetailPengembalian() { return idDetailPengembalian; }
    public void setIdDetailPengembalian(int idDetailPengembalian) { this.idDetailPengembalian = idDetailPengembalian; }

    public int getIdPengembalian() { return idPengembalian; }
    public void setIdPengembalian(int idPengembalian) { this.idPengembalian = idPengembalian; }

    public int getIdDetailPeminjaman() { return idDetailPeminjaman; }
    public void setIdDetailPeminjaman(int idDetailPeminjaman) { this.idDetailPeminjaman = idDetailPeminjaman; }

    public int getJumlahDiajukan() { return jumlahDiajukan; }
    public void setJumlahDiajukan(int jumlahDiajukan) { this.jumlahDiajukan = jumlahDiajukan; }

    public int getJumlahDiterima() { return jumlahDiterima; }
    public void setJumlahDiterima(int jumlahDiterima) { this.jumlahDiterima = jumlahDiterima; }

    public String getKondisi() { return kondisi; }
    public void setKondisi(String kondisi) { this.kondisi = kondisi; }

    public String getCatatan() { return catatan; }
    public void setCatatan(String catatan) { this.catatan = catatan; }

    public int getIdBuku() { return idBuku; }
    public void setIdBuku(int idBuku) { this.idBuku = idBuku; }

    public String getJudulBuku() { return judulBuku; }
    public void setJudulBuku(String judulBuku) { this.judulBuku = judulBuku; }

    public String getKodeBuku() { return kodeBuku; }
    public void setKodeBuku(String kodeBuku) { this.kodeBuku = kodeBuku; }
}
