package model;

import java.time.LocalDateTime;

/**
 * Model transaksi penjualan tiket (ENCAPSULATION).
 */
public class Transaksi {

    private int idTransaksi;
    private int idZona;
    private Integer idKursi; // null jika tiket tanpa kursi
    private String namaPembeli;
    private int jumlah;
    private double totalHarga;
    private LocalDateTime tanggalBeli;

    // Field tampilan (hasil JOIN)
    private String namaEvent;
    private String namaZona;
    private Kategori kategori;
    private String nomorKursi;

    public Transaksi() {
    }

    public int getIdTransaksi() {
        return idTransaksi;
    }

    public void setIdTransaksi(int idTransaksi) {
        this.idTransaksi = idTransaksi;
    }

    public int getIdZona() {
        return idZona;
    }

    public void setIdZona(int idZona) {
        this.idZona = idZona;
    }

    public Integer getIdKursi() {
        return idKursi;
    }

    public void setIdKursi(Integer idKursi) {
        this.idKursi = idKursi;
    }

    public String getNamaPembeli() {
        return namaPembeli;
    }

    public void setNamaPembeli(String namaPembeli) {
        if (namaPembeli == null || namaPembeli.trim().isEmpty()) {
            throw new IllegalArgumentException("Nama pembeli wajib diisi.");
        }
        if (namaPembeli.trim().length() > 100) {
            throw new IllegalArgumentException("Nama pembeli maksimal 100 karakter.");
        }
        this.namaPembeli = namaPembeli.trim();
    }

    public int getJumlah() {
        return jumlah;
    }

    public void setJumlah(int jumlah) {
        if (jumlah <= 0) {
            throw new IllegalArgumentException("Jumlah tiket minimal 1.");
        }
        this.jumlah = jumlah;
    }

    public double getTotalHarga() {
        return totalHarga;
    }

    public void setTotalHarga(double totalHarga) {
        if (totalHarga < 0) {
            throw new IllegalArgumentException("Total harga tidak valid.");
        }
        this.totalHarga = totalHarga;
    }

    public LocalDateTime getTanggalBeli() {
        return tanggalBeli;
    }

    public void setTanggalBeli(LocalDateTime tanggalBeli) {
        this.tanggalBeli = tanggalBeli;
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
        this.namaZona = namaZona;
    }

    public Kategori getKategori() {
        return kategori;
    }

    public void setKategori(Kategori kategori) {
        this.kategori = kategori;
    }

    public String getNomorKursi() {
        return nomorKursi;
    }

    public void setNomorKursi(String nomorKursi) {
        this.nomorKursi = nomorKursi;
    }
}
