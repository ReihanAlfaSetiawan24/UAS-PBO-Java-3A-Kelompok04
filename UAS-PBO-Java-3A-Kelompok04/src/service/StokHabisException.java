package service;

/**
 * Exception khusus (custom exception) saat stok tiket / kursi tidak mencukupi.
 */
public class StokHabisException extends Exception {

    public StokHabisException(String pesan) {
        super(pesan);
    }
}
