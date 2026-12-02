package view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;

import koneksi.KoneksiDB;
import model.Pengguna;

/**
 * Jendela utama aplikasi. Berisi JTabbedPane dengan 5 panel.
 * Saat tab dipindah, refreshData() panel tersebut dipanggil
 * (POLYMORPHISM: tipe variabel BasePanel, objek aslinya PanelEvent, PanelStok, dst).
 */
public class MainFrame extends JFrame {

    private final JTabbedPane tabs = new JTabbedPane();
    private final Pengguna pengguna; // pengguna yang sedang login

    public MainFrame(Pengguna pengguna) {
        super("TiketKu - Sistem Penjualan Tiket Konser & Event");
        this.pengguna = pengguna;
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1150, 680));
        setLayout(new BorderLayout());

        add(buatHeader(), BorderLayout.NORTH);

        tabs.setFont(BasePanel.FONT_TEBAL);
        tambahTab("Penjualan Tiket", new PanelPenjualan());
        tambahTab("Zona & Stok Tiket", new PanelStok());
        tambahTab("Data Transaksi", new PanelTransaksi());
        tambahTab("Laporan Pendapatan", new PanelLaporan());
        tambahTab("Data Event", new PanelEvent());
        add(tabs, BorderLayout.CENTER);

        add(buatFooter(), BorderLayout.SOUTH);

        // event handling: pindah tab -> muat ulang data dari database
        tabs.addChangeListener(e -> refreshTabAktif());

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                KoneksiDB.tutupKoneksi();
            }
        });

        pack();
        setLocationRelativeTo(null);
        refreshTabAktif();
    }

    private void tambahTab(String judul, BasePanel panel) {
        tabs.addTab(judul, panel);
    }

    private void refreshTabAktif() {
        BasePanel aktif = (BasePanel) tabs.getSelectedComponent();
        if (aktif != null) {
            aktif.refreshData();
        }
    }

    private JPanel buatHeader() {
        JPanel h = new JPanel(new BorderLayout());
        h.setBackground(BasePanel.PRIMER);
        h.setBorder(BorderFactory.createEmptyBorder(12, 18, 12, 18));

        JLabel judul = new JLabel("♫ TiketKu");
        judul.setFont(new Font("Segoe UI", Font.BOLD, 24));
        judul.setForeground(Color.WHITE);

        JLabel sub = new JLabel("Sistem Penjualan Tiket Konser & Event");
        sub.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        sub.setForeground(new Color(0xE9DDF7));

        JPanel kiri = new JPanel(new BorderLayout());
        kiri.setOpaque(false);
        kiri.add(judul, BorderLayout.NORTH);
        kiri.add(sub, BorderLayout.SOUTH);
        h.add(kiri, BorderLayout.WEST);
        h.add(buatInfoPengguna(), BorderLayout.EAST);
        return h;
    }

    /** Nama pengguna yang login + tombol Logout di pojok kanan header. */
    private JPanel buatInfoPengguna() {
        JLabel lblUser = new JLabel("Login sebagai: " + pengguna.getNamaLengkap()
                + " (" + pengguna.getRole() + ")");
        lblUser.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblUser.setForeground(Color.WHITE);

        JButton btnLogout = new JButton("Logout");
        btnLogout.setFont(BasePanel.FONT_TEBAL);
        btnLogout.setBackground(BasePanel.AKSEN);
        btnLogout.setForeground(Color.WHITE);
        btnLogout.setFocusPainted(false);
        btnLogout.addActionListener(e -> logout());

        JPanel kanan = new JPanel(new BorderLayout(12, 0));
        kanan.setOpaque(false);
        kanan.add(lblUser, BorderLayout.CENTER);
        kanan.add(btnLogout, BorderLayout.EAST);

        JPanel bungkus = new JPanel(new java.awt.GridBagLayout()); // supaya posisinya di tengah vertikal
        bungkus.setOpaque(false);
        bungkus.add(kanan);
        return bungkus;
    }

    private void logout() {
        int pilih = JOptionPane.showConfirmDialog(this, "Yakin ingin logout?", "Logout",
                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (pilih == JOptionPane.YES_OPTION) {
            dispose();                          // tutup jendela utama
            new LoginFrame().setVisible(true);  // kembali ke jendela login
        }
    }

    private JPanel buatFooter() {
        JPanel f = new JPanel(new BorderLayout());
        f.setBorder(BorderFactory.createEmptyBorder(4, 12, 4, 12));
        JLabel status = new JLabel("● Terhubung ke database db_tiket_konser (MySQL/XAMPP)");
        status.setForeground(BasePanel.HIJAU);
        status.setFont(BasePanel.FONT);
        f.add(status, BorderLayout.WEST);
        JLabel ket = new JLabel("UAS Pemrograman Berorientasi Objek");
        ket.setFont(BasePanel.FONT);
        ket.setForeground(BasePanel.ABU);
        f.add(ket, BorderLayout.EAST);
        return f;
    }
}
