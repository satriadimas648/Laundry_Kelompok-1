-- ======================================================
-- Database: db_laundry
-- Proyek PBO (MVC + CRUD + Relasi Tabel + Gambar BLOB)
-- ======================================================

CREATE DATABASE IF NOT EXISTS db_laundry;
USE db_laundry;

-- Entitas 1: Master Paket Laundry
CREATE TABLE IF NOT EXISTS paket_laundry (
    id_paket INT AUTO_INCREMENT PRIMARY KEY,
    nama_paket VARCHAR(100) NOT NULL,
    harga_per_kg DOUBLE NOT NULL,
    estimasi_hari INT NOT NULL DEFAULT 2
);

-- Entitas 2: Transaksi Laundry (Berelasi ke paket_laundry)
CREATE TABLE IF NOT EXISTS transaksi_laundry (
    id_transaksi INT AUTO_INCREMENT PRIMARY KEY,
    nama_pelanggan VARCHAR(100) NOT NULL,
    no_hp VARCHAR(25) NOT NULL,
    id_paket INT NOT NULL,
    berat_kg DOUBLE NOT NULL,
    subtotal DOUBLE NOT NULL,
    diskon DOUBLE NOT NULL DEFAULT 0,
    total_harga DOUBLE NOT NULL,
    tanggal_masuk DATE NOT NULL,
    tanggal_selesai DATE NOT NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'Proses',
    foto_cucian LONGBLOB NULL,
    CONSTRAINT fk_transaksi_paket
        FOREIGN KEY (id_paket) REFERENCES paket_laundry(id_paket)
        ON UPDATE CASCADE
        ON DELETE RESTRICT
);

-- Data Awal Paket Laundry
INSERT INTO paket_laundry (nama_paket, harga_per_kg, estimasi_hari) VALUES
('Cuci Kering', 6000, 2),
('Cuci Setrika Reguler', 8000, 2),
('Cuci Setrika Express', 12000, 1),
('Cuci Bedcover / Selimut', 15000, 3);

-- Data Contoh Transaksi Laundry
INSERT INTO transaksi_laundry
(nama_pelanggan, no_hp, id_paket, berat_kg, subtotal, diskon, total_harga, tanggal_masuk, tanggal_selesai, status, foto_cucian)
VALUES
('Budi Santoso', '081234567890', 2, 3.0, 24000, 0, 24000, CURDATE(), DATE_ADD(CURDATE(), INTERVAL 2 DAY), 'Proses', NULL),
('Siti Aminah', '082298765432', 3, 6.0, 72000, 7200, 64800, CURDATE(), DATE_ADD(CURDATE(), INTERVAL 1 DAY), 'Selesai', NULL);
