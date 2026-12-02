package dao;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import koneksi.KoneksiDB;
import model.Kategori;
import model.LaporanPendapatan;

/**
 * DAO laporan pendapatan (agregasi SUM / COUNT / GROUP BY).
 */
public class LaporanDAO {

    /** @param idEvent null = semua event */
    public List<LaporanPendapatan> getRekap(Integer idEvent) throws SQLException {
        String sql = "SELECT e.nama_event, z.kategori, "
                + "COUNT(t.id_transaksi) AS jml_transaksi, "
                + "COALESCE(SUM(t.jumlah), 0) AS tiket_terjual, "
                + "COALESCE(SUM(t.total_harga), 0) AS pendapatan "
                + "FROM zona z "
                + "JOIN event e ON z.id_event = e.id_event "
                + "LEFT JOIN transaksi t ON t.id_zona = z.id_zona "
                + (idEvent != null ? "WHERE e.id_event = ? " : "")
                + "GROUP BY e.id_event, e.nama_event, e.tanggal, z.kategori "
                + "ORDER BY e.tanggal, z.kategori";

        List<LaporanPendapatan> hasil = new ArrayList<>();
        try (PreparedStatement ps = KoneksiDB.getConnection().prepareStatement(sql)) {
            if (idEvent != null) {
                ps.setInt(1, idEvent);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    hasil.add(new LaporanPendapatan(
                            rs.getString("nama_event"),
                            Kategori.valueOf(rs.getString("kategori")),
                            rs.getInt("jml_transaksi"),
                            rs.getInt("tiket_terjual"),
                            rs.getDouble("pendapatan")));
                }
            }
        }
        return hasil;
    }
}
