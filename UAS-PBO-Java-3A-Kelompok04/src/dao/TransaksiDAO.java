package dao;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.List;

import model.Kategori;
import model.Transaksi;

/**
 * DAO tabel transaksi.
 */
public class TransaksiDAO extends BaseDAO<Transaksi> {

    private static final String SELECT =
            "SELECT t.id_transaksi, t.id_zona, t.id_kursi, t.nama_pembeli, t.jumlah, "
            + "t.total_harga, t.tanggal_beli, e.nama_event, z.nama_zona, z.kategori, k.nomor_kursi "
            + "FROM transaksi t "
            + "JOIN zona z ON t.id_zona = z.id_zona "
            + "JOIN event e ON z.id_event = e.id_event "
            + "LEFT JOIN kursi k ON t.id_kursi = k.id_kursi ";

    @Override
    protected Transaksi mapRow(ResultSet rs) throws SQLException {
        Transaksi t = new Transaksi();
        t.setIdTransaksi(rs.getInt("id_transaksi"));
        t.setIdZona(rs.getInt("id_zona"));
        int idKursi = rs.getInt("id_kursi");
        t.setIdKursi(rs.wasNull() ? null : idKursi);
        t.setNamaPembeli(rs.getString("nama_pembeli"));
        t.setJumlah(rs.getInt("jumlah"));
        t.setTotalHarga(rs.getDouble("total_harga"));
        Timestamp ts = rs.getTimestamp("tanggal_beli");
        t.setTanggalBeli(ts == null ? null : ts.toLocalDateTime());
        t.setNamaEvent(rs.getString("nama_event"));
        t.setNamaZona(rs.getString("nama_zona"));
        t.setKategori(Kategori.valueOf(rs.getString("kategori")));
        t.setNomorKursi(rs.getString("nomor_kursi"));
        return t;
    }

    @Override
    public List<Transaksi> getAll() throws SQLException {
        return query(SELECT + "ORDER BY t.tanggal_beli DESC, t.id_transaksi DESC");
    }

    @Override
    public List<Transaksi> cari(String keyword) throws SQLException {
        return cari(keyword, null);
    }

    /** READ: cari nama pembeli / event + filter kategori (null = semua). */
    public List<Transaksi> cari(String keyword, Kategori kategori) throws SQLException {
        String k = like(keyword);
        String where = "WHERE (t.nama_pembeli LIKE ? OR e.nama_event LIKE ?) ";
        String order = "ORDER BY t.tanggal_beli DESC, t.id_transaksi DESC";
        if (kategori == null) {
            return query(SELECT + where + order, k, k);
        }
        return query(SELECT + where + "AND z.kategori = ? " + order, k, k, kategori.name());
    }

    public Transaksi getById(int id) throws SQLException {
        List<Transaksi> hasil = query(SELECT + "WHERE t.id_transaksi = ?", id);
        return hasil.isEmpty() ? null : hasil.get(0);
    }

    @Override
    public boolean insert(Transaksi t) throws SQLException {
        String sql = "INSERT INTO transaksi (id_zona, id_kursi, nama_pembeli, jumlah, total_harga) "
                + "VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = getConn().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            isiParameter(ps, t.getIdZona(), t.getIdKursi(), t.getNamaPembeli(),
                    t.getJumlah(), t.getTotalHarga());
            int baris = ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    t.setIdTransaksi(keys.getInt(1));
                }
            }
            return baris > 0;
        }
    }

    /** UPDATE: koreksi nama pembeli. */
    @Override
    public boolean update(Transaksi t) throws SQLException {
        return execute("UPDATE transaksi SET nama_pembeli = ? WHERE id_transaksi = ?",
                t.getNamaPembeli(), t.getIdTransaksi()) > 0;
    }

    @Override
    public boolean delete(int idTransaksi) throws SQLException {
        return execute("DELETE FROM transaksi WHERE id_transaksi = ?", idTransaksi) > 0;
    }
}
