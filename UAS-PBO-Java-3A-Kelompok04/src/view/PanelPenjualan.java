package view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridLayout;
import java.awt.Insets;
import java.io.File;
import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.JToggleButton;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingConstants;
import javax.swing.filechooser.FileNameExtensionFilter;

import dao.EventDAO;
import dao.KursiDAO;
import dao.ZonaDAO;
import model.Event;
import model.Kursi;
import model.Tiket;
import model.TiketFactory;
import model.Transaksi;
import model.Zona;
import service.PenjualanService;
import service.StokHabisException;
import util.EksporStruk;
import util.Format;

/**
 * Tab Penjualan Tiket: pemilihan event, zona, kursi (VIP), lalu checkout.
 */
public class PanelPenjualan extends BasePanel {

    private static final Color KURSI_KOSONG = Color.WHITE;
    private static final Color KURSI_DIPILIH = new Color(0xE0457B);
    private static final Color KURSI_TERJUAL = new Color(0xBDBDBD);

    private final EventDAO eventDAO = new EventDAO();
    private final ZonaDAO zonaDAO = new ZonaDAO();
    private final KursiDAO kursiDAO = new KursiDAO();
    private final PenjualanService service = new PenjualanService();

    private final JComboBox<Event> cmbEvent = new JComboBox<>();
    private final JComboBox<Zona> cmbZona = new JComboBox<>();
    private final JLabel lblKategori = new JLabel("-");
    private final JLabel lblHarga = new JLabel("-");
    private final JLabel lblFasilitas = new JLabel(" ");
    private final JTextField txtNama = new JTextField();
    private final JSpinner spnJumlah = new JSpinner(new SpinnerNumberModel(1, 1, 10, 1));
    private final JLabel lblTotal = new JLabel("Rp 0");
    private final JButton btnBeli = buatTombol("Beli Tiket", HIJAU);
    private final JButton btnReset = buatTombol("Reset", ABU);

    private final JPanel panelKursi = new JPanel();
    private final JLabel lblInfoKursi = new JLabel(" ", SwingConstants.CENTER);
    private final JTextArea txtStruk = new JTextArea();
    private final JButton btnSimpanStruk = buatTombol("Simpan Struk (TXT / PDF)", PRIMER);
    private String namaFileStruk = "Struk"; // nama file default saat disimpan

    // kursi yang sedang dipilih (Map menjaga urutan klik)
    private final Map<Integer, Kursi> kursiDipilih = new LinkedHashMap<>();

    private Tiket tiketAktif; // objek polymorphic sesuai kategori zona
    private boolean sedangMemuat = false;

    public PanelPenjualan() {
        lblTotal.setFont(new Font("Segoe UI", Font.BOLD, 20));
        lblTotal.setForeground(PRIMER);
        lblHarga.setFont(FONT_TEBAL);
        txtStruk.setEditable(false);
        txtStruk.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        txtStruk.setLineWrap(true);
        txtStruk.setWrapStyleWord(true);
        txtStruk.setText("Struk pembelian akan tampil di sini.");

        add(buatForm(), BorderLayout.WEST);
        add(buatPanelKursi(), BorderLayout.CENTER);
        add(buatPanelStruk(), BorderLayout.EAST);

        pasangEvent();
    }

    private JPanel buatForm() {
        JPanel form = formPanel("1. Data Pembelian");
        tambahBaris(form, 0, "Event", cmbEvent);
        tambahBaris(form, 1, "Zona", cmbZona);
        tambahBaris(form, 2, "Kategori", lblKategori);
        tambahBaris(form, 3, "Harga / tiket", lblHarga);

        GridBagConstraints gc = new GridBagConstraints();
        gc.gridx = 0;
        gc.gridwidth = 2;
        gc.gridy = 4;
        gc.fill = GridBagConstraints.HORIZONTAL;
        gc.insets = new Insets(2, 6, 8, 6);
        form.add(lblFasilitas, gc);

        tambahBaris(form, 5, "Nama Pembeli", txtNama);
        tambahBaris(form, 6, "Jumlah Tiket", spnJumlah);

        gc.gridy = 7;
        gc.insets = new Insets(14, 6, 2, 6);
        form.add(new JLabel("Total Bayar:"), gc);
        gc.gridy = 8;
        gc.insets = new Insets(0, 6, 10, 6);
        form.add(lblTotal, gc);

        JPanel tombol = new JPanel(new GridLayout(1, 2, 6, 6));
        tombol.setOpaque(false);
        tombol.add(btnBeli);
        tombol.add(btnReset);
        gc.gridy = 9;
        form.add(tombol, gc);

        gc.gridy = 10;
        gc.weighty = 1;
        form.add(new JLabel(" "), gc);

        form.setPreferredSize(new Dimension(390, 10));
        return form;
    }

