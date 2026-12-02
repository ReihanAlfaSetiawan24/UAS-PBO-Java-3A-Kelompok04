package view;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridLayout;
import java.awt.Insets;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

import dao.TransaksiDAO;
import model.Kategori;
import model.Transaksi;
import service.PenjualanService;
import util.Format;

/**
 * Tab Data Transaksi: Read (cari + filter), Update nama pembeli,
 * Delete (pembatalan, stok dikembalikan).
 */
public class PanelTransaksi extends BasePanel {

    private static final String SEMUA_KATEGORI = "— Semua Kategori —";

    private final TransaksiDAO transaksiDAO = new TransaksiDAO();
    private final PenjualanService service = new PenjualanService();
    private List<Transaksi> dataTampil = new ArrayList<>();

    private final JTextField txtCari = new JTextField(18);
    private final JComboBox<Object> cmbFilterKategori = new JComboBox<>();

    private final JLabel lblId = new JLabel("-");
    private final JLabel lblDetail = new JLabel(" ");
    private final JTextField txtNama = new JTextField();
    private final JLabel lblRingkasan = new JLabel(" ");

    private final DefaultTableModel model = buatModel(
            "ID", "Tanggal", "Pembeli", "Event", "Zona", "Kategori", "Kursi", "Jml", "Total");
    private final JTable tabel = buatTabel(model);

    private final JButton btnUpdate = buatTombol("Update", PRIMER);
    private final JButton btnHapus = buatTombol("Hapus", MERAH);
    private final JButton btnBersih = buatTombol("Bersihkan", ABU);

    public PanelTransaksi() {
        cmbFilterKategori.addItem(SEMUA_KATEGORI);
        for (Kategori k : Kategori.values()) {
            cmbFilterKategori.addItem(k);
        }
        lebarKolom(tabel, 0, 40);   // ID
        lebarKolom(tabel, 1, 145);  // Tanggal
        lebarKolom(tabel, 2, 150);  // Pembeli
        lebarKolom(tabel, 3, 210);  // Event
        lebarKolom(tabel, 4, 160);  // Zona
        lebarKolom(tabel, 5, 100);  // Kategori
        lebarKolom(tabel, 6, 50);   // Kursi
        lebarKolom(tabel, 7, 40);   // Jml
        lebarKolom(tabel, 8, 115);  // Total
        rataKanan(tabel, 7, 8);
        lblRingkasan.setFont(FONT_TEBAL);
        lblRingkasan.setForeground(PRIMER);

        JPanel tengah = new JPanel(new BorderLayout(4, 4));
        tengah.setOpaque(false);
        tengah.add(bungkus(tabel, "Riwayat Transaksi"), BorderLayout.CENTER);
        tengah.add(lblRingkasan, BorderLayout.SOUTH);

        add(buatPanelFilter(), BorderLayout.NORTH);
        add(tengah, BorderLayout.CENTER);
        add(buatForm(), BorderLayout.EAST);

        pasangEvent();
        bersihkan();
    }

