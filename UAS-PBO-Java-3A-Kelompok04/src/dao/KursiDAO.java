package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import koneksi.KoneksiDB;
import model.Kursi;

/**
 * DAO tabel kursi (kursi bernomor untuk zona VIP).
 */
public class KursiDAO {

    public static final int KURSI_PER_BARIS = 5;

    public List<Kursi> getByZona(int idZona) throws SQLException {
        List<Kursi> hasil = new ArrayList<>();
        String sql = "SELECT id_kursi, id_zona, nomor_kursi, status FROM kursi "
                + "WHERE id_zona = ? ORDER BY LEFT(nomor_kursi, 1), CAST(SUBSTRING(nomor_kursi, 2) AS UNSIGNED)";
        try (PreparedStatement ps = KoneksiDB.getConnection().prepareStatement(sql)) {
            ps.setInt(1, idZona);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    hasil.add(new Kursi(
                            rs.getInt("id_kursi"),
                            rs.getInt("id_zona"),
                            rs.getString("nomor_kursi"),
                            "TERJUAL".equals(rs.getString("status"))));
                }
            }
        }
        return hasil;
    }

    /** Membuat kursi A1..A5, B1..B5, dst sebanyak jumlah. */
    public void generateKursi(int idZona, int jumlah) throws SQLException {
        String sql = "INSERT INTO kursi (id_zona, nomor_kursi) VALUES (?, ?)";
        Connection conn = KoneksiDB.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            for (int i = 0; i < jumlah; i++) {
                char baris = (char) ('A' + (i / KURSI_PER_BARIS));
                int nomor = (i % KURSI_PER_BARIS) + 1;
                ps.setInt(1, idZona);
                ps.setString(2, String.valueOf(baris) + nomor);
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }

    /** Hanya berhasil jika kursi masih TERSEDIA (mencegah kursi terjual dua kali). */
    public boolean tandaiTerjual(int idKursi) throws SQLException {
        String sql = "UPDATE kursi SET status = 'TERJUAL' WHERE id_kursi = ? AND status = 'TERSEDIA'";
        try (PreparedStatement ps = KoneksiDB.getConnection().prepareStatement(sql)) {
            ps.setInt(1, idKursi);
            return ps.executeUpdate() == 1;
        }
    }

    public boolean tandaiTersedia(int idKursi) throws SQLException {
        String sql = "UPDATE kursi SET status = 'TERSEDIA' WHERE id_kursi = ?";
        try (PreparedStatement ps = KoneksiDB.getConnection().prepareStatement(sql)) {
            ps.setInt(1, idKursi);
            return ps.executeUpdate() == 1;
        }
    }
}
