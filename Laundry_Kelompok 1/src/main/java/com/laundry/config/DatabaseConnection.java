package com.laundry.config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Konfigurasi koneksi database MySQL.
 * Sesuaikan HOST, PORT, USER, dan PASSWORD jika berbeda dengan XAMPP/MySQL Anda.
 */
public class DatabaseConnection {

    private static final String HOST = "localhost";
    private static final String PORT = "3306";
    private static final String DB_NAME = "db_laundry";
    private static final String USER = "root";
    private static final String PASSWORD = ""; // Kosong untuk default XAMPP, ubah jika MySQL Anda pakai password

    private static final String SERVER_URL = "jdbc:mysql://" + HOST + ":" + PORT + "/?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Jakarta";
    private static final String DB_URL = "jdbc:mysql://" + HOST + ":" + PORT + "/" + DB_NAME + "?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Jakarta";

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(DB_URL, USER, PASSWORD);
    }

    /**
     * Membuat database dan tabel secara otomatis jika belum ada,
     * sehingga proyek bisa langsung dijalankan tanpa error.
     */
    public static void initializeDatabase() throws SQLException {
        try (Connection conn = DriverManager.getConnection(SERVER_URL, USER, PASSWORD);
             Statement stmt = conn.createStatement()) {
            stmt.executeUpdate("CREATE DATABASE IF NOT EXISTS " + DB_NAME);
        }

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {

            stmt.executeUpdate(
                "CREATE TABLE IF NOT EXISTS paket_laundry (" +
                "id_paket INT AUTO_INCREMENT PRIMARY KEY, " +
                "nama_paket VARCHAR(100) NOT NULL, " +
                "harga_per_kg DOUBLE NOT NULL, " +
                "estimasi_hari INT NOT NULL DEFAULT 2" +
                ")"
            );

            stmt.executeUpdate(
                "CREATE TABLE IF NOT EXISTS transaksi_laundry (" +
                "id_transaksi INT AUTO_INCREMENT PRIMARY KEY, " +
                "nama_pelanggan VARCHAR(100) NOT NULL, " +
                "no_hp VARCHAR(25) NOT NULL, " +
                "id_paket INT NOT NULL, " +
                "berat_kg DOUBLE NOT NULL, " +
                "subtotal DOUBLE NOT NULL, " +
                "diskon DOUBLE NOT NULL DEFAULT 0, " +
                "total_harga DOUBLE NOT NULL, " +
                "tanggal_masuk DATE NOT NULL, " +
                "tanggal_selesai DATE NOT NULL, " +
                "status VARCHAR(30) NOT NULL DEFAULT 'Proses', " +
                "foto_cucian LONGBLOB NULL, " +
                "CONSTRAINT fk_transaksi_paket FOREIGN KEY (id_paket) " +
                "REFERENCES paket_laundry(id_paket) ON UPDATE CASCADE ON DELETE RESTRICT" +
                ")"
            );

            // Isi data paket default jika tabel masih kosong
            var rs = stmt.executeQuery("SELECT COUNT(*) FROM paket_laundry");
            if (rs.next() && rs.getInt(1) == 0) {
                stmt.executeUpdate(
                    "INSERT INTO paket_laundry (nama_paket, harga_per_kg, estimasi_hari) VALUES " +
                    "('Cuci Kering', 6000, 2)," +
                    "('Cuci Setrika Reguler', 8000, 2)," +
                    "('Cuci Setrika Express', 12000, 1)," +
                    "('Cuci Bedcover / Selimut', 15000, 3)"
                );
            }
        }
    }
}
