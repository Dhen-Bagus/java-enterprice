package id.ac.budiluhur.pustaka.service;

import com.lowagie.text.Document;
import com.lowagie.text.Font;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import jakarta.servlet.http.HttpServletResponse;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.HorizontalAlignment;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.IOException;
import java.io.OutputStream;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** Ekspor laporan ke PDF (OpenPDF) dan Excel (Apache POI). */
public class LaporanExportService {

    private static final Locale ID = new Locale("id", "ID");

    public void writePdf(HttpServletResponse resp, Map<String, Object> ringkasan,
                         List<Map<String, Object>> populer, List<Map<String, Object>> kategori,
                         List<Map<String, Object>> tren, List<Map<String, Object>> transaksi)
            throws IOException {
        resp.setContentType("application/pdf");
        resp.setHeader("Content-Disposition", "attachment; filename=laporan-pustaka-kampus.pdf");
        Document doc = new Document(PageSize.A4, 36, 36, 36, 36);
        try {
            PdfWriter.getInstance(doc, resp.getOutputStream());
            doc.open();
            Font title = new Font(Font.HELVETICA, 16, Font.BOLD);
            Font h = new Font(Font.HELVETICA, 11, Font.BOLD);
            Font body = new Font(Font.HELVETICA, 9);

            doc.add(new Paragraph("LAPORAN PUSTAKA KAMPUS", title));
            doc.add(new Paragraph("Universitas Budi Luhur", body));
            doc.add(new Paragraph("Dicetak: " + LocalDate.now().format(
                    DateTimeFormatter.ofPattern("dd MMMM yyyy", ID)), body));
            doc.add(new Paragraph(" "));

            doc.add(new Paragraph("1. Ringkasan", h));
            PdfPTable r = new PdfPTable(new float[]{3, 2});
            r.setWidthPercentage(100);
            for (Map.Entry<String, Object> e : ringkasan.entrySet()) {
                r.addCell(cell(label(e.getKey()), body, false));
                r.addCell(cell(String.valueOf(e.getValue()), body, true));
            }
            doc.add(r);
            doc.add(new Paragraph(" "));

            doc.add(new Paragraph("2. Buku Paling Populer", h));
            doc.add(table(new String[]{"Judul", "Penulis", "Jumlah Dipinjam"}, body,
                    populer, new String[]{"judul", "penulis", "jumlah"}));
            doc.add(new Paragraph(" "));

            doc.add(new Paragraph("3. Distribusi Kategori", h));
            doc.add(table(new String[]{"Kategori", "Judul", "Stok"}, body,
                    kategori, new String[]{"kategori", "jumlahBuku", "totalStok"}));
            doc.add(new Paragraph(" "));

            doc.add(new Paragraph("4. Tren Peminjaman 6 Bulan", h));
            doc.add(table(new String[]{"Bulan", "Jumlah"}, body, tren, new String[]{"bulan", "jumlah"}));
            doc.add(new Paragraph(" "));

            doc.add(new Paragraph("5. Riwayat Transaksi Terbaru", h));
            doc.add(table(new String[]{"Kode", "Anggota", "Tanggal", "Status"}, body,
                    transaksi, new String[]{"kode", "nama", "tanggal", "status"}));
            doc.close();
        } catch (Exception e) {
            if (doc.isOpen()) {
                doc.close();
            }
            throw new IOException("Gagal membuat PDF: " + e.getMessage(), e);
        }
    }

    private PdfPCell cell(String text, Font font, boolean bold) {
        PdfPCell c = new PdfPCell(new Phrase(text == null ? "-" : text, font));
        c.setBorderWidth(0.5f);
        c.setPadding(4f);
        return c;
    }

    private PdfPTable table(String[] headers, Font font, List<Map<String, Object>> rows, String[] keys) {
        PdfPTable t = new PdfPTable(headers.length);
        t.setWidthPercentage(100);
        for (String h : headers) {
            PdfPCell c = new PdfPCell(new Phrase(h, font));
            c.setPadding(4f);
            t.addCell(c);
        }
        for (Map<String, Object> row : rows) {
            for (String k : keys) {
                Object v = row.get(k);
                String text = v instanceof LocalDate d ? d.format(DateTimeFormatter.ofPattern("dd/MM/yyyy", ID))
                        : String.valueOf(v);
                PdfPCell c = new PdfPCell(new Phrase(text == null ? "-" : text, font));
                c.setPadding(3f);
                t.addCell(c);
            }
        }
        return t;
    }

