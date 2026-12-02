package model;

/**
 * INHERITANCE: TiketVIP mewarisi Tiket.
 * POLYMORPHISM: override hitungHarga(), getFasilitas(), butuhPilihKursi().
 */
public class TiketVIP extends Tiket {

    public static final double PENGALI_HARGA = 1.5;
    public static final double BIAYA_LAYANAN = 50_000;

    public TiketVIP(Zona zona, String nomorKursi) {
        super(zona, nomorKursi);
    }

    @Override
    public double hitungHarga() {
        // harga dasar x 1.5 + biaya layanan eksklusif
        return getHargaDasar() * PENGALI_HARGA + BIAYA_LAYANAN;
    }

    @Override
    public String getFasilitas() {
        return "Kursi bernomor, akses VIP Lounge, free merchandise, jalur masuk khusus";
    }

    @Override
    public Kategori getKategori() {
        return Kategori.VIP;
    }

    @Override
    public boolean butuhPilihKursi() {
        return true;
    }
}
