package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;

import model.Kategori;
import model.Zona;

/**
 * DAO tabel zona: manajemen stok tiket per kategori.
 */
public class ZonaDAO extends BaseDAO<Zona> {

    private static final String SELECT =
            "SELECT z.id_zona, z.id_event, e.nama_event, z.nama_zona, z.kategori, "
            + "z.harga_dasar, z.kuota, z.stok "
            + "FROM zona z JOIN event e ON z.id_event = e.id_event ";

    private final KursiDAO kursiDAO = new KursiDAO();

    @Override
    protected Zona mapRow(ResultSet rs) throws SQLException {
        Zona z = new Zona(
                rs.getInt("id_zona"),
                rs.getInt("id_event"),
                rs.getString("nama_zona"),
                Kategori.valueOf(rs.getString("kategori")),
                rs.getDouble("harga_dasar"),
                rs.getInt("kuota"),
                rs.getInt("stok"));
        z.setNamaEvent(rs.getString("nama_event"));
        return z;
    }

    @Override
    public List<Zona> getAll() throws SQLException {
        return query(SELECT + "ORDER BY e.tanggal, z.kategori, z.nama_zona");
    }

    @Override
    public List<Zona> cari(String keyword) throws SQLException {
        return cari(keyword, null, null);
    }

    /** READ dengan pencarian + filter kategori + filter event (null = semua). */
    public List<Zona> cari(String keyword, Kategori kategori, Integer idEvent) throws SQLException {
        StringBuilder sql = new StringBuilder(SELECT)
                .append("WHERE (z.nama_zona LIKE ? OR e.nama_event LIKE ?) ");
        String k = like(keyword);
        if (kategori != null) {
            sql.append("AND z.kategori = ? ");
        }
        if (idEvent != null) {
            sql.append("AND z.id_event = ? ");
        }
        sql.append("ORDER BY e.tanggal, z.kategori, z.nama_zona");

        if (kategori != null && idEvent != null) {
            return query(sql.toString(), k, k, kategori.name(), idEvent);
        } else if (kategori != null) {
            return query(sql.toString(), k, k, kategori.name());
        } else if (idEvent != null) {
            return query(sql.toString(), k, k, idEvent);
        }
        return query(sql.toString(), k, k);
    }

    public List<Zona> getByEvent(int idEvent) throws SQLException {
        return query(SELECT + "WHERE z.id_event = ? ORDER BY z.kategori, z.nama_zona", idEvent);
    }

    public Zona getById(int idZona) throws SQLException {
        List<Zona> hasil = query(SELECT + "WHERE z.id_zona = ?", idZona);
        return hasil.isEmpty() ? null : hasil.get(0);
    }

    /**
     * CREATE zona. Untuk kategori VIP, kursi bernomor dibuat otomatis
     * sebanyak kuota, dan stok awal = kuota.
     */
    @Override
    public boolean insert(Zona z) throws SQLException {
        Connection conn = getConn();
        String sql = "INSERT INTO zona (id_event, nama_zona, kategori, harga_dasar, kuota, stok) "
                + "VALUES (?, ?, ?, ?, ?, ?)";
        boolean autoCommitAwal = conn.getAutoCommit();
        try {
            conn.setAutoCommit(false);
            int stokAwal = z.getKategori() == Kategori.VIP ? z.getKuota() : z.getStok();
            try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                isiParameter(ps, z.getIdEvent(), z.getNamaZona(), z.getKategori().name(),
                        z.getHargaDasar(), z.getKuota(), stokAwal);
                ps.executeUpdate();
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) {
                        z.setIdZona(keys.getInt(1));
                    }
                }
            }
            if (z.getKategori() == Kategori.VIP) {
                kursiDAO.generateKursi(z.getIdZona(), z.getKuota());
            }
            conn.commit();
            return true;
        } catch (SQLException e) {
            conn.rollback();
            throw e;
        } finally {
            conn.setAutoCommit(autoCommitAwal);
        }
    }

    /**
     * UPDATE zona. Kategori tidak bisa diubah. Untuk zona VIP, kuota & stok
     * mengikuti jumlah kursi sehingga hanya nama dan harga yang diperbarui.
     */
    @Override
    public boolean update(Zona z) throws SQLException {
        if (z.getKategori() == Kategori.VIP) {
            String sql = "UPDATE zona SET id_event = ?, nama_zona = ?, harga_dasar = ? WHERE id_zona = ?";
            return execute(sql, z.getIdEvent(), z.getNamaZona(), z.getHargaDasar(), z.getIdZona()) > 0;
        }
        String sql = "UPDATE zona SET id_event = ?, nama_zona = ?, harga_dasar = ?, kuota = ?, stok = ? "
                + "WHERE id_zona = ?";
        return execute(sql, z.getIdEvent(), z.getNamaZona(), z.getHargaDasar(),
                z.getKuota(), z.getStok(), z.getIdZona()) > 0;
    }

    @Override
    public boolean delete(int idZona) throws SQLException {
        // gagal (constraint error) jika zona sudah memiliki transaksi
        return execute("DELETE FROM zona WHERE id_zona = ?", idZona) > 0;
    }

    /** Mengurangi stok; hanya berhasil jika stok mencukupi (anti stok minus). */
    public boolean kurangiStok(int idZona, int jumlah) throws SQLException {
        String sql = "UPDATE zona SET stok = stok - ? WHERE id_zona = ? AND stok >= ?";
        return execute(sql, jumlah, idZona, jumlah) == 1;
    }

    /** Mengembalikan stok (misal transaksi dibatalkan), tidak melebihi kuota. */
    public boolean tambahStok(int idZona, int jumlah) throws SQLException {
        String sql = "UPDATE zona SET stok = LEAST(kuota, stok + ?) WHERE id_zona = ?";
        return execute(sql, jumlah, idZona) == 1;
    }
}
