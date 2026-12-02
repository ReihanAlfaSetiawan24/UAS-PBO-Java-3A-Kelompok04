-- =====================================================================
--  DATABASE : db_tiket_konser
--  Sistem Penjualan Tiket Konser & Event  (UAS PBO)
--  Cara import: buka phpMyAdmin (http://localhost/phpmyadmin)
--  -> tab "Import" -> pilih file ini -> klik "Go"/"Kirim"
-- =====================================================================

DROP DATABASE IF EXISTS db_tiket_konser;
CREATE DATABASE db_tiket_konser CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE db_tiket_konser;

-- ---------------------------------------------------------------------
-- Tabel event : data konser / event
-- ---------------------------------------------------------------------
CREATE TABLE event (
    id_event    INT AUTO_INCREMENT PRIMARY KEY,
    nama_event  VARCHAR(100) NOT NULL,
    lokasi      VARCHAR(100) NOT NULL,
    tanggal     DATE         NOT NULL
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- Tabel zona : kategori tiket per event + manajemen stok
-- kategori menentukan subclass Java: VIP -> TiketVIP, dst.
-- ---------------------------------------------------------------------
CREATE TABLE zona (
    id_zona      INT AUTO_INCREMENT PRIMARY KEY,
    id_event     INT           NOT NULL,
    nama_zona    VARCHAR(50)   NOT NULL,
    kategori     ENUM('VIP','FESTIVAL','EARLY_BIRD') NOT NULL,
    harga_dasar  DECIMAL(12,2) NOT NULL,
    kuota        INT           NOT NULL,
    stok         INT           NOT NULL,
    CONSTRAINT fk_zona_event FOREIGN KEY (id_event)
        REFERENCES event(id_event) ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT chk_stok CHECK (stok >= 0 AND stok <= kuota)
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- Tabel kursi : kursi bernomor (hanya untuk zona VIP)
-- ---------------------------------------------------------------------
CREATE TABLE kursi (
    id_kursi     INT AUTO_INCREMENT PRIMARY KEY,
    id_zona      INT         NOT NULL,
    nomor_kursi  VARCHAR(10) NOT NULL,
    status       ENUM('TERSEDIA','TERJUAL') NOT NULL DEFAULT 'TERSEDIA',
    CONSTRAINT fk_kursi_zona FOREIGN KEY (id_zona)
        REFERENCES zona(id_zona) ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT uq_kursi UNIQUE (id_zona, nomor_kursi)
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- Tabel transaksi : penjualan tiket
-- ON DELETE RESTRICT pada zona -> zona yang sudah punya transaksi
-- tidak bisa dihapus (riwayat pendapatan tetap aman).
-- ---------------------------------------------------------------------
CREATE TABLE transaksi (
    id_transaksi  INT AUTO_INCREMENT PRIMARY KEY,
    id_zona       INT           NOT NULL,
    id_kursi      INT           NULL,
    nama_pembeli  VARCHAR(100)  NOT NULL,
    jumlah        INT           NOT NULL,
    total_harga   DECIMAL(14,2) NOT NULL,
    tanggal_beli  DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_trx_zona FOREIGN KEY (id_zona)
        REFERENCES zona(id_zona) ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT fk_trx_kursi FOREIGN KEY (id_kursi)
        REFERENCES kursi(id_kursi) ON DELETE SET NULL ON UPDATE CASCADE
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- Tabel pengguna : akun untuk login aplikasi
-- password disimpan sebagai hash SHA-256 (bukan teks asli)
-- ---------------------------------------------------------------------
CREATE TABLE pengguna (
    id_pengguna   INT AUTO_INCREMENT PRIMARY KEY,
    username      VARCHAR(50)  NOT NULL UNIQUE,
    password      CHAR(64)     NOT NULL,
    nama_lengkap  VARCHAR(100) NOT NULL,
    role          ENUM('ADMIN','KASIR') NOT NULL DEFAULT 'KASIR'
) ENGINE=InnoDB;

-- =====================================================================
--  DATA CONTOH
-- =====================================================================
-- Akun login:  admin / admin123   dan   kasir / kasir123
INSERT INTO pengguna (username, password, nama_lengkap, role) VALUES
('admin', SHA2('admin123', 256), 'Sofiyan', 'ADMIN'),
('kasir', SHA2('kasir123', 256), 'Reihan', 'KASIR');
INSERT INTO event (id_event, nama_event, lokasi, tanggal) VALUES
(1, 'Karawang Music Fest 2026', 'Lapangan Karangpawitan, Karawang', '2026-12-20'),
(2, 'Jazz Night Bandung',        'Sabuga ITB, Bandung',             '2027-01-17'),
(3, 'Rock In Jakarta',           'JIExpo Kemayoran, Jakarta',        '2027-02-14');

INSERT INTO zona (id_zona, id_event, nama_zona, kategori, harga_dasar, kuota, stok) VALUES
(1, 1, 'VIP Tribun A',      'VIP',        500000, 20, 18),
(2, 1, 'Festival Utama',    'FESTIVAL',   250000, 300, 295),
(3, 1, 'Early Bird Festival','EARLY_BIRD',250000, 100, 97),
(4, 2, 'VIP Lounge',        'VIP',        750000, 20, 20),
(5, 2, 'Festival Area',     'FESTIVAL',   300000, 200, 200),
(6, 3, 'VIP Front Stage',   'VIP',        900000, 20, 19),
(7, 3, 'Early Bird',        'EARLY_BIRD', 350000, 150, 150);

-- Kursi VIP: baris A-D, nomor 1-5 (20 kursi per zona VIP)
INSERT INTO kursi (id_zona, nomor_kursi)
SELECT z.id_zona, CONCAT(r.baris, n.nomor)
FROM zona z
CROSS JOIN (SELECT 'A' AS baris UNION ALL SELECT 'B' UNION ALL SELECT 'C' UNION ALL SELECT 'D') r
CROSS JOIN (SELECT 1 AS nomor UNION ALL SELECT 2 UNION ALL SELECT 3 UNION ALL SELECT 4 UNION ALL SELECT 5) n
WHERE z.kategori = 'VIP'
ORDER BY z.id_zona, r.baris, n.nomor;

-- Kursi yang sudah terjual (sesuai transaksi contoh)
UPDATE kursi SET status = 'TERJUAL'
WHERE (id_zona = 1 AND nomor_kursi IN ('A1','A2'))
   OR (id_zona = 6 AND nomor_kursi = 'A1');

-- Transaksi contoh. Harga sudah dihitung dengan aturan polymorphism:
-- VIP        = harga_dasar x 1.5 + 50.000 (biaya layanan)
-- FESTIVAL   = harga_dasar
-- EARLY_BIRD = harga_dasar x 0.8 (diskon 20%)
INSERT INTO transaksi (id_zona, id_kursi, nama_pembeli, jumlah, total_harga, tanggal_beli) VALUES
(1, (SELECT id_kursi FROM kursi WHERE id_zona=1 AND nomor_kursi='A1'), 'Andi Pratama',  1,  800000, '2026-11-01 10:15:00'),
(1, (SELECT id_kursi FROM kursi WHERE id_zona=1 AND nomor_kursi='A2'), 'Siti Rahma',    1,  800000, '2026-11-01 10:20:00'),
(2, NULL,                                                              'Budi Santoso',  3,  750000, '2026-11-02 14:00:00'),
(2, NULL,                                                              'Dewi Lestari',  2,  500000, '2026-11-03 09:30:00'),
(3, NULL,                                                              'Rizky Maulana', 3,  600000, '2026-11-03 19:45:00'),
(6, (SELECT id_kursi FROM kursi WHERE id_zona=6 AND nomor_kursi='A1'), 'Fajar Nugraha', 1, 1400000, '2026-11-05 08:00:00');
