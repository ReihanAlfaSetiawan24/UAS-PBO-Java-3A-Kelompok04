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

import dao.EventDAO;
import dao.ZonaDAO;
import model.Event;
import model.Kategori;
import model.Tiket;
import model.TiketFactory;
import model.Zona;
import util.Format;

/**
 * Tab Zona & Stok Tiket: manajemen stok per kategori
 * (Read + cari + filter, Create, Update, Delete).
 */
public class PanelStok extends BasePanel {

    private static final String SEMUA_EVENT = "— Semua Event —";
    private static final String SEMUA_KATEGORI = "— Semua Kategori —";
    private static final int MAKS_KURSI_VIP = 100;

    private final ZonaDAO zonaDAO = new ZonaDAO();
    private final EventDAO eventDAO = new EventDAO();
    private List<Zona> dataTampil = new ArrayList<>();

    // filter
    private final JTextField txtCari = new JTextField(16);
    private final JComboBox<Object> cmbFilterEvent = new JComboBox<>();
    private final JComboBox<Object> cmbFilterKategori = new JComboBox<>();

    // form
    private final JLabel lblId = new JLabel("-");
    private final JComboBox<Event> cmbEvent = new JComboBox<>();
    private final JTextField txtNamaZona = new JTextField();
    private final JComboBox<Kategori> cmbKategori = new JComboBox<>(Kategori.values());
    private final JTextField txtHarga = new JTextField();
    private final JTextField txtKuota = new JTextField();
    private final JTextField txtStok = new JTextField();
    private final JLabel lblHargaJual = new JLabel("-");
    private final JLabel lblFasilitas = new JLabel("-");
    private final JLabel lblCatatan = new JLabel(" ");

    private final DefaultTableModel model = buatModel(
            "ID", "Event", "Zona", "Kategori", "Harga Dasar", "Harga Jual", "Kuota", "Terjual", "Stok");
    private final JTable tabel = buatTabel(model);

    private final JButton btnTambah = buatTombol("Tambah", HIJAU);
    private final JButton btnUpdate = buatTombol("Update", PRIMER);
    private final JButton btnHapus = buatTombol("Hapus", MERAH);
    private final JButton btnBersih = buatTombol("Bersihkan", ABU);

    private boolean sedangMemuat = false;

    public PanelStok() {
        cmbFilterKategori.addItem(SEMUA_KATEGORI);
        for (Kategori k : Kategori.values()) {
            cmbFilterKategori.addItem(k);
        }
        cmbFilterEvent.setPrototypeDisplayValue("Karawang Music Fest 2026 xx");
        lebarKolom(tabel, 0, 40);
        lebarKolom(tabel, 1, 190); // Event
        lebarKolom(tabel, 2, 140); // Zona
        lebarKolom(tabel, 3, 90);  // Kategori
        lebarKolom(tabel, 4, 105); // Harga Dasar
        lebarKolom(tabel, 5, 105); // Harga Jual
        lebarKolom(tabel, 6, 55);
        lebarKolom(tabel, 7, 60);
        lebarKolom(tabel, 8, 55);
        rataKanan(tabel, 4, 5, 6, 7, 8);
        lblFasilitas.setFont(FONT);
        lblCatatan.setForeground(ABU);

        add(buatPanelFilter(), BorderLayout.NORTH);
        add(bungkus(tabel, "Stok Tiket per Zona & Kategori"), BorderLayout.CENTER);
        add(buatForm(), BorderLayout.EAST);

        pasangEvent();
        modeTambah();
    }

