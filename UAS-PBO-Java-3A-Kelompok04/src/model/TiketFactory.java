package model;

/**
 * Membuat objek subclass Tiket yang tepat berdasarkan kategori zona.
 * Hasilnya bertipe Tiket (tipe induk) -> contoh nyata polymorphism.
 */
public class TiketFactory {

    private TiketFactory() {
    }

    public static Tiket buatTiket(Zona zona, String nomorKursi) {
        switch (zona.getKategori()) {
            case VIP:
                return new TiketVIP(zona, nomorKursi);
            case EARLY_BIRD:
                return new TiketEarlyBird(zona);
            case FESTIVAL:
            default:
                return new TiketFestival(zona);
        }
    }

    public static Tiket buatTiket(Zona zona) {
        return buatTiket(zona, null);
    }
}
