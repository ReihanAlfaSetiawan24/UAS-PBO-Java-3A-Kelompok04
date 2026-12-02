package model;

/**
 * INHERITANCE: TiketEarlyBird mewarisi TiketFestival (hirarki bertingkat:
 * Tiket -> TiketFestival -> TiketEarlyBird).
 * POLYMORPHISM: override hitungHarga() dengan diskon 20%,
 * dan memakai super.getFasilitas() untuk menambah keterangan.
 */
public class TiketEarlyBird extends TiketFestival {

    public static final double DISKON = 0.20;

    public TiketEarlyBird(Zona zona) {
        super(zona);
    }

    @Override
    public double hitungHarga() {
        // memanggil perhitungan induk lalu diberi diskon
        return super.hitungHarga() * (1 - DISKON);
    }

    @Override
    public String getFasilitas() {
        return super.getFasilitas() + " + harga diskon 20% (kuota terbatas)";
    }

    @Override
    public Kategori getKategori() {
        return Kategori.EARLY_BIRD;
    }
}
