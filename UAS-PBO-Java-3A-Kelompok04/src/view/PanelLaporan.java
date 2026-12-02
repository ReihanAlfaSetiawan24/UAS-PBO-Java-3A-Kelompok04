package view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.sql.SQLException;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

import dao.EventDAO;
import dao.LaporanDAO;
import model.Event;
import model.Kategori;
import model.LaporanPendapatan;
import util.Format;

/**
 * Tab Laporan Pendapatan per event & kategori tiket.
 */
public class PanelLaporan extends BasePanel {

    private static final String SEMUA_EVENT = "— Semua Event —";

    private final LaporanDAO laporanDAO = new LaporanDAO();
    private final EventDAO eventDAO = new EventDAO();

    private final JComboBox<Object> cmbEvent = new JComboBox<>();
    private final JButton btnRefresh = buatTombol("Refresh", PRIMER);

    private final JLabel lblPendapatan = new JLabel("Rp 0");
    private final JLabel lblTiket = new JLabel("0");
    private final JLabel lblTransaksi = new JLabel("0");
    private final Map<Kategori, JLabel> lblPerKategori = new EnumMap<>(Kategori.class);

    private final DefaultTableModel model = buatModel(
            "Event", "Kategori", "Jumlah Transaksi", "Tiket Terjual", "Pendapatan");
    private final JTable tabel = buatTabel(model);

    private boolean sedangMemuat = false;

    public PanelLaporan() {
        rataKanan(tabel, 2, 3, 4);
        cmbEvent.setPrototypeDisplayValue("Karawang Music Fest 2026 xx");

        JPanel atas = new JPanel(new BorderLayout(8, 8));
        atas.setOpaque(false);
        atas.add(buatPanelFilter(), BorderLayout.NORTH);
        atas.add(buatKartuRingkasan(), BorderLayout.CENTER);

        add(atas, BorderLayout.NORTH);
        add(bungkus(tabel, "Rekap Pendapatan per Event & Kategori"), BorderLayout.CENTER);
        add(buatPanelKategori(), BorderLayout.SOUTH);

        cmbEvent.addActionListener(e -> {
            if (!sedangMemuat) {
                muatLaporan();
            }
        });
        btnRefresh.addActionListener(e -> refreshData());
    }

    private JPanel buatPanelFilter() {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT));
        p.setOpaque(false);
        p.add(new JLabel("Event:"));
        p.add(cmbEvent);
        p.add(btnRefresh);
        return p;
    }

    private JPanel buatKartuRingkasan() {
        JPanel p = new JPanel(new GridLayout(1, 3, 10, 10));
        p.setOpaque(false);
        p.add(kartu("Total Pendapatan", lblPendapatan, PRIMER));
        p.add(kartu("Tiket Terjual", lblTiket, AKSEN));
        p.add(kartu("Jumlah Transaksi", lblTransaksi, HIJAU));
        return p;
    }

    private JPanel kartu(String judul, JLabel nilai, Color warna) {
        JPanel k = new JPanel(new BorderLayout());
        k.setBackground(warna);
        k.setBorder(BorderFactory.createEmptyBorder(10, 14, 10, 14));
        JLabel j = new JLabel(judul);
        j.setForeground(new Color(255, 255, 255, 210));
        j.setFont(FONT);
        nilai.setForeground(Color.WHITE);
        nilai.setFont(new Font("Segoe UI", Font.BOLD, 22));
        k.add(j, BorderLayout.NORTH);
        k.add(nilai, BorderLayout.CENTER);
        return k;
    }

    private JPanel buatPanelKategori() {
        JPanel p = new JPanel(new GridLayout(1, Kategori.values().length, 10, 10));
        p.setBackground(Color.WHITE);
        p.setBorder(BorderFactory.createCompoundBorder(judulBorder("Pendapatan per Kategori Tiket"),
                BorderFactory.createEmptyBorder(4, 8, 4, 8)));
        for (Kategori k : Kategori.values()) {
            JLabel l = new JLabel(k.getLabel() + ": Rp 0");
            l.setFont(FONT_TEBAL);
            lblPerKategori.put(k, l);
            p.add(l);
        }
        return p;
    }

    @Override
    public void refreshData() {
        sedangMemuat = true;
        try {
            Object lama = cmbEvent.getSelectedItem();
            cmbEvent.removeAllItems();
            cmbEvent.addItem(SEMUA_EVENT);
            for (Event ev : eventDAO.getAll()) {
                cmbEvent.addItem(ev);
                if (lama instanceof Event && ((Event) lama).getIdEvent() == ev.getIdEvent()) {
                    cmbEvent.setSelectedItem(ev);
                }
            }
        } catch (SQLException ex) {
            errorDB(ex);
        } finally {
            sedangMemuat = false;
        }
        muatLaporan();
    }

    private void muatLaporan() {
        Object pilihan = cmbEvent.getSelectedItem();
        Integer idEvent = pilihan instanceof Event ? ((Event) pilihan).getIdEvent() : null;
        try {
            List<LaporanPendapatan> data = laporanDAO.getRekap(idEvent);
            model.setRowCount(0);

            double total = 0;
            int tiket = 0;
            int trx = 0;
            Map<Kategori, Double> perKategori = new EnumMap<>(Kategori.class);
            for (Kategori k : Kategori.values()) {
                perKategori.put(k, 0.0);
            }

            for (LaporanPendapatan l : data) {
                model.addRow(new Object[] {
                    l.getNamaEvent(), l.getKategori(), l.getJumlahTransaksi(),
                    l.getTiketTerjual(), Format.rupiah(l.getPendapatan())
                });
                total += l.getPendapatan();
                tiket += l.getTiketTerjual();
                trx += l.getJumlahTransaksi();
                perKategori.merge(l.getKategori(), l.getPendapatan(), Double::sum);
            }

            lblPendapatan.setText(Format.rupiah(total));
            lblTiket.setText(String.valueOf(tiket));
            lblTransaksi.setText(String.valueOf(trx));
            for (Kategori k : Kategori.values()) {
                lblPerKategori.get(k).setText(k.getLabel() + ": " + Format.rupiah(perKategori.get(k)));
            }
        } catch (SQLException ex) {
            errorDB(ex);
        }
    }
}
