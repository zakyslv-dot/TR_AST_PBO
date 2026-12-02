# Sistem Kasir (Point of Sale)

Aplikasi desktop kasir untuk toko, dibuat dengan **Java Swing**, **JDBC**, dan **MySQL**. Aplikasi mengelola produk, stok, dan transaksi penjualan, lengkap dengan keranjang belanja, perhitungan total dan kembalian, serta riwayat transaksi.

> Tugas Akhir Ast Pemrograman Berorientasi Objek G: Java Swing dan MySQL.

## Daftar isi

1. [Fitur](#fitur)
2. [Teknologi](#teknologi)
3. [Struktur proyek](#struktur-proyek)
4. [Arsitektur](#arsitektur)
5. [Database](#database)
6. [Cara menjalankan](#cara-menjalankan)
7. [Petunjuk penggunaan](#petunjuk-penggunaan)
8. [Penerapan konsep OOP](#penerapan-konsep-oop)
9. [Validasi dan penanganan kesalahan](#validasi-dan-penanganan-kesalahan)
10. [Anggota kelompok](#anggota-kelompok)

## Fitur

| Modul | Fitur |
|---|---|
| Login | Autentikasi username dan password, pembatasan menu berdasarkan role (`admin` atau `kasir`) |
| Dashboard | Halaman utama dengan menu Produk, Kasir, Riwayat, dan Logout |
| Produk | CRUD produk (tambah, tampil, ubah, hapus), pencarian, dan pilihan kategori |
| Kategori | CRUD kategori, dipakai sebagai pilihan saat mengisi produk |
| Kasir | Cari produk berdasarkan kode, keranjang belanja, hitung total, input bayar, hitung kembalian, simpan transaksi |
| Riwayat | Daftar transaksi, filter tanggal, dan detail barang per transaksi |

Aturan bisnis utama:
- Stok produk berkurang otomatis setelah transaksi disimpan.
- Transaksi ditolak jika jumlah melebihi stok atau uang bayar kurang dari total.
- Penyimpanan transaksi dan detailnya berjalan dalam satu transaksi database. Jika salah satu langkah gagal, semuanya dibatalkan (`rollback`).
- `harga_satuan` dicatat di detail transaksi, sehingga riwayat tidak berubah ketika harga produk diganti.

## Teknologi

| Komponen | Ketentuan |
|---|---|
| Bahasa pemrograman | Java (JDK 8 atau lebih baru) |
| Antarmuka | Java Swing |
| Database | MySQL |
| Koneksi database | JDBC (`mysql-connector-j`) |
| IDE | NetBeans |

## Struktur proyek

```
SistemKasir/
├── lib/                          mysql-connector-j-x.x.x.jar
└── src/
    ├── main/
    │   └── Main.java
    ├── model/
    │   ├── Koneksi.java
    │   ├── User.java
    │   ├── Kategori.java
    │   ├── Produk.java
    │   ├── Transaksi.java
    │   ├── DetailTransaksi.java
    │   ├── CrudDAO.java          (interface, abstraksi)
    │   ├── ProdukDAO.java
    │   ├── KategoriDAO.java
    │   ├── TransaksiDAO.java
    │   └── UserDAO.java
    ├── controller/
    │   ├── LoginController.java
    │   ├── ProdukController.java
    │   ├── KasirController.java
    │   └── RiwayatController.java
    └── view/
        ├── LoginFrame.java
        ├── MainFrame.java
        ├── ProdukPanel.java
        ├── KasirPanel.java
        └── RiwayatPanel.java
```

| Package | Tanggung jawab |
|---|---|
| `main` | Titik masuk aplikasi (`Main.java` membuka `LoginFrame`) |
| `model` | Class entitas (`User`, `Kategori`, `Produk`, `Transaksi`, `DetailTransaksi`), koneksi database (`Koneksi`), dan DAO yang menjalankan query SQL |
| `controller` | Menghubungkan view dan model: membaca input, memvalidasi, memanggil DAO, lalu mengembalikan hasil ke view |
| `view` | Tampilan Swing. Tidak berisi query SQL |

## Arsitektur

Pola yang dipakai adalah **MVC** dengan lapisan **DAO**:

```
view  ──►  controller  ──►  DAO  ──►  MySQL
 ▲             │              │
 └─────────────┴── model ◄────┘
```

- **View** hanya menampilkan data dan menerima aksi pengguna.
- **Controller** berisi alur dan validasi.
- **DAO** adalah satu-satunya tempat yang menjalankan SQL lewat JDBC.
- **Model** adalah objek data yang dipakai bersama oleh semua lapisan.

## Database

Nama database: `db_kasir`.

```mermaid
erDiagram
  users ||--o{ transaksi : melayani
  kategori ||--o{ produk : mengelompokkan
  transaksi ||--|{ detail_transaksi : memiliki
  produk ||--o{ detail_transaksi : dijual

  users {
    int id_user PK
    varchar username UK
    varchar password
    varchar nama_lengkap
    varchar role
  }
  kategori {
    int id_kategori PK
    varchar nama_kategori
  }
  produk {
    int id_produk PK
    int id_kategori FK
    varchar kode_produk UK
    varchar nama_produk
    decimal harga
    int stok
  }
  transaksi {
    int id_transaksi PK
    int id_user FK
    varchar no_faktur UK
    datetime tanggal
    decimal total
    decimal bayar
    decimal kembalian
  }
  detail_transaksi {
    int id_detail PK
    int id_transaksi FK
    int id_produk FK
    int jumlah
    decimal harga_satuan
    decimal subtotal
  }
```

### Script pembuatan tabel

```sql
CREATE DATABASE db_kasir;
USE db_kasir;

CREATE TABLE users (
  id_user INT AUTO_INCREMENT PRIMARY KEY,
  username VARCHAR(50) NOT NULL UNIQUE,
  password VARCHAR(100) NOT NULL,
  nama_lengkap VARCHAR(100),
  role VARCHAR(20) DEFAULT 'kasir'
);

CREATE TABLE kategori (
  id_kategori INT AUTO_INCREMENT PRIMARY KEY,
  nama_kategori VARCHAR(50) NOT NULL
);

CREATE TABLE produk (
  id_produk INT AUTO_INCREMENT PRIMARY KEY,
  id_kategori INT,
  kode_produk VARCHAR(20) NOT NULL UNIQUE,
  nama_produk VARCHAR(100) NOT NULL,
  harga DECIMAL(12,2) NOT NULL,
  stok INT NOT NULL DEFAULT 0,
  FOREIGN KEY (id_kategori) REFERENCES kategori(id_kategori)
);

CREATE TABLE transaksi (
  id_transaksi INT AUTO_INCREMENT PRIMARY KEY,
  id_user INT,
  no_faktur VARCHAR(30) NOT NULL UNIQUE,
  tanggal DATETIME DEFAULT CURRENT_TIMESTAMP,
  total DECIMAL(12,2) NOT NULL,
  bayar DECIMAL(12,2) NOT NULL,
  kembalian DECIMAL(12,2) NOT NULL,
  FOREIGN KEY (id_user) REFERENCES users(id_user)
);

CREATE TABLE detail_transaksi (
  id_detail INT AUTO_INCREMENT PRIMARY KEY,
  id_transaksi INT NOT NULL,
  id_produk INT NOT NULL,
  jumlah INT NOT NULL,
  harga_satuan DECIMAL(12,2) NOT NULL,
  subtotal DECIMAL(12,2) NOT NULL,
  FOREIGN KEY (id_transaksi) REFERENCES transaksi(id_transaksi),
  FOREIGN KEY (id_produk) REFERENCES produk(id_produk)
);
```

### Data awal (contoh)

Jalankan setelah tabel dibuat agar aplikasi bisa langsung dicoba.

```sql
INSERT INTO users (username, password, nama_lengkap, role) VALUES
  ('admin', SHA2('admin123', 256), 'Administrator', 'admin'),
  ('kasir', SHA2('kasir123', 256), 'Kasir Toko',    'kasir');

INSERT INTO kategori (nama_kategori) VALUES
  ('Makanan'), ('Minuman'), ('Lainnya');

INSERT INTO produk (id_kategori, kode_produk, nama_produk, harga, stok) VALUES
  (2, 'BRG001', 'Kopi susu',   15000, 50),
  (2, 'BRG002', 'Teh manis',    5000, 80),
  (1, 'BRG003', 'Roti bakar',  12000, 30),
  (1, 'BRG004', 'Mi goreng',   14000, 40),
  (2, 'BRG005', 'Air mineral',  4000, 100);
```

Password disimpan dalam bentuk hash SHA-256 (64 karakter, muat di `VARCHAR(100)`). Saat login, `UserDAO` harus menghash input dengan algoritma yang sama (`MessageDigest.getInstance("SHA-256")`) sebelum membandingkannya.

## Cara menjalankan

### Prasyarat

- JDK 8 atau lebih baru
- NetBeans
- MySQL Server (XAMPP, Laragon, atau instalasi MySQL biasa)
- `mysql-connector-j-x.x.x.jar`, diunduh dari [dev.mysql.com/downloads/connector/j](https://dev.mysql.com/downloads/connector/j/)

### Langkah

1. **Siapkan database.** Buka MySQL (phpMyAdmin, MySQL Workbench, atau terminal), lalu jalankan script tabel dan data awal di atas.
2. **Letakkan driver JDBC.** Salin `mysql-connector-j-x.x.x.jar` ke folder `lib/`.
3. **Buka proyek di NetBeans.** Pilih *File → Open Project* dan arahkan ke folder `SistemKasir`.
4. **Daftarkan library.** Klik kanan *Libraries → Add JAR/Folder*, lalu pilih file `.jar` di folder `lib/`.
5. **Atur koneksi.** Sesuaikan nilai di `src/model/Koneksi.java`:

   ```java
   private static final String URL  = "jdbc:mysql://localhost:3306/db_kasir";
   private static final String USER = "root";
   private static final String PASS = "";   // sesuaikan dengan password MySQL Anda
   ```
6. **Jalankan.** Klik kanan proyek lalu pilih *Set as Main Project*, atau jalankan `main.Main` (tombol *Run* atau `F6`).
7. **Login** dengan akun contoh:

   | Username | Password | Role |
   |---|---|---|
   | `admin` | `admin123` | admin |
   | `kasir` | `kasir123` | kasir |

### Masalah umum

| Gejala | Penyebab dan solusi |
|---|---|
| `ClassNotFoundException: com.mysql.cj.jdbc.Driver` | File `.jar` belum ditambahkan ke *Libraries* |
| `Communications link failure` | MySQL belum berjalan, atau port bukan 3306 |
| `Access denied for user` | `USER` atau `PASS` di `Koneksi.java` salah |
| `Unknown database 'db_kasir'` | Script SQL belum dijalankan |

## Petunjuk penggunaan

### 1. Login
Masukkan username dan password, lalu klik **Login**. Jika berhasil, halaman utama terbuka.

### 2. Kelola produk
1. Buka panel **Produk**.
2. Isi kode, nama, kategori, harga, dan stok, lalu klik **Tambah**.
3. Pilih satu baris pada tabel untuk mengubah atau menghapus data. Formulir akan terisi otomatis.
4. Ketik pada kolom pencarian untuk menyaring daftar produk.

### 3. Transaksi penjualan
1. Buka panel **Kasir**.
2. Masukkan kode produk dan jumlah, lalu klik **Tambah**. Barang masuk ke keranjang.
3. Untuk membatalkan satu barang, pilih barisnya lalu klik **Hapus item**.
4. Total belanja dihitung otomatis.
5. Isi **Bayar**. Kembalian muncul otomatis.
6. Klik **Simpan transaksi**. Nomor faktur dibuat, stok berkurang, dan keranjang dikosongkan.

### 4. Riwayat transaksi
Buka panel **Riwayat** untuk melihat daftar transaksi. Pilih satu transaksi untuk melihat rincian barangnya, dan gunakan filter tanggal untuk mempersempit daftar.

## Penerapan konsep OOP

| Konsep | Penerapan pada proyek |
|---|---|
| Class dan Object | Setiap entitas database diwakili satu class di `model` (`User`, `Kategori`, `Produk`, `Transaksi`, `DetailTransaksi`). Setiap baris tabel menjadi satu objek |
| Constructor | Constructor kosong dan constructor berparameter pada class model; `DetailTransaksi` menghitung `subtotal` saat dibuat |
| Encapsulation | Semua atribut class model berstatus `private` dan diakses lewat getter dan setter. Setter dapat memvalidasi nilai (misalnya harga dan stok tidak boleh negatif) |
| Inheritance | `LoginFrame` dan `MainFrame` mewarisi `JFrame`. `ProdukPanel`, `KasirPanel`, dan `RiwayatPanel` mewarisi `JPanel` |
| Polymorphism | `ProdukDAO`, `KategoriDAO`, dan `UserDAO` meng-override method dari `CrudDAO<T>` dengan perilaku masing-masing. Terdapat juga overloading pada method pencarian (misalnya `cari(String kode)` dan `cari(String kata, int idKategori)`) |
| Abstraction | Interface `CrudDAO<T>` mendefinisikan operasi `tambah`, `ubah`, `hapus`, `getAll`, dan `getById` tanpa menentukan cara penyimpanannya |
| Pemisahan kode | `model` (entitas dan DAO), `controller` (logika dan validasi), `view` (tampilan), dan `main` (titik masuk) |

## Validasi dan penanganan kesalahan

**Validasi input**
- Kolom wajib (kode, nama, harga, stok, username, password) tidak boleh kosong.
- Harga, stok, jumlah, dan uang bayar harus berupa angka dan tidak boleh negatif.
- Kode produk harus unik.
- Jumlah beli tidak boleh melebihi stok yang tersedia.
- Uang bayar tidak boleh kurang dari total belanja.
- Keranjang tidak boleh kosong saat transaksi disimpan.

**Penanganan kesalahan**
- Kegagalan koneksi database ditangkap dan ditampilkan dengan `JOptionPane`, sehingga aplikasi tidak langsung tertutup.
- Pencarian yang tidak menemukan data menampilkan pesan "Data tidak ditemukan".
- Produk yang sudah pernah terjual tidak bisa dihapus karena terikat *foreign key*. Aplikasi menampilkan pesan yang jelas.
- Transaksi database memakai `commit` dan `rollback` agar data tetap konsisten.

## Anggota kelompok

Kelompok: 1 (Sistem Kasir POS)

| No | Nama | NIM | Tugas |
|---|---|---|---|
| 1 |_Farrel Aditya Saputra_|_672025057_|_ _|
| 2 |_Elbert William Tomasowa_|_672025221_|_ _|
| 3 |_Kheef Adhinuzacky_|_672025092_|_ _|
| 4 |_Gunawan Wibi Sono_|_672025100_|__|
| 5 |_Afrizal Hibran Vareza Durry_|_672025105_|_ _|
