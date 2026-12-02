package model;

/**
 * ABSTRACTION: kelas abstrak induk semua jenis tiket.
 * Kelas ini tidak bisa dibuat objeknya langsung; yang dibuat adalah
 * subclass-nya (TiketVIP, TiketFestival, TiketEarlyBird).
 *
 * ENCAPSULATION: semua atribut private, diakses lewat getter/setter
 * yang memiliki validasi.
 */
public abstract class Tiket {

    private Zona zona;
    private String nomorKursi; // null untuk tiket tanpa kursi bernomor

    protected Tiket(Zona zona, String nomorKursi) {
        setZona(zona);
        this.nomorKursi = nomorKursi;
    }

    // ===== Method abstrak: WAJIB di-override oleh setiap subclass =====

    /** Menghitung harga jual satu tiket (aturannya berbeda per kategori). */
    public abstract double hitungHarga();

    /** Daftar fasilitas yang didapat pemegang tiket. */
    public abstract String getFasilitas();

    /** Kategori tiket. */
    public abstract Kategori getKategori();

    /** Apakah tiket ini memerlukan pemilihan kursi bernomor. */
    public abstract boolean butuhPilihKursi();

    // ===== Method konkret (diwarisi semua subclass) =====

    public double hitungTotal(int jumlah) {
        if (jumlah <= 0) {
            throw new IllegalArgumentException("Jumlah tiket minimal 1.");
        }
        return hitungHarga() * jumlah;
    }

    public String getRingkasan() {
        return getKategori().getLabel() + " - " + zona.getNamaZona()
                + (nomorKursi != null ? " (Kursi " + nomorKursi + ")" : "");
    }

    // ===== Getter & Setter =====

    public Zona getZona() {
        return zona;
    }

    public final void setZona(Zona zona) {
        if (zona == null) {
            throw new IllegalArgumentException("Zona tiket tidak boleh kosong.");
        }
        this.zona = zona;
    }

    public double getHargaDasar() {
        return zona.getHargaDasar();
    }

    public String getNomorKursi() {
        return nomorKursi;
    }

    public void setNomorKursi(String nomorKursi) {
        this.nomorKursi = nomorKursi;
    }
}