    private JPanel buatPanelKursi() {
        JPanel wrap = new JPanel(new BorderLayout(6, 6));
        wrap.setBackground(Color.WHITE);
        wrap.setBorder(BorderFactory.createCompoundBorder(judulBorder("2. Pilih Kursi (khusus VIP)"),
                BorderFactory.createEmptyBorder(6, 6, 6, 6)));

        JLabel panggung = new JLabel("P A N G G U N G", SwingConstants.CENTER);
        panggung.setOpaque(true);
        panggung.setBackground(PRIMER);
        panggung.setForeground(Color.WHITE);
        panggung.setFont(FONT_TEBAL);
        panggung.setPreferredSize(new Dimension(10, 30));

        panelKursi.setBackground(Color.WHITE);
        JScrollPane sp = new JScrollPane(panelKursi);
        sp.setBorder(BorderFactory.createEmptyBorder());

        JPanel legenda = new JPanel(new FlowLayout(FlowLayout.CENTER, 14, 4));
        legenda.setOpaque(false);
        legenda.add(kotakLegenda(KURSI_KOSONG, "Tersedia"));
        legenda.add(kotakLegenda(KURSI_DIPILIH, "Dipilih"));
        legenda.add(kotakLegenda(KURSI_TERJUAL, "Terjual"));

        JPanel bawah = new JPanel(new BorderLayout());
        bawah.setOpaque(false);
        bawah.add(lblInfoKursi, BorderLayout.NORTH);
        bawah.add(legenda, BorderLayout.SOUTH);

        wrap.add(panggung, BorderLayout.NORTH);
        wrap.add(sp, BorderLayout.CENTER);
        wrap.add(bawah, BorderLayout.SOUTH);
        return wrap;
    }

    private JLabel kotakLegenda(Color warna, String teks) {
        JLabel l = new JLabel("  " + teks);
        l.setIcon(new javax.swing.Icon() {
            @Override
            public void paintIcon(java.awt.Component c, java.awt.Graphics g, int x, int y) {
                g.setColor(warna);
                g.fillRect(x, y, 14, 14);
                g.setColor(Color.GRAY);
                g.drawRect(x, y, 14, 14);
            }

            @Override
            public int getIconWidth() {
                return 15;
            }

            @Override
            public int getIconHeight() {
                return 15;
            }
        });
        return l;
    }

    private JPanel buatPanelStruk() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(Color.WHITE);
        p.setBorder(judulBorder("3. Struk"));
        p.add(new JScrollPane(txtStruk), BorderLayout.CENTER);

        // tombol simpan struk di bawah area struk
        btnSimpanStruk.setEnabled(false); // aktif setelah ada transaksi
        btnSimpanStruk.setPreferredSize(new Dimension(10, 34));
        JPanel bawah = new JPanel(new BorderLayout());
        bawah.setOpaque(false);
        bawah.setBorder(BorderFactory.createEmptyBorder(6, 4, 4, 4));
        bawah.add(btnSimpanStruk, BorderLayout.CENTER);
        p.add(bawah, BorderLayout.SOUTH);

