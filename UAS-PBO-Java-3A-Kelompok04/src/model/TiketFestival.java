package model;

/**
 * INHERITANCE: TiketFestival mewarisi Tiket.
 * POLYMORPHISM: harga normal tanpa tambahan/diskon.
 */
public class TiketFestival extends Tiket {

    public TiketFestival(Zona zona) {
        super(zona, null);
    }

    @Override
    public double hitungHarga() {
        return getHargaDasar();
    }

    @Override
    public String getFasilitas() {
        return "Area berdiri (standing) dekat panggung";
    }

    @Override
    public Kategori getKategori() {
        return Kategori.FESTIVAL;
    }

    @Override
    public boolean butuhPilihKursi() {
        return false;
    }
}
