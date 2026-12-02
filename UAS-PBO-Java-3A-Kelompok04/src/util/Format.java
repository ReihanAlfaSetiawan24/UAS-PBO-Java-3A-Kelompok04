package util;

import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/**
 * Helper format tampilan (Rupiah & tanggal).
 */
public final class Format {

    private static final Locale ID = Locale.forLanguageTag("id-ID");
    private static final DateTimeFormatter TGL = DateTimeFormatter.ofPattern("dd MMM yyyy", ID);
    private static final DateTimeFormatter TGL_JAM = DateTimeFormatter.ofPattern("dd MMM yyyy HH:mm", ID);

    private Format() {
    }

    public static String rupiah(double nilai) {
        NumberFormat nf = NumberFormat.getNumberInstance(ID);
        nf.setMaximumFractionDigits(0);
        return "Rp " + nf.format(nilai);
    }

    public static String tanggal(LocalDate tgl) {
        return tgl == null ? "-" : tgl.format(TGL);
    }

    public static String tanggalJam(LocalDateTime waktu) {
        return waktu == null ? "-" : waktu.format(TGL_JAM);
    }

    /** Mengubah input angka seperti "250.000" / "250000" menjadi double. */
    public static double parseAngka(String teks, String namaField) {
        String bersih = teks == null ? "" : teks.trim().replace(".", "").replace(",", ".");
        if (bersih.isEmpty()) {
            throw new IllegalArgumentException(namaField + " wajib diisi.");
        }
        try {
            return Double.parseDouble(bersih);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(namaField + " harus berupa angka.");
        }
    }

    public static int parseInt(String teks, String namaField) {
        double nilai = parseAngka(teks, namaField);
        if (nilai != Math.floor(nilai)) {
            throw new IllegalArgumentException(namaField + " harus bilangan bulat.");
        }
        return (int) nilai;
    }
}
