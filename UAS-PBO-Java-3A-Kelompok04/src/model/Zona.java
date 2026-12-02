package model;

/**
 * Model zona tiket + stok (ENCAPSULATION dengan validasi di setter).
 */
public class Zona {

    private int idZona;
    private int idEvent;
    private String namaEvent; // hasil JOIN, hanya untuk tampilan
    private String namaZona;
    private Kategori kategori;
    private double hargaDasar;
    private int kuota;
    private int stok;

    public Zona() {
    }

    public Zona(int idZona, int idEvent, String namaZona, Kategori kategori,
            double hargaDasar, int kuota, int stok) {
        this.idZona = idZona;
        this.idEvent = idEvent;
        setNamaZona(namaZona);
        setKategori(kategori);
        setHargaDasar(hargaDasar);
        setKuota(kuota);
        setStok(stok);
    }

    public int getTerjual() {
        return kuota - stok;
    }

    public boolean isTersedia(int jumlah) {
        return jumlah > 0 && stok >= jumlah;
    }

    // ===== Getter & Setter =====

    public int getIdZona() {
        return idZona;
    }

    public void setIdZona(int idZona) {
        this.idZona = idZona;
    }

    public int getIdEvent() {
        return idEvent;
    }

    public void setIdEvent(int idEvent) {
        this.idEvent = idEvent;
    }

    public String getNamaEvent() {
        return namaEvent;
    }

    public void setNamaEvent(String namaEvent) {
        this.namaEvent = namaEvent;
    }

    public String getNamaZona() {
        return namaZona;
    }

    public void setNamaZona(String namaZona) {
        if (namaZona == null || namaZona.trim().isEmpty()) {
            throw new IllegalArgumentException("Nama zona wajib diisi.");
        }
        this.namaZona = namaZona.trim();
    }

    public Kategori getKategori() {
        return kategori;
    }

    public void setKategori(Kategori kategori) {
        if (kategori == null) {
            throw new IllegalArgumentException("Kategori wajib dipilih.");
        }
        this.kategori = kategori;
    }

    public double getHargaDasar() {
        return hargaDasar;
    }

    public void setHargaDasar(double hargaDasar) {
        if (hargaDasar <= 0) {
            throw new IllegalArgumentException("Harga dasar harus lebih dari 0.");
        }
        this.hargaDasar = hargaDasar;
    }

    public int getKuota() {
        return kuota;
    }

    public void setKuota(int kuota) {
        if (kuota <= 0) {
            throw new IllegalArgumentException("Kuota harus lebih dari 0.");
        }
        this.kuota = kuota;
    }

    public int getStok() {
        return stok;
    }

    public void setStok(int stok) {
        if (stok < 0) {
            throw new IllegalArgumentException("Stok tidak boleh negatif.");
        }
        if (kuota > 0 && stok > kuota) {
            throw new IllegalArgumentException("Stok tidak boleh melebihi kuota (" + kuota + ").");
        }
        this.stok = stok;
    }

    /** Ditampilkan di JComboBox halaman penjualan. */
    @Override
    public String toString() {
        return namaZona + " [" + kategori.getLabel() + "] - sisa " + stok;
    }
}
