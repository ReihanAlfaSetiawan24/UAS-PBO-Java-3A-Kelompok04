package dao;

import java.sql.SQLException;
import java.util.List;

/**
 * ABSTRACTION (interface): kontrak operasi CRUD yang wajib dimiliki DAO.
 * T = tipe model (Event, Zona, Transaksi).
 */
public interface CrudDAO<T> {

    /** READ: ambil semua data. */
    List<T> getAll() throws SQLException;

    /** READ: pencarian berdasarkan kata kunci. */
    List<T> cari(String keyword) throws SQLException;

    /** CREATE */
    boolean insert(T data) throws SQLException;

    /** UPDATE */
    boolean update(T data) throws SQLException;

    /** DELETE */
    boolean delete(int id) throws SQLException;
}