    public void writeXlsx(HttpServletResponse resp, Map<String, Object> ringkasan,
                          List<Map<String, Object>> populer, List<Map<String, Object>> kategori,
                          List<Map<String, Object>> tren, List<Map<String, Object>> transaksi)
            throws IOException {
        resp.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        resp.setHeader("Content-Disposition", "attachment; filename=laporan-pustaka-kampus.xlsx");
        try (Workbook wb = new XSSFWorkbook()) {
            CellStyle head = wb.createCellStyle();
            org.apache.poi.ss.usermodel.Font hf = wb.createFont();
            hf.setBold(true);
            hf.setColor(IndexedColors.WHITE.getIndex());
            head.setFont(hf);
            head.setFillForegroundColor(IndexedColors.DARK_GREEN.getIndex());
            head.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            head.setAlignment(HorizontalAlignment.CENTER);

            Sheet info = wb.createSheet("Ringkasan");
            int r = 0;
            for (Map.Entry<String, Object> e : ringkasan.entrySet()) {
                Row row = info.createRow(r++);
                row.createCell(0).setCellValue(label(e.getKey()));
                Cell c = row.createCell(1);
                if (e.getValue() instanceof Number n) {
                    c.setCellValue(n.doubleValue());
                } else {
                    c.setCellValue(String.valueOf(e.getValue()));
                }
            }
            info.setColumnWidth(0, 8000);
            info.setColumnWidth(1, 5000);

            sheet(wb, "Buku Populer", new String[]{"Judul", "Penulis", "Jumlah Dipinjam"},
                    populer, new String[]{"judul", "penulis", "jumlah"}, head);
            sheet(wb, "Kategori", new String[]{"Kategori", "Jumlah Judul", "Total Stok"},
                    kategori, new String[]{"kategori", "jumlahBuku", "totalStok"}, head);
            sheet(wb, "Tren Bulanan", new String[]{"Bulan", "Jumlah Peminjaman"},
                    tren, new String[]{"bulan", "jumlah"}, head);
            sheet(wb, "Transaksi", new String[]{"Kode", "Anggota", "NIM", "Tanggal", "Jatuh Tempo", "Status"},
                    transaksi, new String[]{"kode", "nama", "nim", "tanggal", "jatuhTempo", "status"}, head);

            try (OutputStream out = resp.getOutputStream()) {
                wb.write(out);
            }
        }
    }

    private void sheet(Workbook wb, String name, String[] headers, List<Map<String, Object>> rows,
                       String[] keys, CellStyle head) {
        Sheet s = wb.createSheet(name);
        Row header = s.createRow(0);
        for (int i = 0; i < headers.length; i++) {
            Cell c = header.createCell(i);
            c.setCellValue(headers[i]);
            c.setCellStyle(head);
            s.setColumnWidth(i, 6000);
        }
        int r = 1;
        for (Map<String, Object> row : rows) {
            Row rr = s.createRow(r++);
            for (int i = 0; i < keys.length; i++) {
                Object v = row.get(keys[i]);
                Cell c = rr.createCell(i);
                if (v instanceof Number n) {
                    c.setCellValue(n.doubleValue());
                } else if (v instanceof LocalDate d) {
                    c.setCellValue(d.format(DateTimeFormatter.ofPattern("dd/MM/yyyy", ID)));
                } else {
                    c.setCellValue(v == null ? "" : String.valueOf(v));
                }
            }
        }
    }

    private String label(String key) {
        return switch (key) {
            case "totalBuku" -> "Total Judul Buku";
            case "totalStok" -> "Total Stok";
            case "stokTersedia" -> "Stok Tersedia";
            case "totalAnggota" -> "Total Anggota";
            case "internal" -> "Mahasiswa Internal";
            case "eksternal" -> "Mahasiswa Eksternal";
            case "totalPetugas" -> "Total Petugas";
            case "totalAdmin" -> "Total Administrator";
            case "totalPeminjaman" -> "Total Peminjaman";
            case "peminjamanAktif" -> "Peminjaman Aktif";
            case "peminjamanSelesai" -> "Peminjaman Selesai";
            case "peminjamanTerlambat" -> "Peminjaman Terlambat";
            case "menungguPersetujuan" -> "Menunggu Persetujuan";
            case "menungguKonfirmasi" -> "Menunggu Konfirmasi";
            case "totalDenda" -> "Total Denda";
            case "bukuDipinjam" -> "Buku Sedang Dipinjam";
            default -> key;
        };
    }
}