    private JPanel buatPanelFilter() {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT));
        p.setOpaque(false);
        p.add(new JLabel("Cari zona / event:"));
        p.add(txtCari);
        p.add(spasi(10));
        p.add(new JLabel("Event:"));
        p.add(cmbFilterEvent);
        p.add(spasi(10));
        p.add(new JLabel("Kategori:"));
        p.add(cmbFilterKategori);
        return p;
    }

    private JPanel buatForm() {
        JPanel form = formPanel("Form Zona / Stok");
        tambahBaris(form, 0, "ID Zona", lblId);
        tambahBaris(form, 1, "Event", cmbEvent);
        tambahBaris(form, 2, "Nama Zona", txtNamaZona);
        tambahBaris(form, 3, "Kategori", cmbKategori);
        tambahBaris(form, 4, "Harga Dasar (Rp)", txtHarga);
        tambahBaris(form, 5, "Kuota", txtKuota);
        tambahBaris(form, 6, "Stok", txtStok);
        tambahBaris(form, 7, "Harga Jual", lblHargaJual);

        GridBagConstraints gc = new GridBagConstraints();
        gc.gridx = 0;
        gc.gridwidth = 2;
        gc.fill = GridBagConstraints.HORIZONTAL;
        gc.insets = new Insets(4, 6, 4, 6);
        gc.gridy = 8;
        form.add(lblFasilitas, gc);
        gc.gridy = 9;
        form.add(lblCatatan, gc);

        JPanel tombol = new JPanel(new GridLayout(2, 2, 6, 6));
        tombol.setOpaque(false);
        tombol.add(btnTambah);
        tombol.add(btnUpdate);
        tombol.add(btnHapus);
        tombol.add(btnBersih);
        gc.gridy = 10;
        gc.insets = new Insets(12, 6, 6, 6);
        form.add(tombol, gc);

        gc.gridy = 11;
        gc.weighty = 1;
        form.add(new JLabel(" "), gc);

        JPanel wrap = new JPanel(new BorderLayout());
        wrap.setOpaque(false);
        wrap.add(form, BorderLayout.CENTER);
        wrap.setPreferredSize(new Dimension(360, 10));
        return wrap;
    }

    private void pasangEvent() {
        saatMengetik(txtCari, k -> muatData());
        cmbFilterEvent.addActionListener(e -> {
            if (!sedangMemuat) {
                muatData();
            }
        });
        cmbFilterKategori.addActionListener(e -> muatData());

        tabel.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                isiFormDariTabel();
            }
        });

        // perubahan kategori/harga -> pratinjau harga jual (polymorphism)
        cmbKategori.addActionListener(e -> {
            aturFieldKategori();
            pratinjauHarga();
        });
        saatMengetik(txtHarga, t -> pratinjauHarga());
        saatMengetik(txtKuota, t -> {
            if (cmbKategori.getSelectedItem() == Kategori.VIP && getTerpilih() == null) {
                txtStok.setText(t);
            }
        });

        btnTambah.addActionListener(e -> tambah());
        btnUpdate.addActionListener(e -> update());
        btnHapus.addActionListener(e -> hapus());
        btnBersih.addActionListener(e -> modeTambah());
    }

    @Override
    public void refreshData() {
        muatEvent();
        muatData();
    }

    private void muatEvent() {
        sedangMemuat = true;
        try {
            Object filterLama = cmbFilterEvent.getSelectedItem();
            Event formLama = (Event) cmbEvent.getSelectedItem();
            cmbFilterEvent.removeAllItems();
            cmbEvent.removeAllItems();
            cmbFilterEvent.addItem(SEMUA_EVENT);
            for (Event ev : eventDAO.getAll()) {
                cmbFilterEvent.addItem(ev);
                cmbEvent.addItem(ev);
                if (filterLama instanceof Event && ((Event) filterLama).getIdEvent() == ev.getIdEvent()) {
                    cmbFilterEvent.setSelectedItem(ev);
                }
                if (formLama != null && formLama.getIdEvent() == ev.getIdEvent()) {
                    cmbEvent.setSelectedItem(ev);
                }
            }
        } catch (SQLException ex) {
            errorDB(ex);
        } finally {
            sedangMemuat = false;
        }
    }

    /** READ + cari + filter */
    private void muatData() {
        try {
            Object fe = cmbFilterEvent.getSelectedItem();
            Object fk = cmbFilterKategori.getSelectedItem();
            Integer idEvent = fe instanceof Event ? ((Event) fe).getIdEvent() : null;
            Kategori kategori = fk instanceof Kategori ? (Kategori) fk : null;

            dataTampil = zonaDAO.cari(txtCari.getText(), kategori, idEvent);
            model.setRowCount(0);
            for (Zona z : dataTampil) {
                Tiket t = TiketFactory.buatTiket(z); // polymorphism: harga jual per subclass
                model.addRow(new Object[] {
                    z.getIdZona(), z.getNamaEvent(), z.getNamaZona(), z.getKategori(),
                    Format.rupiah(z.getHargaDasar()), Format.rupiah(t.hitungHarga()),
                    z.getKuota(), z.getTerjual(), z.getStok()
                });
            }
        } catch (SQLException ex) {
            errorDB(ex);
        }
    }

    private Zona ambilDariForm() {
        Event ev = (Event) cmbEvent.getSelectedItem();
        if (ev == null) {
            throw new IllegalArgumentException("Pilih event terlebih dahulu (tambahkan event di tab Data Event).");
        }
        Zona z = new Zona();
        z.setIdEvent(ev.getIdEvent());
        z.setNamaZona(txtNamaZona.getText());
        z.setKategori((Kategori) cmbKategori.getSelectedItem());
        z.setHargaDasar(Format.parseAngka(txtHarga.getText(), "Harga dasar"));
        z.setKuota(Format.parseInt(txtKuota.getText(), "Kuota"));
        String stok = txtStok.getText().trim();
        z.setStok(stok.isEmpty() ? z.getKuota() : Format.parseInt(stok, "Stok"));
        return z;
    }

    private void tambah() {
        try {
            Zona z = ambilDariForm();
            if (z.getKategori() == Kategori.VIP && z.getKuota() > MAKS_KURSI_VIP) {
                peringatan("Kuota zona VIP maksimal " + MAKS_KURSI_VIP + " kursi.");
                return;
            }
            if (zonaDAO.insert(z)) {
                info("Zona \"" + z.getNamaZona() + "\" berhasil ditambahkan."
                        + (z.getKategori() == Kategori.VIP ? "\n" + z.getKuota() + " kursi VIP dibuat otomatis." : ""));
                modeTambah();
                muatData();
            }
        } catch (IllegalArgumentException ex) {
            peringatan(ex.getMessage());
        } catch (SQLException ex) {
            errorDB(ex);
        }
    }

    /** UPDATE harga / kuota / stok lewat form */
    private void update() {
        Zona lama = getTerpilih();
        if (lama == null) {
            peringatan("Pilih zona pada tabel terlebih dahulu.");
            return;
        }
        try {
            Zona z = ambilDariForm();
            z.setIdZona(lama.getIdZona());
            if (z.getKategori() != Kategori.VIP && z.getKuota() < lama.getTerjual()) {
                peringatan("Kuota tidak boleh lebih kecil dari tiket yang sudah terjual ("
                        + lama.getTerjual() + ").");
                return;
            }
            if (zonaDAO.update(z)) {
                info("Data zona berhasil diperbarui.");
                modeTambah();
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
        Zona z = getTerpilih();
        if (z == null) {
            peringatan("Pilih zona pada tabel terlebih dahulu.");
            return;
        }
        if (!konfirmasi("Hapus zona \"" + z.getNamaZona() + "\" (" + z.getNamaEvent() + ")?")) {
            return;
        }
        try {
            if (zonaDAO.delete(z.getIdZona())) {
                info("Zona berhasil dihapus.");
                modeTambah();
                muatData();
            }
        } catch (SQLException ex) {
            errorDB(ex);
        }
    }

    private Zona getTerpilih() {
        int baris = tabel.getSelectedRow();
        return baris < 0 ? null : dataTampil.get(baris);
    }

    private void isiFormDariTabel() {
        Zona z = getTerpilih();
        if (z == null) {
            return;
        }
        lblId.setText(String.valueOf(z.getIdZona()));
        for (int i = 0; i < cmbEvent.getItemCount(); i++) {
            if (cmbEvent.getItemAt(i).getIdEvent() == z.getIdEvent()) {
                cmbEvent.setSelectedIndex(i);
            }
        }
        txtNamaZona.setText(z.getNamaZona());
        cmbKategori.setSelectedItem(z.getKategori());
        txtHarga.setText(String.valueOf((long) z.getHargaDasar()));
        txtKuota.setText(String.valueOf(z.getKuota()));
        txtStok.setText(String.valueOf(z.getStok()));

        cmbKategori.setEnabled(false); // kategori tidak bisa diubah
        aturFieldKategori();
        btnTambah.setEnabled(false);
        btnUpdate.setEnabled(true);
        btnHapus.setEnabled(true);
        pratinjauHarga();
    }

    private void modeTambah() {
        tabel.clearSelection();
        lblId.setText("-");
        txtNamaZona.setText("");
        txtHarga.setText("");
        txtKuota.setText("");
        txtStok.setText("");
        cmbKategori.setEnabled(true);
        cmbKategori.setSelectedIndex(0);
        aturFieldKategori();
        btnTambah.setEnabled(true);
        btnUpdate.setEnabled(false);
        btnHapus.setEnabled(false);
        pratinjauHarga();
    }

    /** Zona VIP: stok mengikuti jumlah kursi, jadi field-nya dikunci. */
    private void aturFieldKategori() {
        boolean vip = cmbKategori.getSelectedItem() == Kategori.VIP;
        boolean modeEdit = getTerpilih() != null;
        txtStok.setEnabled(!vip);
        txtKuota.setEnabled(!(vip && modeEdit));
        if (vip) {
            lblCatatan.setText(modeEdit
                    ? "<html>VIP: kuota & stok mengikuti jumlah kursi.</html>"
                    : "<html>VIP: kursi A1, A2, ... dibuat otomatis sesuai kuota.</html>");
        } else {
            lblCatatan.setText("<html>Stok kosong = otomatis sama dengan kuota.</html>");
        }
    }

    private void pratinjauHarga() {
        try {
            Zona contoh = new Zona();
            contoh.setKategori((Kategori) cmbKategori.getSelectedItem());
            contoh.setHargaDasar(Format.parseAngka(txtHarga.getText(), "Harga"));
            Tiket t = TiketFactory.buatTiket(contoh);
            lblHargaJual.setText(Format.rupiah(t.hitungHarga()) + " / tiket");
            lblFasilitas.setText("<html><b>Fasilitas:</b> " + t.getFasilitas() + "</html>");
        } catch (IllegalArgumentException ex) {
            lblHargaJual.setText("-");
            lblFasilitas.setText(" ");
        }
    }
}
