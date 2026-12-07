package id.ac.budiluhur.pustaka.model;

public class Buku {

    private int idBuku;
    private int idKategori;
    private String kodeBuku;
    private String judulBuku;
    private String penulis;
    private String penerbit;
    private Integer tahunTerbit;
    private String isbn;
    private String lokasiRak;
    private int stokTotal;
    private int stokTersedia;

    /** Kolom hasil join kategori. */
    private String kategoriNama;

    public int getStokDipinjam() {
        return Math.max(0, stokTotal - stokTersedia);
    }

    public boolean isTersedia() {
        return stokTersedia > 0;
    }

    public String getInisial() {
        if (judulBuku == null || judulBuku.isBlank()) {
            return "BK";
        }
        String[] parts = judulBuku.trim().split("\\s+");
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < parts.length && sb.length() < 2; i++) {
            if (!parts[i].isEmpty()) {
                sb.append(Character.toUpperCase(parts[i].charAt(0)));
            }
        }
        return sb.toString();
    }

    public int getIdBuku() { return idBuku; }
    public void setIdBuku(int idBuku) { this.idBuku = idBuku; }

    public int getIdKategori() { return idKategori; }
    public void setIdKategori(int idKategori) { this.idKategori = idKategori; }

    public String getKodeBuku() { return kodeBuku; }
    public void setKodeBuku(String kodeBuku) { this.kodeBuku = kodeBuku; }

    public String getJudulBuku() { return judulBuku; }
    public void setJudulBuku(String judulBuku) { this.judulBuku = judulBuku; }

    public String getPenulis() { return penulis; }
    public void setPenulis(String penulis) { this.penulis = penulis; }

    public String getPenerbit() { return penerbit; }
    public void setPenerbit(String penerbit) { this.penerbit = penerbit; }

    public Integer getTahunTerbit() { return tahunTerbit; }
    public void setTahunTerbit(Integer tahunTerbit) { this.tahunTerbit = tahunTerbit; }

    public String getIsbn() { return isbn; }
    public void setIsbn(String isbn) { this.isbn = isbn; }

    public String getLokasiRak() { return lokasiRak; }
    public void setLokasiRak(String lokasiRak) { this.lokasiRak = lokasiRak; }

    public int getStokTotal() { return stokTotal; }
    public void setStokTotal(int stokTotal) { this.stokTotal = stokTotal; }

    public int getStokTersedia() { return stokTersedia; }
    public void setStokTersedia(int stokTersedia) { this.stokTersedia = stokTersedia; }

    public String getKategoriNama() { return kategoriNama; }
    public void setKategoriNama(String kategoriNama) { this.kategoriNama = kategoriNama; }
}
