package model;

import java.time.LocalDate;

/**
 * Model data event/konser (ENCAPSULATION).
 */
public class Event {

    private int idEvent;
    private String namaEvent;
    private String lokasi;
    private LocalDate tanggal;

    public Event() {
    }

    public Event(int idEvent, String namaEvent, String lokasi, LocalDate tanggal) {
        this.idEvent = idEvent;
        setNamaEvent(namaEvent);
        setLokasi(lokasi);
        setTanggal(tanggal);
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
        if (namaEvent == null || namaEvent.trim().isEmpty()) {
            throw new IllegalArgumentException("Nama event wajib diisi.");
        }
        this.namaEvent = namaEvent.trim();
    }

    public String getLokasi() {
        return lokasi;
    }

    public void setLokasi(String lokasi) {
        if (lokasi == null || lokasi.trim().isEmpty()) {
            throw new IllegalArgumentException("Lokasi event wajib diisi.");
        }
        this.lokasi = lokasi.trim();
    }

    public LocalDate getTanggal() {
        return tanggal;
    }

    public void setTanggal(LocalDate tanggal) {
        if (tanggal == null) {
            throw new IllegalArgumentException("Tanggal event wajib diisi.");
        }
        this.tanggal = tanggal;
    }

    /** Ditampilkan di JComboBox. */
    @Override
    public String toString() {
        return namaEvent;
    }
}
