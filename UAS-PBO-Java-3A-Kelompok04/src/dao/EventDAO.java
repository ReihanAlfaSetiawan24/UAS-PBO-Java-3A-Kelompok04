package dao;

import java.sql.Date;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import model.Event;

/**
 * DAO tabel event. INHERITANCE dari BaseDAO, POLYMORPHISM lewat override mapRow().
 */
public class EventDAO extends BaseDAO<Event> {

    private static final String SELECT = "SELECT id_event, nama_event, lokasi, tanggal FROM event ";

    @Override
    protected Event mapRow(ResultSet rs) throws SQLException {
        return new Event(
                rs.getInt("id_event"),
                rs.getString("nama_event"),
                rs.getString("lokasi"),
                rs.getDate("tanggal").toLocalDate());
    }

    @Override
    public List<Event> getAll() throws SQLException {
        return query(SELECT + "ORDER BY tanggal");
    }

    @Override
    public List<Event> cari(String keyword) throws SQLException {
        String k = like(keyword);
        return query(SELECT + "WHERE nama_event LIKE ? OR lokasi LIKE ? ORDER BY tanggal", k, k);
    }

    @Override
    public boolean insert(Event e) throws SQLException {
        String sql = "INSERT INTO event (nama_event, lokasi, tanggal) VALUES (?, ?, ?)";
        return execute(sql, e.getNamaEvent(), e.getLokasi(), Date.valueOf(e.getTanggal())) > 0;
    }

    @Override
    public boolean update(Event e) throws SQLException {
        String sql = "UPDATE event SET nama_event = ?, lokasi = ?, tanggal = ? WHERE id_event = ?";
        return execute(sql, e.getNamaEvent(), e.getLokasi(),
                Date.valueOf(e.getTanggal()), e.getIdEvent()) > 0;
    }

    @Override
    public boolean delete(int idEvent) throws SQLException {
        // zona & kursi ikut terhapus (ON DELETE CASCADE),
        // tapi akan GAGAL jika sudah ada transaksi (ON DELETE RESTRICT)
        return execute("DELETE FROM event WHERE id_event = ?", idEvent) > 0;
    }
}