    private JPanel buatPanelFilter() {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT));
        p.setOpaque(false);
        p.add(new JLabel("Cari pembeli / event:"));
        p.add(txtCari);
        p.add(spasi(10));
        p.add(new JLabel("Kategori:"));
        p.add(cmbFilterKategori);
        return p;
    }

    private JPanel buatForm() {
        JPanel form = formPanel("Edit / Batalkan Transaksi");
        tambahBaris(form, 0, "ID Transaksi", lblId);
        tambahBaris(form, 1, "Nama Pembeli", txtNama);

        GridBagConstraints gc = new GridBagConstraints();
        gc.gridx = 0;
        gc.gridwidth = 2;
        gc.fill = GridBagConstraints.HORIZONTAL;
        gc.insets = new Insets(6, 6, 6, 6);
        gc.gridy = 2;
        form.add(lblDetail, gc);

        JPanel tombol = new JPanel(new GridLayout(1, 3, 6, 6));
        tombol.setOpaque(false);
        tombol.add(btnUpdate);
        tombol.add(btnHapus);
        tombol.add(btnBersih);
        gc.gridy = 3;
        gc.insets = new Insets(12, 6, 6, 6);
        form.add(tombol, gc);

        gc.gridy = 4;
        gc.weighty = 1;
        form.add(new JLabel("<html><small>Menghapus transaksi = membatalkan pembelian:"
                + " stok dikembalikan &amp; kursi VIP kembali tersedia.</small></html>"), gc);

        form.setPreferredSize(new Dimension(360, 10));
        return form;
    }

    private void pasangEvent() {
        saatMengetik(txtCari, k -> muatData());
        cmbFilterKategori.addActionListener(e -> muatData());
        tabel.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                isiForm();
            }
        });
        btnUpdate.addActionListener(e -> update());
        btnHapus.addActionListener(e -> hapus());
        btnBersih.addActionListener(e -> bersihkan());
    }

    @Override
    public void refreshData() {
        muatData();
    }

    /** READ + cari + filter */
    private void muatData() {
        try {
            Object fk = cmbFilterKategori.getSelectedItem();
            Kategori kategori = fk instanceof Kategori ? (Kategori) fk : null;
            dataTampil = transaksiDAO.cari(txtCari.getText(), kategori);

            model.setRowCount(0);
            double total = 0;
            int tiket = 0;
            for (Transaksi t : dataTampil) {
                model.addRow(new Object[] {
                    t.getIdTransaksi(), Format.tanggalJam(t.getTanggalBeli()), t.getNamaPembeli(),
                    t.getNamaEvent(), t.getNamaZona(), t.getKategori(),
                    t.getNomorKursi() == null ? "-" : t.getNomorKursi(),
                    t.getJumlah(), Format.rupiah(t.getTotalHarga())
                });
                total += t.getTotalHarga();
                tiket += t.getJumlah();
            }
            lblRingkasan.setText(dataTampil.size() + " transaksi  |  " + tiket
                    + " tiket  |  Total: " + Format.rupiah(total));
        } catch (SQLException ex) {
            errorDB(ex);
        }
    }

    private Transaksi getTerpilih() {
        int baris = tabel.getSelectedRow();
        return baris < 0 ? null : dataTampil.get(baris);
    }

    private void isiForm() {
        Transaksi t = getTerpilih();
        if (t == null) {
            return;
        }
        lblId.setText(String.valueOf(t.getIdTransaksi()));
        txtNama.setText(t.getNamaPembeli());
        lblDetail.setText("<html>" + t.getNamaEvent() + "<br>" + t.getNamaZona() + " ("
                + t.getKategori() + ")" + (t.getNomorKursi() != null ? ", kursi " + t.getNomorKursi() : "")
                + "<br>" + t.getJumlah() + " tiket = <b>" + Format.rupiah(t.getTotalHarga()) + "</b></html>");
        txtNama.setEnabled(true);
        btnUpdate.setEnabled(true);
        btnHapus.setEnabled(true);
    }

    /** UPDATE nama pembeli */
    private void update() {
        Transaksi t = getTerpilih();
        if (t == null) {
            peringatan("Pilih transaksi pada tabel terlebih dahulu.");
            return;
        }
        try {
            t.setNamaPembeli(txtNama.getText());
            if (transaksiDAO.update(t)) {
                info("Nama pembeli berhasil diperbarui.");
                bersihkan();
                muatData();
            }
        } catch (IllegalArgumentException ex) {
            peringatan(ex.getMessage());
        } catch (SQLException ex) {
            errorDB(ex);
        }
    }

    /** DELETE (batalkan transaksi) */
    private void hapus() {
        Transaksi t = getTerpilih();
        if (t == null) {
            peringatan("Pilih transaksi pada tabel terlebih dahulu.");
            return;
        }
        if (!konfirmasi("Batalkan & hapus transaksi #" + t.getIdTransaksi() + " atas nama "
                + t.getNamaPembeli() + "?\nStok " + t.getJumlah() + " tiket akan dikembalikan.")) {
            return;
        }
        try {
            if (service.hapusTransaksi(t.getIdTransaksi())) {
                info("Transaksi berhasil dihapus, stok dikembalikan.");
                bersihkan();
                muatData();
            } else {
                peringatan("Transaksi tidak ditemukan (mungkin sudah dihapus).");
                muatData();
            }
        } catch (SQLException ex) {
            errorDB(ex);
        }
    }

    private void bersihkan() {
        tabel.clearSelection();
        lblId.setText("-");
        txtNama.setText("");
        lblDetail.setText("Pilih baris pada tabel untuk mengedit.");
        txtNama.setEnabled(false);
        btnUpdate.setEnabled(false);
        btnHapus.setEnabled(false);
    }
}
