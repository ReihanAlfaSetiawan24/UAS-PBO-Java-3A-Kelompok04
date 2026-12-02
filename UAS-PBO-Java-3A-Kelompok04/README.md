# TiketKu – Sistem Penjualan Tiket Konser & Event

Proyek Ujian Akhir Semester mata kuliah **Pemrograman Berorientasi Objek (SYS61516)**
Program Studi S1 Sistem Informasi, Fakultas Ilmu Komputer, Universitas Singaperbangsa Karawang, 2026.

## Identitas Kelompok

| Keterangan | |
|---|---|
| Kelompok | 4 |
| Kelas | 3A |
| Dosen | Taufik Ridwan |

| No | Nama | NIM |
|---|---|---|
| 1 | Sofiyan | 2510631250049 |
| 2 | Reihan | 2510631250043 |

## Tema

**Sistem Penjualan Tiket Konser & Event** (tema nomor 3).

## Deskripsi Singkat

TiketKu adalah aplikasi desktop berbasis **Java Swing** untuk menjual tiket konser dan event, terhubung ke database
**MySQL** melalui **JDBC**. Ada tiga kategori tiket dengan aturan harga dan fasilitas yang berbeda, yang diterapkan
dengan inheritance dan polymorphism:

| Kategori | Kelas Java | Harga jual | Kursi |
|---|---|---|---|
| VIP | `TiketVIP extends Tiket` | harga dasar × 1,5 + Rp 50.000 | kursi bernomor (pilih di denah) |
| Festival | `TiketFestival extends Tiket` | harga dasar | tanpa kursi (standing) |
| Early Bird | `TiketEarlyBird extends TiketFestival` | harga dasar × 0,8 (diskon 20%) | tanpa kursi (standing) |

Fitur utama:

- **Login** dengan username dan password (password disimpan sebagai hash SHA-256), serta Logout.
- **Penjualan Tiket**: pilih event dan zona, pilih kursi VIP pada denah, total harga otomatis, struk bisa disimpan ke **TXT atau PDF**. Penjualan dijalankan dalam satu transaksi database (commit/rollback).
- **Zona & Stok Tiket**: CRUD zona per event, kuota dan stok per kategori, kursi VIP dibuat otomatis, pencarian dan filter.
- **Data Transaksi**: riwayat, pencarian saat mengetik, filter kategori, ubah nama pembeli, batalkan transaksi (stok dan kursi dikembalikan).
- **Laporan Pendapatan**: total pendapatan, tiket terjual, dan rekap per event dan kategori.
- **Data Event**: CRUD event beserta pencarian.

Penerapan 4 pilar PBO:

| Pilar | Contoh |
|---|---|
| Encapsulation | Atribut `private` + setter tervalidasi di `Event`, `Zona`, `Transaksi`, `Tiket`, `Pengguna` |
| Inheritance | `Tiket → TiketFestival → TiketEarlyBird`, `BaseDAO → EventDAO/ZonaDAO/TransaksiDAO`, `BasePanel → 5 panel` |
| Polymorphism | Override `hitungHarga()`, `getFasilitas()`, `butuhPilihKursi()`, `refreshData()`, `mapRow()`; overloading `TiketFactory.buatTiket()` dan `ZonaDAO.cari()` |
| Abstraction | Kelas abstrak `Tiket`, `BaseDAO<T>`, `BasePanel`; interface `CrudDAO<T>` |

## Kebutuhan Sistem

| Komponen | Versi |
|---|---|
| JDK | **17 atau lebih baru** (jar dikompilasi untuk Java 17, diuji dengan JDK 21) |
| DBMS | **MySQL 8.x / MariaDB 10.x** (XAMPP) |
| Driver JDBC | MySQL Connector/J 26.10.0 (sudah ada di `lib/` dan `release/lib/`) |
| IDE (opsional) | Visual Studio Code + Extension Pack for Java |

## Langkah Menjalankan Program

### 1. Siapkan database

1. Buka **XAMPP Control Panel**, lalu klik **Start** pada **Apache** dan **MySQL**.
2. Buka `http://localhost/phpmyadmin`.
3. Buka tab **Import**, pilih file `database/db_tiket_konser.sql`, lalu klik **Go/Kirim**.
4. Database `db_tiket_konser` akan dibuat lengkap dengan data awal (3 event, 7 zona, 60 kursi VIP, 6 transaksi, 2 akun).

> Jika password MySQL tidak kosong atau port-nya bukan 3306, ubah `URL`, `USER`, dan `PASSWORD` di
> `src/koneksi/KoneksiDB.java`, lalu build ulang.

### 2a. Jalankan file .jar (paling cepat)

Unduh folder `release/` (atau aset di **GitHub Releases**), pastikan susunannya seperti ini:

```
release/
├── TiketKu.jar
└── lib/
    └── mysql-connector-j-26.10.0.jar
```

Lalu jalankan dari folder `release`:

```bash
java -jar TiketKu.jar
```

### 2b. Jalankan dari source code (VS Code)

1. **File → Open Folder…**, pilih folder repositori ini.
2. Tunggu extension Java selesai memuat project.
3. Buka `src/app/Main.java`, lalu klik **Run** (atau tekan **F5** dan pilih "Jalankan TiketKu").

Atau lewat terminal (dari folder repositori):

```bash
# Windows
javac -d bin -cp "lib/*" -sourcepath src src/app/Main.java
java -cp "bin;lib/*" app.Main

# Linux / macOS
javac -d bin -cp "lib/*" -sourcepath src src/app/Main.java
java -cp "bin:lib/*" app.Main
```

### 3. Login

| Username | Password | Role |
|---|---|---|
| `admin` | `admin123` | ADMIN |
| `kasir` | `kasir123` | KASIR |

## Struktur Repositori

```
UAS-PBO-Java-3A-Kelompok04/
├── README.md
├── src/                          ← source code Java
│   ├── app/          Main
│   ├── view/         LoginFrame, MainFrame, BasePanel (abstract), PanelPenjualan,
│   │                 PanelStok, PanelTransaksi, PanelLaporan, PanelEvent
│   ├── service/      PenjualanService, StokHabisException
│   ├── dao/          CrudDAO (interface), BaseDAO (abstract), EventDAO, ZonaDAO,
│   │                 TransaksiDAO, KursiDAO, LaporanDAO, PenggunaDAO
│   ├── koneksi/      KoneksiDB (singleton JDBC)
│   ├── model/        Tiket (abstract), TiketVIP, TiketFestival, TiketEarlyBird, TiketFactory,
│   │                 Kategori, Event, Zona, Kursi, Transaksi, LaporanPendapatan, Pengguna
│   └── util/         Format, HashPassword, EksporStruk
├── database/
│   ├── db_tiket_konser.sql       ← struktur tabel + data awal (dummy data)
│   └── tambah_tabel_pengguna.sql ← hanya tabel pengguna (untuk database lama)
├── docs/
│   ├── Laporan_UAS_PBO_Kelompok04.pdf
│   └── class-diagram/            ← Class Diagram resolusi tinggi (PNG & SVG), sumber PlantUML, ERD
├── release/
│   ├── TiketKu.jar               ← runnable jar
│   └── lib/mysql-connector-j-26.10.0.jar
└── lib/mysql-connector-j-26.10.0.jar   ← library untuk menjalankan dari source
```
