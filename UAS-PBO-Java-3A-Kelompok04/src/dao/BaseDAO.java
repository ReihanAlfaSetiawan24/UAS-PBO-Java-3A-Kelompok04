package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import koneksi.KoneksiDB;

/**
 * ABSTRACTION + INHERITANCE: kelas abstrak induk semua DAO.
 * Menyediakan method bantu yang dipakai bersama, sedangkan cara mengubah
 * satu baris ResultSet menjadi objek (mapRow) diserahkan ke subclass.
 */
public abstract class BaseDAO<T> implements CrudDAO<T> {

    protected Connection getConn() throws SQLException {
        return KoneksiDB.getConnection();
    }

    /** Setiap DAO wajib menentukan cara memetakan baris -> objek. */
    protected abstract T mapRow(ResultSet rs) throws SQLException;

    /** Menjalankan SELECT dengan parameter lalu memetakan hasilnya ke List. */
    protected List<T> query(String sql, Object... params) throws SQLException {
        List<T> hasil = new ArrayList<>();
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            isiParameter(ps, params);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    hasil.add(mapRow(rs));
                }
            }
        }
        return hasil;
    }

    /** Menjalankan INSERT/UPDATE/DELETE, mengembalikan jumlah baris terpengaruh. */
    protected int execute(String sql, Object... params) throws SQLException {
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            isiParameter(ps, params);
            return ps.executeUpdate();
        }
    }

    protected void isiParameter(PreparedStatement ps, Object... params) throws SQLException {
        for (int i = 0; i < params.length; i++) {
            ps.setObject(i + 1, params[i]);
        }
    }

    protected String like(String keyword) {
        return "%" + (keyword == null ? "" : keyword.trim()) + "%";
    }
}
