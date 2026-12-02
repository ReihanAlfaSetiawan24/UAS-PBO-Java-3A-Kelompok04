package model;

/**
 * Satu baris rekap laporan pendapatan (per event & kategori).
 */
public class LaporanPendapatan {

    private final String namaEvent;
    private final Kategori kategori;
    private final int jumlahTransaksi;
    private final int tiketTerjual;
    private final double pendapatan;

    public LaporanPendapatan(String namaEvent, Kategori kategori, int jumlahTransaksi,
            int tiketTerjual, double pendapatan) {
        this.namaEvent = namaEvent;
        this.kategori = kategori;
        this.jumlahTransaksi = jumlahTransaksi;
        this.tiketTerjual = tiketTerjual;
        this.pendapatan = pendapatan;
    }

    public String getNamaEvent() {
        return namaEvent;
    }

    public Kategori getKategori() {
        return kategori;
    }

    public int getJumlahTransaksi() {
        return jumlahTransaksi;
    }

    public int getTiketTerjual() {
        return tiketTerjual;
    }

    public double getPendapatan() {
        return pendapatan;
    }
}