        p.setPreferredSize(new Dimension(290, 10));
        return p;
    }

    private void pasangEvent() {
        cmbEvent.addActionListener(e -> {
            if (!sedangMemuat) {
                muatZona(null);
            }
        });
        cmbZona.addActionListener(e -> {
            if (!sedangMemuat) {
                zonaDipilih();
            }
        });
        spnJumlah.addChangeListener(e -> hitungTotal());
        btnBeli.addActionListener(e -> beli());
        btnReset.addActionListener(e -> reset());
        btnSimpanStruk.addActionListener(e -> simpanStruk());
    }

    @Override
    public void refreshData() {
        Event evLama = (Event) cmbEvent.getSelectedItem();
        Zona zLama = (Zona) cmbZona.getSelectedItem();
        sedangMemuat = true;
        try {
            cmbEvent.removeAllItems();
            for (Event ev : eventDAO.getAll()) {
                cmbEvent.addItem(ev);
                if (evLama != null && evLama.getIdEvent() == ev.getIdEvent()) {
                    cmbEvent.setSelectedItem(ev);
                }
            }
        } catch (SQLException ex) {
            errorDB(ex);
        } finally {
            sedangMemuat = false;
        }
        muatZona(zLama == null ? null : zLama.getIdZona());
    }

    private void muatZona(Integer idZonaDipilih) {
        Event ev = (Event) cmbEvent.getSelectedItem();
        sedangMemuat = true;
        try {
            cmbZona.removeAllItems();
            if (ev != null) {
                for (Zona z : zonaDAO.getByEvent(ev.getIdEvent())) {
                    cmbZona.addItem(z);
                    if (idZonaDipilih != null && idZonaDipilih == z.getIdZona()) {
                        cmbZona.setSelectedItem(z);
                    }
                }
            }
        } catch (SQLException ex) {
            errorDB(ex);
        } finally {
            sedangMemuat = false;
        }
        zonaDipilih();
    }

    /**
     * POLYMORPHISM: objek Tiket dibuat sesuai kategori zona, lalu
     * GUI menyesuaikan diri lewat butuhPilihKursi(), hitungHarga(), getFasilitas().
     */
    private void zonaDipilih() {
        Zona z = (Zona) cmbZona.getSelectedItem();
        kursiDipilih.clear();
        if (z == null) {
            tiketAktif = null;
            lblKategori.setText("-");
            lblHarga.setText("-");
            lblFasilitas.setText(" ");
            tampilkanKursi(new ArrayList<>());
            lblInfoKursi.setText("Belum ada zona untuk event ini.");
            hitungTotal();
            return;
        }
        tiketAktif = TiketFactory.buatTiket(z);
        lblKategori.setText(tiketAktif.getKategori().getLabel() + "  (sisa stok: " + z.getStok() + ")");
        lblHarga.setText(Format.rupiah(tiketAktif.hitungHarga()));
        lblFasilitas.setText("<html><i>" + tiketAktif.getFasilitas() + "</i></html>");

        boolean pakaiKursi = tiketAktif.butuhPilihKursi();
        spnJumlah.setEnabled(!pakaiKursi);
        if (pakaiKursi) {
            try {
                tampilkanKursi(kursiDAO.getByZona(z.getIdZona()));
                lblInfoKursi.setText("Klik kursi untuk memilih (bisa lebih dari satu).");
            } catch (SQLException ex) {
                errorDB(ex);
            }
        } else {
            tampilkanKursi(new ArrayList<>());
            lblInfoKursi.setText("Zona " + tiketAktif.getKategori().getLabel()
                    + " tanpa kursi bernomor (standing). Atur jumlah tiket di form.");
        }
        hitungTotal();
    }

    private void tampilkanKursi(List<Kursi> daftar) {
        panelKursi.removeAll();
        panelKursi.setLayout(new GridLayout(0, KursiDAO.KURSI_PER_BARIS, 8, 8));
        for (Kursi k : daftar) {
            JToggleButton tb = new JToggleButton(k.getNomorKursi());
            tb.setFont(FONT_TEBAL);
            tb.setFocusPainted(false);
            tb.setPreferredSize(new Dimension(64, 40));
            if (k.isTerjual()) {
                tb.setEnabled(false);
                tb.setBackground(KURSI_TERJUAL);
                tb.setToolTipText("Sudah terjual");
            } else {
                tb.setBackground(KURSI_KOSONG);
                tb.addActionListener(e -> {
                    if (tb.isSelected()) {
                        kursiDipilih.put(k.getIdKursi(), k);
                        tb.setBackground(KURSI_DIPILIH);
                        tb.setForeground(Color.WHITE);
                    } else {
                        kursiDipilih.remove(k.getIdKursi());
                        tb.setBackground(KURSI_KOSONG);
                        tb.setForeground(Color.BLACK);
                    }
                    hitungTotal();
                });
            }
            panelKursi.add(tb);
        }
        panelKursi.revalidate();
        panelKursi.repaint();
    }

    private int jumlahTiket() {
        if (tiketAktif == null) {
            return 0;
        }
        return tiketAktif.butuhPilihKursi() ? kursiDipilih.size() : (Integer) spnJumlah.getValue();
    }

    private void hitungTotal() {
        int n = jumlahTiket();
        lblTotal.setText(n == 0 ? "Rp 0" : Format.rupiah(tiketAktif.hitungTotal(n)) + "  (" + n + " tiket)");
    }

    private void beli() {
        Zona z = (Zona) cmbZona.getSelectedItem();
        if (z == null || tiketAktif == null) {
            peringatan("Pilih event dan zona terlebih dahulu.");
            return;
        }
        if (txtNama.getText().trim().isEmpty()) {
            peringatan("Nama pembeli wajib diisi.");
            txtNama.requestFocus();
            return;
        }
        int n = jumlahTiket();
        if (n == 0) {
            peringatan("Pilih minimal satu kursi.");
            return;
        }
        if (!konfirmasi("Beli " + n + " tiket " + tiketAktif.getKategori().getLabel()
                + " seharga " + Format.rupiah(tiketAktif.hitungTotal(n)) + "?")) {
            return;
        }
        try {
            List<Transaksi> hasil = service.jualTiket(z, txtNama.getText(),
                    n, new ArrayList<>(kursiDipilih.values()));
            tampilkanStruk(z, hasil);
            info("Pembelian berhasil! " + n + " tiket terjual.");
            txtNama.setText("");
            spnJumlah.setValue(1);
            muatZona(z.getIdZona()); // stok & kursi diperbarui
        } catch (StokHabisException ex) {
            peringatan(ex.getMessage());
            muatZona(z.getIdZona());
        } catch (IllegalArgumentException ex) {
            peringatan(ex.getMessage());
        } catch (SQLException ex) {
            errorDB(ex);
        }
    }

    private void tampilkanStruk(Zona z, List<Transaksi> daftar) {
        StringBuilder sb = new StringBuilder();
        String garis = "--------------------------------\n";
        sb.append("       STRUK TIKET EVENT\n").append(garis);
        sb.append("Tanggal : ").append(Format.tanggalJam(LocalDateTime.now())).append('\n');
        sb.append("Pembeli : ").append(daftar.get(0).getNamaPembeli()).append('\n');
        sb.append("Event   : ").append(z.getNamaEvent()).append('\n');
        sb.append("Zona    : ").append(z.getNamaZona()).append('\n');
        sb.append("Kategori: ").append(tiketAktif.getKategori().getLabel()).append('\n');
        sb.append(garis);
        double total = 0;
        for (Transaksi t : daftar) {
            String kursi = t.getIdKursi() != null ? cariNomorKursi(t.getIdKursi()) : "-";
            sb.append(String.format("#%-5d Kursi %-4s x%-3d%n", t.getIdTransaksi(), kursi, t.getJumlah()));
            sb.append(String.format("%32s%n", Format.rupiah(t.getTotalHarga())));
            total += t.getTotalHarga();
        }
        sb.append(garis);
        sb.append(String.format("TOTAL %26s%n", Format.rupiah(total)));
        sb.append(garis);
        sb.append("Fasilitas:\n").append(tiketAktif.getFasilitas()).append('\n');
        sb.append("\n   Terima kasih & selamat menonton!\n");
        txtStruk.setText(sb.toString());
        txtStruk.setCaretPosition(0);

        // nama file default, contoh: Struk_7_Rina_Amelia
        namaFileStruk = "Struk_" + daftar.get(0).getIdTransaksi() + "_"
                + daftar.get(0).getNamaPembeli().replaceAll("[^A-Za-z0-9]+", "_").replaceAll("^_+|_+$", "");
        btnSimpanStruk.setEnabled(true);
    }

    /** Menyimpan struk ke file .txt atau .pdf lewat jendela "Simpan". */
    private void simpanStruk() {
        FileNameExtensionFilter filterPdf = new FileNameExtensionFilter("Dokumen PDF (*.pdf)", "pdf");
        FileNameExtensionFilter filterTxt = new FileNameExtensionFilter("File Teks (*.txt)", "txt");

        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Simpan Struk");
        chooser.setAcceptAllFileFilterUsed(false);
        chooser.addChoosableFileFilter(filterPdf);
        chooser.addChoosableFileFilter(filterTxt);
        chooser.setFileFilter(filterPdf);
        chooser.setSelectedFile(new File(namaFileStruk + ".pdf"));

        // saat jenis file diganti, ekstensi nama file ikut berganti
        chooser.addPropertyChangeListener(JFileChooser.FILE_FILTER_CHANGED_PROPERTY, e -> {
            String ext = chooser.getFileFilter() == filterTxt ? ".txt" : ".pdf";
            chooser.setSelectedFile(new File(namaFileStruk + ext));
        });

        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return; // dibatalkan
        }

        File file = chooser.getSelectedFile();
        String nama = file.getName().toLowerCase();
        boolean pdf;
        if (nama.endsWith(".pdf")) {
            pdf = true;
        } else if (nama.endsWith(".txt")) {
            pdf = false;
        } else { // ekstensi belum ditulis -> ikuti jenis file yang dipilih
            pdf = chooser.getFileFilter() == filterPdf;
            file = new File(file.getParentFile(), file.getName() + (pdf ? ".pdf" : ".txt"));
        }

        if (file.exists() && !konfirmasi("File \"" + file.getName() + "\" sudah ada. Timpa file tersebut?")) {
            return;
        }

        try {
            if (pdf) {
                EksporStruk.simpanPdf(file, txtStruk.getText());
            } else {
                EksporStruk.simpanTxt(file, txtStruk.getText());
            }
            info("Struk berhasil disimpan:\n" + file.getAbsolutePath());
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Gagal menyimpan struk:\n" + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private String cariNomorKursi(int idKursi) {
        Kursi k = kursiDipilih.get(idKursi);
        return k == null ? "-" : k.getNomorKursi();
    }

    private void reset() {
        txtNama.setText("");
        spnJumlah.setValue(1);
        txtStruk.setText("Struk pembelian akan tampil di sini.");
        btnSimpanStruk.setEnabled(false);
        zonaDipilih();
    }
}
