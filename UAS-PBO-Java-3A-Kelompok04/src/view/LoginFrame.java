package view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.sql.SQLException;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;

import dao.PenggunaDAO;
import model.Pengguna;

/**
 * Jendela login. Jika username & password cocok dengan tabel pengguna,
 * jendela ini ditutup lalu MainFrame dibuka.
 */
public class LoginFrame extends JFrame {

    private static final int LEBAR_FORM = 300;

    private final JTextField txtUsername = new JTextField();
    private final JPasswordField txtPassword = new JPasswordField();
    private final JCheckBox chkLihat = new JCheckBox("Tampilkan password");
    private final JButton btnLogin = new JButton("Login");
    private final JLabel lblPesan = new JLabel(" ");

    private final PenggunaDAO penggunaDAO = new PenggunaDAO();
    private final char karakterSamaran;

    public LoginFrame() {
        super("Login - TiketKuAsik");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);
        setLayout(new BorderLayout());

        add(buatHeader(), BorderLayout.NORTH);
        add(buatForm(), BorderLayout.CENTER);

        karakterSamaran = txtPassword.getEchoChar();
        pasangEvent();

        pack();
        setLocationRelativeTo(null);
    }

    private JPanel buatHeader() {
        JPanel h = new JPanel(new BorderLayout());
        h.setBackground(BasePanel.PRIMER);
        h.setBorder(BorderFactory.createEmptyBorder(18, 24, 18, 24));

        JLabel judul = new JLabel("♫ TiketKuAsik", SwingConstants.CENTER);
        judul.setFont(new Font("Segoe UI", Font.BOLD, 26));
        judul.setForeground(Color.WHITE);

        JLabel sub = new JLabel("Silakan login untuk melanjutkan", SwingConstants.CENTER);
        sub.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        sub.setForeground(new Color(0xE9DDF7));

        h.add(judul, BorderLayout.NORTH);
        h.add(sub, BorderLayout.SOUTH);
        return h;
    }

    private JPanel buatForm() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(Color.WHITE);
        p.setBorder(BorderFactory.createEmptyBorder(20, 28, 22, 28));

        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.weightx = 1;

        Dimension ukuranField = new Dimension(LEBAR_FORM, 32);
        txtUsername.setPreferredSize(ukuranField);
        txtPassword.setPreferredSize(ukuranField);
        txtUsername.setFont(BasePanel.FONT);
        txtPassword.setFont(BasePanel.FONT);

        c.gridy = 0;
        c.insets = new Insets(0, 0, 4, 0);
        p.add(label("Username"), c);
        c.gridy = 1;
        c.insets = new Insets(0, 0, 12, 0);
        p.add(txtUsername, c);
        c.gridy = 2;
        c.insets = new Insets(0, 0, 4, 0);
        p.add(label("Password"), c);
        c.gridy = 3;
        c.insets = new Insets(0, 0, 4, 0);
        p.add(txtPassword, c);

        chkLihat.setFont(BasePanel.FONT);
        chkLihat.setOpaque(false);
        c.gridy = 4;
        c.insets = new Insets(0, 0, 8, 0);
        p.add(chkLihat, c);

        // pesan error dibungkus HTML dengan lebar tetap -> teks panjang turun baris, tidak terpotong
        lblPesan.setFont(BasePanel.FONT);
        lblPesan.setForeground(BasePanel.MERAH);
        c.gridy = 5;
        c.insets = new Insets(0, 0, 10, 0);
        p.add(lblPesan, c);

        btnLogin.setFont(BasePanel.FONT_TEBAL);
        btnLogin.setBackground(BasePanel.PRIMER);
        btnLogin.setForeground(Color.WHITE);
        btnLogin.setFocusPainted(false);
        btnLogin.setPreferredSize(new Dimension(LEBAR_FORM, 36));
        c.gridy = 6;
        c.insets = new Insets(0, 0, 0, 0);
        p.add(btnLogin, c);

        return p;
    }

    private JLabel label(String teks) {
        JLabel l = new JLabel(teks);
        l.setFont(BasePanel.FONT_TEBAL);
        return l;
    }

    private void pasangEvent() {
        getRootPane().setDefaultButton(btnLogin);   // tekan Enter = klik Login
        btnLogin.addActionListener(e -> prosesLogin());
        chkLihat.addActionListener(e ->
                txtPassword.setEchoChar(chkLihat.isSelected() ? (char) 0 : karakterSamaran));
    }

    private void prosesLogin() {
        String username = txtUsername.getText().trim();
        String password = new String(txtPassword.getPassword());

        if (username.isEmpty() || password.isEmpty()) {
            tampilkanPesan("Username dan password wajib diisi.");
            (username.isEmpty() ? txtUsername : txtPassword).requestFocus();
            return;
        }

        try {
            Pengguna pengguna = penggunaDAO.login(username, password);
            if (pengguna == null) {
                tampilkanPesan("Username atau password salah.");
                txtPassword.setText("");
                txtPassword.requestFocus();
                return;
            }
            dispose();                                  // tutup jendela login
            new MainFrame(pengguna).setVisible(true);   // buka aplikasi utama
        } catch (SQLException ex) {
            tampilkanPesan("Gagal terhubung ke database: " + ex.getMessage());
        }
    }

    private void tampilkanPesan(String pesan) {
        lblPesan.setText("<html><div style='width:" + (LEBAR_FORM - 70) + "px'>"
                + pesan.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
                + "</div></html>");
        pack(); // sesuaikan tinggi jendela jika pesan lebih dari satu baris
    }
}
