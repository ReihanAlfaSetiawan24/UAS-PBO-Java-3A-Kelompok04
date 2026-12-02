package app;

import java.sql.SQLException;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

import koneksi.KoneksiDB;
import view.LoginFrame;

/**
 * Titik masuk aplikasi. Jalankan file ini (klik "Run" di VS Code).
 */
public class Main {

    public static void main(String[] args) {
        aturTampilan();

        SwingUtilities.invokeLater(() -> {
            try {
                KoneksiDB.getConnection(); // cek koneksi sebelum membuka jendela
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(null,
                        "Gagal terhubung ke database!\n\n" + e.getMessage()
                        + "\n\nPeriksa:\n"
                        + "1. Apache & MySQL di XAMPP Control Panel sudah Start\n"
                        + "2. File database/db_tiket_konser.sql sudah di-import\n"
                        + "3. File mysql-connector-j-*.jar ada di folder lib/",
                        "Koneksi Database", JOptionPane.ERROR_MESSAGE);
                System.exit(1);
            }
            new LoginFrame().setVisible(true); // mulai dari jendela login
        });
    }

    private static void aturTampilan() {
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (Exception e) {
            // jika Nimbus tidak tersedia, pakai tampilan default
        }
    }
}
