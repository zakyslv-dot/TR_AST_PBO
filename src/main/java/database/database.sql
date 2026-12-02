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

-- Data awal (password disimpan dalam bentuk hash SHA-256)
INSERT INTO users (username, password, nama_lengkap, role) VALUES
('admin', SHA2('admin123', 256), 'Administrator', 'admin'),
('kasir', SHA2('kasir123', 256), 'Kasir Satu', 'kasir');

INSERT INTO kategori (nama_kategori) VALUES ('Makanan'), ('Minuman'), ('Alat Tulis');

INSERT INTO produk (id_kategori, kode_produk, nama_produk, harga, stok) VALUES
(1, 'MKN001', 'Mie Instan', 3500, 100),
(1, 'MKN002', 'Roti Cokelat', 6000, 40),
(2, 'MNM001', 'Air Mineral 600ml', 4000, 80),
(2, 'MNM002', 'Teh Botol', 5000, 60),
(3, 'ATK001', 'Pulpen', 3000, 50);

