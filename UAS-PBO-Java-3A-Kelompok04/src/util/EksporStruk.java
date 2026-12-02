package util;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;

/**
 * Menyimpan teks struk ke file .txt atau .pdf.
 * PDF dibuat langsung dengan Java (tanpa library tambahan) memakai
 * font bawaan PDF "Courier", sehingga tampilan kolom struk tetap rapi.
 */
public final class EksporStruk {

    private static final float UKURAN_FONT = 9f;
    private static final float JARAK_BARIS = 11.5f;
    private static final float MARGIN = 18f;
    private static final int MAKS_KARAKTER = 36;              // lebar struk per baris
    private static final float LEBAR_KARAKTER = 0.6f * UKURAN_FONT; // Courier: 0.6 em

    private EksporStruk() {
    }

    /** Menyimpan struk sebagai file teks biasa (UTF-8). */
    public static void simpanTxt(File file, String teks) throws IOException {
        String isi = String.join(System.lineSeparator(), pecahBaris(teks)) + System.lineSeparator();
        Files.write(file.toPath(), isi.getBytes(StandardCharsets.UTF_8));
    }

    /** Menyimpan struk sebagai file PDF selebar kertas struk (+/- 80 mm). */
    public static void simpanPdf(File file, String teks) throws IOException {
        List<String> baris = new ArrayList<>();
        for (String b : pecahBaris(teks)) {
            baris.addAll(bungkusBaris(b));
        }

        float lebar = MARGIN * 2 + MAKS_KARAKTER * LEBAR_KARAKTER;
        float tinggi = MARGIN * 2 + baris.size() * JARAK_BARIS + 4;

        // ---- isi halaman (content stream) ----
        StringBuilder isi = new StringBuilder();
        isi.append("BT\n");
        isi.append(String.format(java.util.Locale.US, "/F1 %.1f Tf %.1f TL %.1f %.1f Td%n",
                UKURAN_FONT, JARAK_BARIS, MARGIN, tinggi - MARGIN - UKURAN_FONT));
        for (int i = 0; i < baris.size(); i++) {
            String b = baris.get(i);
            boolean tebal = i == 0 || b.startsWith("TOTAL"); // judul & total dicetak tebal
            if (tebal) {
                isi.append(String.format(java.util.Locale.US, "/F2 %.1f Tf%n", UKURAN_FONT));
            }
            isi.append('(').append(escape(b)).append(") Tj T*\n");
            if (tebal) {
                isi.append(String.format(java.util.Locale.US, "/F1 %.1f Tf%n", UKURAN_FONT));
            }
        }
        isi.append("ET\n");
        byte[] stream = isi.toString().getBytes(StandardCharsets.ISO_8859_1);

        // ---- objek-objek PDF ----
        String[] objek = {
            "<< /Type /Catalog /Pages 2 0 R >>",
            "<< /Type /Pages /Kids [3 0 R] /Count 1 >>",
            String.format(java.util.Locale.US,
                    "<< /Type /Page /Parent 2 0 R /MediaBox [0 0 %.1f %.1f] "
                    + "/Resources << /Font << /F1 5 0 R /F2 6 0 R >> >> /Contents 4 0 R >>", lebar, tinggi),
            null, // objek 4 = content stream (ditulis terpisah)
            "<< /Type /Font /Subtype /Type1 /BaseFont /Courier /Encoding /WinAnsiEncoding >>",
            "<< /Type /Font /Subtype /Type1 /BaseFont /Courier-Bold /Encoding /WinAnsiEncoding >>",
            "<< /Title (Struk Tiket - TiketKu) /Producer (TiketKu) >>"
        };

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        tulis(out, "%PDF-1.4\n");
        out.write(new byte[] {'%', (byte) 0xE2, (byte) 0xE3, (byte) 0xCF, (byte) 0xD3, '\n'});

        int[] posisi = new int[objek.length];
        for (int i = 0; i < objek.length; i++) {
            posisi[i] = out.size();
            tulis(out, (i + 1) + " 0 obj\n");
            if (objek[i] == null) {
                tulis(out, "<< /Length " + stream.length + " >>\nstream\n");
                out.write(stream);
                tulis(out, "endstream\n");
            } else {
                tulis(out, objek[i] + "\n");
            }
            tulis(out, "endobj\n");
        }

        int posisiXref = out.size();
        tulis(out, "xref\n0 " + (objek.length + 1) + "\n");
        tulis(out, "0000000000 65535 f \n");
        for (int p : posisi) {
            tulis(out, String.format("%010d 00000 n \n", p));
        }
        tulis(out, "trailer\n<< /Size " + (objek.length + 1) + " /Root 1 0 R /Info 7 0 R >>\n");
        tulis(out, "startxref\n" + posisiXref + "\n%%EOF\n");

        Files.write(file.toPath(), out.toByteArray());
    }

    // ================= helper =================

    private static List<String> pecahBaris(String teks) {
        List<String> hasil = new ArrayList<>();
        for (String b : teks.split("\\r?\\n", -1)) {
            hasil.add(b.replaceAll("\\s+$", ""));
        }
        while (!hasil.isEmpty() && hasil.get(hasil.size() - 1).isEmpty()) {
            hasil.remove(hasil.size() - 1); // buang baris kosong di akhir
        }
        return hasil;
    }

    /** Memecah baris yang lebih panjang dari lebar struk per kata. */
    private static List<String> bungkusBaris(String baris) {
        List<String> hasil = new ArrayList<>();
        String sisa = baris;
        while (sisa.length() > MAKS_KARAKTER) {
            int potong = sisa.lastIndexOf(' ', MAKS_KARAKTER);
            if (potong <= 0) {
                potong = MAKS_KARAKTER;
            }
            hasil.add(sisa.substring(0, potong).replaceAll("\\s+$", ""));
            sisa = sisa.substring(potong).trim();
        }
        hasil.add(sisa);
        return hasil;
    }

    /** Karakter khusus PDF harus di-escape; huruf di luar Latin-1 diganti '?'. */
    private static String escape(String s) {
        StringBuilder sb = new StringBuilder();
        for (char c : s.toCharArray()) {
            if (c == '\\' || c == '(' || c == ')') {
                sb.append('\\').append(c);
            } else if (c == ' ' || c == ' ') {
                sb.append(' '); // spasi khusus dari format angka
            } else if (c > 255) {
                sb.append('?');
            } else {
                sb.append(c);
            }
        }
        return sb.toString();
    }

    private static void tulis(ByteArrayOutputStream out, String s) throws IOException {
        out.write(s.getBytes(StandardCharsets.ISO_8859_1));
    }
}
