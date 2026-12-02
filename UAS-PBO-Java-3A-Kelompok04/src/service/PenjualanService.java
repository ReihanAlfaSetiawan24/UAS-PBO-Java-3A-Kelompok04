package service;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import dao.KursiDAO;
import dao.TransaksiDAO;
import dao.ZonaDAO;
import koneksi.KoneksiDB;
import model.Kursi;
import model.Tiket;
import model.TiketFactory;
import model.Transaksi;
import model.Zona;

/**
 * Logika bisnis penjualan tiket.
 * Semua langkah (kurangi stok, tandai kursi, simpan transaksi) dijalankan
 * dalam SATU transaksi database: jika salah satu gagal -> rollback.
 */
public class PenjualanService {

    private final ZonaDAO zonaDAO = new ZonaDAO();
    private final KursiDAO kursiDAO = new KursiDAO();
    private final TransaksiDAO transaksiDAO = new TransaksiDAO();

    /**
     * Menjual tiket. POLYMORPHISM: objek Tiket dibuat lewat factory, lalu
     * hitungHarga() & butuhPilihKursi() dipanggil tanpa peduli subclass-nya.
     *
     * @param kursiDipilih wajib diisi untuk tiket yang butuh kursi (VIP)
     * @param jumlah       dipakai untuk tiket tanpa kursi (Festival / Early Bird)
     */
    public List<Transaksi> jualTiket(Zona zona, String namaPembeli, int jumlah,
            List<Kursi> kursiDipilih) throws SQLException, StokHabisException {

        Tiket tiket = TiketFactory.buatTiket(zona);
        List<Transaksi> hasil = new ArrayList<>();

        // validasi awal di sisi aplikasi
        if (tiket.butuhPilihKursi()) {
            if (kursiDipilih == null || kursiDipilih.isEmpty()) {
                throw new IllegalArgumentException("Pilih minimal satu kursi.");
            }
        } else if (jumlah <= 0) {
            throw new IllegalArgumentException("Jumlah tiket minimal 1.");
        }

        Connection conn = KoneksiDB.getConnection();
        try {
            conn.setAutoCommit(false);

            if (tiket.butuhPilihKursi()) {
                // satu transaksi per kursi
                for (Kursi k : kursiDipilih) {
                    if (!kursiDAO.tandaiTerjual(k.getIdKursi())) {
                        throw new StokHabisException("Kursi " + k.getNomorKursi() + " sudah terjual.");
                    }
                    if (!zonaDAO.kurangiStok(zona.getIdZona(), 1)) {
                        throw new StokHabisException("Stok zona " + zona.getNamaZona() + " habis.");
                    }
                    tiket.setNomorKursi(k.getNomorKursi());
                    hasil.add(simpan(zona, k.getIdKursi(), namaPembeli, 1, tiket.hitungTotal(1)));
                }
            } else {
                if (!zonaDAO.kurangiStok(zona.getIdZona(), jumlah)) {
                    throw new StokHabisException("Stok tidak mencukupi. Sisa stok "
                            + zona.getNamaZona() + ": " + zonaDAO.getById(zona.getIdZona()).getStok());
                }
                hasil.add(simpan(zona, null, namaPembeli, jumlah, tiket.hitungTotal(jumlah)));
            }

            conn.commit();
            return hasil;
        } catch (SQLException | StokHabisException | RuntimeException e) {
            conn.rollback();
            throw e;
        } finally {
            conn.setAutoCommit(true);
        }
    }

    private Transaksi simpan(Zona zona, Integer idKursi, String nama, int jumlah, double total)
            throws SQLException {
        Transaksi t = new Transaksi();
        t.setIdZona(zona.getIdZona());
        t.setIdKursi(idKursi);
        t.setNamaPembeli(nama);
        t.setJumlah(jumlah);
        t.setTotalHarga(total);
        transaksiDAO.insert(t);
        return t;
    }

    /**
     * Menghapus (membatalkan) transaksi: stok dikembalikan dan kursi
     * kembali TERSEDIA.
     */
    public boolean hapusTransaksi(int idTransaksi) throws SQLException {
        Transaksi t = transaksiDAO.getById(idTransaksi);
        if (t == null) {
            return false;
        }
        Connection conn = KoneksiDB.getConnection();
        try {
            conn.setAutoCommit(false);
            transaksiDAO.delete(idTransaksi);
            zonaDAO.tambahStok(t.getIdZona(), t.getJumlah());
            if (t.getIdKursi() != null) {
                kursiDAO.tandaiTersedia(t.getIdKursi());
            }
            conn.commit();
            return true;
        } catch (SQLException | RuntimeException e) {
            conn.rollback();
            throw e;
        } finally {
            conn.setAutoCommit(true);
        }
    }
}
