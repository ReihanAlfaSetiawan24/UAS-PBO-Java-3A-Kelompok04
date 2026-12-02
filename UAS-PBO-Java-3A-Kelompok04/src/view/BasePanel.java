package view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.sql.SQLException;
import java.util.function.Consumer;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.border.TitledBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

/**
 * ABSTRACTION + INHERITANCE di sisi GUI: semua panel tab mewarisi kelas ini.
 * Setiap panel WAJIB mengimplementasikan refreshData() (dipanggil saat
 * tab dibuka), sedangkan helper tampilan dipakai bersama.
 */
public abstract class BasePanel extends JPanel {

    public static final Color PRIMER = new Color(0x5B2A86);
    public static final Color AKSEN = new Color(0xE0457B);
    public static final Color HIJAU = new Color(0x2E8B57);
    public static final Color MERAH = new Color(0xC0392B);
    public static final Color ABU = new Color(0x6C757D);
    public static final Color LATAR = new Color(0xF6F4FA);
    public static final Font FONT = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FONT_TEBAL = new Font("Segoe UI", Font.BOLD, 13);

    protected BasePanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        setBackground(LATAR);
    }

    /** Memuat ulang data dari database ke komponen GUI. */
    public abstract void refreshData();

    // ================= Helper komponen =================

    protected DefaultTableModel buatModel(String... kolom) {
        return new DefaultTableModel(kolom, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // tabel hanya untuk dibaca, edit lewat form
            }
        };
    }

    protected JTable buatTabel(DefaultTableModel model) {
        JTable tabel = new JTable(model) {
            // Tabel mengikuti lebar layar hanya jika semua kolom masih muat.
            // Jika kolom digeser lebih lebar, muncul scrollbar horizontal (bukan "...").
            @Override
            public boolean getScrollableTracksViewportWidth() {
                return getPreferredSize().width < getParent().getWidth();
            }
        };
        tabel.setRowHeight(26);
        tabel.setFont(FONT);
        tabel.getTableHeader().setFont(FONT_TEBAL);
        tabel.getTableHeader().setReorderingAllowed(false);
        tabel.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabel.setFillsViewportHeight(true);
        tabel.setAutoCreateRowSorter(false);

        // Saat batas kolom digeser, kolom lain tidak ikut menyempit;
        // tabel melebar dan muncul scrollbar horizontal.
        tabel.getTableHeader().addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mousePressed(java.awt.event.MouseEvent e) {
                tabel.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
            }

            @Override
            public void mouseReleased(java.awt.event.MouseEvent e) {
                tabel.setAutoResizeMode(JTable.AUTO_RESIZE_SUBSEQUENT_COLUMNS);
            }
        });
        return tabel;
    }

    protected void rataKanan(JTable tabel, int... kolom) {
        DefaultTableCellRenderer kanan = new DefaultTableCellRenderer();
        kanan.setHorizontalAlignment(JLabel.RIGHT);
        for (int k : kolom) {
            tabel.getColumnModel().getColumn(k).setCellRenderer(kanan);
        }
    }

    protected void lebarKolom(JTable tabel, int kolom, int lebar) {
        tabel.getColumnModel().getColumn(kolom).setPreferredWidth(lebar);
        if (lebar <= 60) {
            tabel.getColumnModel().getColumn(kolom).setMaxWidth(lebar + 20);
        }
    }

    protected JScrollPane bungkus(JTable tabel, String judul) {
        JScrollPane sp = new JScrollPane(tabel);
        sp.setBorder(judulBorder(judul));
        sp.getViewport().setBackground(Color.WHITE);
        return sp;
    }

    protected JButton buatTombol(String teks, Color warna) {
        JButton b = new JButton(teks);
        b.setFont(FONT_TEBAL);
        b.setBackground(warna);
        b.setForeground(Color.WHITE);
        b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setPreferredSize(new Dimension(110, 32));
        return b;
    }

    protected TitledBorder judulBorder(String judul) {
        TitledBorder tb = BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(0xD5CCE3)), judul);
        tb.setTitleFont(FONT_TEBAL);
        tb.setTitleColor(PRIMER);
        return tb;
    }

    protected JPanel panelPutih() {
        JPanel p = new JPanel();
        p.setBackground(Color.WHITE);
        return p;
    }

    /** Menambahkan pasangan label + komponen ke form GridBagLayout. */
    protected void tambahBaris(JPanel form, int baris, String label, JComponent komponen) {
        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(4, 6, 4, 6);
        gc.gridy = baris;
        gc.gridx = 0;
        gc.anchor = GridBagConstraints.WEST;
        JLabel lbl = new JLabel(label);
        lbl.setFont(FONT);
        form.add(lbl, gc);

        gc.gridx = 1;
        gc.weightx = 1;
        gc.fill = GridBagConstraints.HORIZONTAL;
        komponen.setFont(FONT);
        form.add(komponen, gc);
    }

    protected JPanel formPanel(String judul) {
        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(Color.WHITE);
        form.setBorder(BorderFactory.createCompoundBorder(judulBorder(judul),
                BorderFactory.createEmptyBorder(6, 6, 6, 6)));
        return form;
    }

    /** Pencarian langsung saat mengetik (event DocumentListener). */
    protected void saatMengetik(JTextField field, Consumer<String> aksi) {
        field.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                aksi.accept(field.getText());
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                aksi.accept(field.getText());
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                aksi.accept(field.getText());
            }
        });
    }

    // ================= Helper dialog =================

    protected void info(String pesan) {
        JOptionPane.showMessageDialog(this, pesan, "Informasi", JOptionPane.INFORMATION_MESSAGE);
    }

    protected void peringatan(String pesan) {
        JOptionPane.showMessageDialog(this, pesan, "Validasi", JOptionPane.WARNING_MESSAGE);
    }

    protected boolean konfirmasi(String pesan) {
        return JOptionPane.showConfirmDialog(this, pesan, "Konfirmasi",
                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE) == JOptionPane.YES_OPTION;
    }

    /** Menampilkan error database dengan pesan yang mudah dipahami. */
    protected void errorDB(SQLException e) {
        String pesan;
        if (e.getErrorCode() == 1451) {
            pesan = "Data tidak bisa dihapus karena masih dipakai oleh data transaksi.\n"
                    + "Hapus transaksi terkait terlebih dahulu.";
        } else if (e.getErrorCode() == 1062) {
            pesan = "Data duplikat: " + e.getMessage();
        } else {
            pesan = "Terjadi kesalahan database:\n" + e.getMessage();
        }
        JOptionPane.showMessageDialog(this, pesan, "Error Database", JOptionPane.ERROR_MESSAGE);
    }

    protected static Component spasi(int lebar) {
        return javax.swing.Box.createHorizontalStrut(lebar);
    }
}
