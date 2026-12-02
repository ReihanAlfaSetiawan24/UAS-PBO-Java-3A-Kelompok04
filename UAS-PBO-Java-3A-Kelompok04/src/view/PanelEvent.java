package view;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SpinnerDateModel;
import javax.swing.table.DefaultTableModel;

import dao.EventDAO;
import model.Event;
import util.Format;

/**
 * Tab Data Event: CRUD lengkap untuk tabel event.
 */
public class PanelEvent extends BasePanel {

    private final EventDAO eventDAO = new EventDAO();
    private List<Event> dataTampil = new ArrayList<>();

    private final JTextField txtCari = new JTextField(20);
    private final JTextField txtNama = new JTextField(20);
    private final JTextField txtLokasi = new JTextField(20);
    private final JSpinner spnTanggal = new JSpinner(new SpinnerDateModel());
    private final JLabel lblId = new JLabel("-");

    private final DefaultTableModel model = buatModel("ID", "Nama Event", "Lokasi", "Tanggal");
    private final JTable tabel = buatTabel(model);

    private final JButton btnTambah = buatTombol("Tambah", HIJAU);
    private final JButton btnUpdate = buatTombol("Update", PRIMER);
    private final JButton btnHapus = buatTombol("Hapus", MERAH);
    private final JButton btnBersih = buatTombol("Bersihkan", ABU);

    public PanelEvent() {
        spnTanggal.setEditor(new JSpinner.DateEditor(spnTanggal, "dd-MM-yyyy"));
        lebarKolom(tabel, 0, 50);

        add(buatPanelCari(), BorderLayout.NORTH);
        add(bungkus(tabel, "Daftar Event"), BorderLayout.CENTER);
        add(buatForm(), BorderLayout.EAST);

        pasangEvent();
        aturTombol(false);
    }

    private JPanel buatPanelCari() {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT));
        p.setOpaque(false);
        p.add(new JLabel("Cari (nama / lokasi):"));
        p.add(txtCari);
        return p;
    }

    private JPanel buatForm() {
        JPanel form = formPanel("Form Event");
        tambahBaris(form, 0, "ID Event", lblId);
        tambahBaris(form, 1, "Nama Event", txtNama);
        tambahBaris(form, 2, "Lokasi", txtLokasi);
        tambahBaris(form, 3, "Tanggal", spnTanggal);

        JPanel tombol = new JPanel(new java.awt.GridLayout(2, 2, 6, 6));
        tombol.setOpaque(false);
        tombol.add(btnTambah);
        tombol.add(btnUpdate);
        tombol.add(btnHapus);
        tombol.add(btnBersih);

        GridBagConstraints gc = new GridBagConstraints();
        gc.gridy = 4;
        gc.gridx = 0;
        gc.gridwidth = 2;
        gc.insets = new java.awt.Insets(12, 6, 6, 6);
        gc.fill = GridBagConstraints.HORIZONTAL;
        form.add(tombol, gc);

        gc.gridy = 5;
        gc.weighty = 1;
        form.add(new JLabel(" "), gc);

        JPanel wrap = new JPanel(new BorderLayout());
        wrap.setOpaque(false);
        wrap.add(form, BorderLayout.CENTER);
        wrap.setPreferredSize(new java.awt.Dimension(340, 10));
        return wrap;
    }

    private void pasangEvent() {
        saatMengetik(txtCari, keyword -> muatData());

        // klik baris tabel -> isi form
        tabel.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                isiFormDariTabel();
            }
        });

        btnTambah.addActionListener(e -> tambah());
        btnUpdate.addActionListener(e -> update());
        btnHapus.addActionListener(e -> hapus());
        btnBersih.addActionListener(e -> bersihkanForm());
    }

    @Override
    public void refreshData() {
        muatData();
    }

    /** READ + pencarian */
    private void muatData() {
        try {
            dataTampil = eventDAO.cari(txtCari.getText());
            model.setRowCount(0);
            for (Event ev : dataTampil) {
                model.addRow(new Object[] {
                    ev.getIdEvent(), ev.getNamaEvent(), ev.getLokasi(), Format.tanggal(ev.getTanggal())
                });
            }
        } catch (SQLException ex) {
            errorDB(ex);
        }
    }

    private Event ambilDariForm() {
        Event ev = new Event();
        ev.setNamaEvent(txtNama.getText());
        ev.setLokasi(txtLokasi.getText());
        Date tgl = (Date) spnTanggal.getValue();
        ev.setTanggal(tgl.toInstant().atZone(ZoneId.systemDefault()).toLocalDate());
        return ev;
    }

    private void tambah() {
        try {
            Event ev = ambilDariForm();
            if (ev.getTanggal().isBefore(LocalDate.now())) {
                peringatan("Tanggal event tidak boleh di masa lalu.");
                return;
            }
            if (eventDAO.insert(ev)) {
                info("Event berhasil ditambahkan.");
                bersihkanForm();
                muatData();
            }
        } catch (IllegalArgumentException ex) {
            peringatan(ex.getMessage());
        } catch (SQLException ex) {
            errorDB(ex);
        }
    }

    /** UPDATE */
    private void update() {
        Event terpilih = getTerpilih();
        if (terpilih == null) {
            peringatan("Pilih event pada tabel terlebih dahulu.");
            return;
        }
        try {
            Event ev = ambilDariForm();
            ev.setIdEvent(terpilih.getIdEvent());
            if (eventDAO.update(ev)) {
                info("Data event berhasil diperbarui.");
                bersihkanForm();
                muatData();
            }
        } catch (IllegalArgumentException ex) {
            peringatan(ex.getMessage());
        } catch (SQLException ex) {
            errorDB(ex);
        }
    }

    /** DELETE */
    private void hapus() {
        Event terpilih = getTerpilih();
        if (terpilih == null) {
            peringatan("Pilih event pada tabel terlebih dahulu.");
            return;
        }
        if (!konfirmasi("Hapus event \"" + terpilih.getNamaEvent()
                + "\"?\nSemua zona & kursi event ini ikut terhapus.")) {
            return;
        }
        try {
            if (eventDAO.delete(terpilih.getIdEvent())) {
                info("Event berhasil dihapus.");
                bersihkanForm();
                muatData();
            }
        } catch (SQLException ex) {
            errorDB(ex);
        }
    }

    private Event getTerpilih() {
        int baris = tabel.getSelectedRow();
        return baris < 0 ? null : dataTampil.get(baris);
    }

    private void isiFormDariTabel() {
        Event ev = getTerpilih();
        if (ev == null) {
            return;
        }
        lblId.setText(String.valueOf(ev.getIdEvent()));
        txtNama.setText(ev.getNamaEvent());
        txtLokasi.setText(ev.getLokasi());
        spnTanggal.setValue(Date.from(ev.getTanggal().atStartOfDay(ZoneId.systemDefault()).toInstant()));
        aturTombol(true);
    }

    private void bersihkanForm() {
        tabel.clearSelection();
        lblId.setText("-");
        txtNama.setText("");
        txtLokasi.setText("");
        spnTanggal.setValue(new Date());
        aturTombol(false);
        txtNama.requestFocus();
    }

    /** Tombol Update/Hapus hanya aktif saat ada baris dipilih. */
    private void aturTombol(boolean adaPilihan) {
        btnTambah.setEnabled(!adaPilihan);
        btnUpdate.setEnabled(adaPilihan);
        btnHapus.setEnabled(adaPilihan);
    }
}
