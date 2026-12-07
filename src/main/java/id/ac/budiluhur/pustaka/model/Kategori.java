package id.ac.budiluhur.pustaka.model;

public class Kategori {

    private int idKategori;
    private String namaKategori;
    private String keterangan;
    private int jumlahBuku;

    public int getIdKategori() { return idKategori; }
    public void setIdKategori(int idKategori) { this.idKategori = idKategori; }

    public String getNamaKategori() { return namaKategori; }
    public void setNamaKategori(String namaKategori) { this.namaKategori = namaKategori; }

    public String getKeterangan() { return keterangan; }
    public void setKeterangan(String keterangan) { this.keterangan = keterangan; }

    public int getJumlahBuku() { return jumlahBuku; }
    public void setJumlahBuku(int jumlahBuku) { this.jumlahBuku = jumlahBuku; }
}
