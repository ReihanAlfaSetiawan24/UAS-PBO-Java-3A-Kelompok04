-- =====================================================================
--  FITUR LOGIN : tabel pengguna
--  Jalankan file ini SAJA jika db_tiket_konser sudah pernah di-import
--  (phpMyAdmin -> pilih database db_tiket_konser -> tab "Import").
--  Password disimpan sebagai hash SHA-256, bukan teks asli.
-- =====================================================================
USE db_tiket_konser;

DROP TABLE IF EXISTS pengguna;
CREATE TABLE pengguna (
    id_pengguna   INT AUTO_INCREMENT PRIMARY KEY,
    username      VARCHAR(50)  NOT NULL UNIQUE,
    password      CHAR(64)     NOT NULL,
    nama_lengkap  VARCHAR(100) NOT NULL,
    role          ENUM('ADMIN','KASIR') NOT NULL DEFAULT 'KASIR'
) ENGINE=InnoDB;

-- Akun contoh:  admin / admin123   dan   kasir / kasir123
INSERT INTO pengguna (username, password, nama_lengkap, role) VALUES
('admin', SHA2('admin123', 256), 'Sofiyan', 'ADMIN'),
('kasir', SHA2('kasir123', 256), 'Reihan', 'KASIR');
