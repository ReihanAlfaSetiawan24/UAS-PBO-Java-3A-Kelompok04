package dao;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import koneksi.KoneksiDB;
import model.Pengguna;
import util.HashPassword;

/**
 * Akses tabel pengguna untuk proses login.
 */
public class PenggunaDAO {

    /**
     * Mengecek username & password ke database.
     * @return objek Pengguna jika cocok, null jika username/password salah
     */
    public Pengguna login(String username, String password) throws SQLException {
        String sql = "SELECT id_pengguna, username, nama_lengkap, role FROM pengguna "
                + "WHERE username = ? AND password = ?";
        try (PreparedStatement ps = KoneksiDB.getConnection().prepareStatement(sql)) {
            ps.setString(1, username.trim());
            ps.setString(2, HashPassword.sha256(password));
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Pengguna(
                            rs.getInt("id_pengguna"),
                            rs.getString("username"),
                            rs.getString("nama_lengkap"),
                            rs.getString("role"));
                }
            }
        }
        return null;
    }
}
