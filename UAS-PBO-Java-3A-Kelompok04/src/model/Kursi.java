package model;

/**
 * Model kursi bernomor (khusus zona VIP).
 */
public class Kursi {

    private int idKursi;
    private int idZona;
    private String nomorKursi;
    private boolean terjual;

    public Kursi(int idKursi, int idZona, String nomorKursi, boolean terjual) {
        this.idKursi = idKursi;
        this.idZona = idZona;
        this.nomorKursi = nomorKursi;
        this.terjual = terjual;
    }

    public int getIdKursi() {
        return idKursi;
    }

    public int getIdZona() {
        return idZona;
    }

    public String getNomorKursi() {
        return nomorKursi;
    }

    public boolean isTerjual() {
        return terjual;
    }

    public void setTerjual(boolean terjual) {
        this.terjual = terjual;
    }
}
