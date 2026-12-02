package koneksi;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Modul koneksi database (pola Singleton).
 * Hanya ada SATU objek Connection yang dipakai bersama oleh semua DAO,
 * sehingga transaksi database (commit/rollback) bisa melibatkan beberapa DAO.
 */
public class KoneksiDB {

    // Sesuaikan jika setting XAMPP kalian berbeda
    private static final String URL = "jdbc:mysql://localhost:3306/db_tiket_konser"
            + "?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Jakarta";
    private static final String USER = "root";
    private static final String PASSWORD = ""; // default XAMPP: tanpa password

    private static Connection connection;

    // Constructor private -> kelas ini tidak bisa di-instansiasi dari luar
    private KoneksiDB() {
    }

    public static Connection getConnection() throws SQLException {
        if (connection == null || connection.isClosed() || !connection.isValid(2)) {
            try {
                Class.forName("com.mysql.cj.jdbc.Driver");
            } catch (ClassNotFoundException e) {
                throw new SQLException("Driver MySQL tidak ditemukan. "
                        + "Pastikan file mysql-connector-j-*.jar ada di folder lib/.", e);
            }
            connection = DriverManager.getConnection(URL, USER, PASSWORD);
        }
        return connection;
    }

    public static void tutupKoneksi() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
            }
        } catch (SQLException e) {
            System.err.println("Gagal menutup koneksi: " + e.getMessage());
        }
    }
}
