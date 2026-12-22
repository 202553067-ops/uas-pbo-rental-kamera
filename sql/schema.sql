-- SIRentKam - Skema database dan data contoh
CREATE DATABASE IF NOT EXISTS rental_kamera
  CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE rental_kamera;

SET FOREIGN_KEY_CHECKS = 0;
DROP TABLE IF EXISTS detail_penyewaan;
DROP TABLE IF EXISTS penyewaan;
DROP TABLE IF EXISTS perlengkapan;
DROP TABLE IF EXISTS penyewa;
DROP TABLE IF EXISTS petugas;
SET FOREIGN_KEY_CHECKS = 1;

CREATE TABLE petugas (
  id_petugas INT AUTO_INCREMENT PRIMARY KEY,
  username   VARCHAR(30)  NOT NULL UNIQUE,
  password   VARCHAR(100) NOT NULL,          -- hash SHA-256 (hex)
  nama       VARCHAR(100) NOT NULL
) ENGINE=InnoDB;

CREATE TABLE penyewa (
  id_penyewa INT AUTO_INCREMENT PRIMARY KEY,
  jenis      ENUM('MAHASISWA','UMUM') NOT NULL,
  nama       VARCHAR(100) NOT NULL,
  no_hp      VARCHAR(15)  NOT NULL UNIQUE,
  nim        VARCHAR(20)  NULL UNIQUE,
  prodi      VARCHAR(50)  NULL,
  alamat     VARCHAR(150) NULL
) ENGINE=InnoDB;

CREATE TABLE perlengkapan (
  kode                VARCHAR(10) PRIMARY KEY,
  jenis               ENUM('KAMERA','AKSESORI') NOT NULL,
  nama                VARCHAR(100) NOT NULL,
  stok                INT NOT NULL CHECK (stok >= 0),
  harga_sewa_per_hari DECIMAL(12,2) NOT NULL CHECK (harga_sewa_per_hari >= 0),
  merek               VARCHAR(50) NULL,
  jenis_aksesori      VARCHAR(50) NULL
) ENGINE=InnoDB;

CREATE TABLE penyewaan (
  no_penyewaan VARCHAR(20) PRIMARY KEY,
  tanggal      DATE NOT NULL,
  id_penyewa   INT NOT NULL,
  id_petugas   INT NOT NULL,
  status       ENUM('DISEWA','KEMBALI') NOT NULL DEFAULT 'DISEWA',
  CONSTRAINT fk_penyewaan_penyewa FOREIGN KEY (id_penyewa) REFERENCES penyewa(id_penyewa),
  CONSTRAINT fk_penyewaan_petugas FOREIGN KEY (id_petugas) REFERENCES petugas(id_petugas)
) ENGINE=InnoDB;

CREATE TABLE detail_penyewaan (
  id_detail         INT AUTO_INCREMENT PRIMARY KEY,
  no_penyewaan      VARCHAR(20) NOT NULL,
  kode_perlengkapan VARCHAR(10) NOT NULL,
  jumlah            INT NOT NULL CHECK (jumlah >= 1),
  tgl_kembali       DATE NULL,
  denda             DECIMAL(12,2) NOT NULL DEFAULT 0,
  CONSTRAINT fk_detail_penyewaan FOREIGN KEY (no_penyewaan)
    REFERENCES penyewaan(no_penyewaan) ON DELETE CASCADE,
  CONSTRAINT fk_detail_perlengkapan FOREIGN KEY (kode_perlengkapan)
    REFERENCES perlengkapan(kode)
) ENGINE=InnoDB;

-- Data contoh: petugas (admin / admin123, kasir / kasir123)
INSERT INTO petugas (username, password, nama) VALUES
  ('admin', SHA2('admin123', 256), 'Admin Rental'),
  ('kasir', SHA2('kasir123', 256), 'Kasir Satu');

-- Data contoh: penyewa (3 mahasiswa, 3 umum)
INSERT INTO penyewa (jenis, nama, no_hp, nim, prodi, alamat) VALUES
  ('MAHASISWA', 'Andi Pratama',    '081234567801', '202553001', 'Sistem Informasi', NULL),
  ('MAHASISWA', 'Citra Lestari',   '081234567802', '202553002', 'Teknik Informatika', NULL),
  ('MAHASISWA', 'Dimas Saputra',   '081234567803', '202553003', 'Teknik Elektro', NULL),
  ('UMUM',      'Budi Santoso',    '082345678901', NULL, NULL, 'Jl. Melati No. 5, Kudus'),
  ('UMUM',      'Sari Wulandari',  '082345678902', NULL, NULL, 'Jl. Kenanga No. 12, Pati'),
  ('UMUM',      'Hendra Wijaya',   '082345678903', NULL, NULL, 'Jl. Anggrek No. 3, Jepara');

-- Data contoh: perlengkapan (stok = jumlah tersedia saat ini)
INSERT INTO perlengkapan (kode, jenis, nama, stok, harga_sewa_per_hari, merek, jenis_aksesori) VALUES
  ('K001', 'KAMERA',   'Canon EOS 800D',   3, 150000, 'Canon', NULL),
  ('K002', 'KAMERA',   'Sony Alpha A6000', 1, 175000, 'Sony',  NULL),
  ('K003', 'KAMERA',   'Nikon D3500',      1, 160000, 'Nikon', NULL),
  ('A001', 'AKSESORI', 'Tripod',           5,  30000, NULL, 'Penyangga'),
  ('A002', 'AKSESORI', 'Memory Card 64GB', 3,  10000, NULL, 'Penyimpanan'),
  ('A003', 'AKSESORI', 'Lampu LED Studio', 2,  25000, NULL, 'Pencahayaan');

-- Data contoh: 3 transaksi
INSERT INTO penyewaan (no_penyewaan, tanggal, id_penyewa, id_petugas, status) VALUES
  ('PNY-001', '2026-12-14', 1, 1, 'KEMBALI'),
  ('PNY-002', '2026-12-15', 4, 1, 'DISEWA'),
  ('PNY-003', '2026-12-18', 2, 2, 'DISEWA');

INSERT INTO detail_penyewaan (no_penyewaan, kode_perlengkapan, jumlah, tgl_kembali, denda) VALUES
  ('PNY-001', 'K001', 1, '2026-12-19', 60000),
  ('PNY-001', 'A001', 1, '2026-12-19', 10000),
  ('PNY-002', 'K002', 1, NULL, 0),
  ('PNY-002', 'A002', 2, NULL, 0),
  ('PNY-003', 'K003', 1, NULL, 0),
  ('PNY-003', 'A003', 1, NULL, 0);