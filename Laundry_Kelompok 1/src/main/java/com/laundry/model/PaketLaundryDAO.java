package com.laundry.model;

import com.laundry.config.DatabaseConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO (Data Access Object) untuk operasi CRUD tabel paket_laundry.
 */
public class PaketLaundryDAO {

    public List<PaketLaundry> getAll() throws SQLException {
        List<PaketLaundry> list = new ArrayList<>();
        String sql = "SELECT id_paket, nama_paket, harga_per_kg, estimasi_hari FROM paket_laundry ORDER BY id_paket ASC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                PaketLaundry p = new PaketLaundry(
                    rs.getInt("id_paket"),
                    rs.getString("nama_paket"),
                    rs.getDouble("harga_per_kg"),
                    rs.getInt("estimasi_hari")
                );
                list.add(p);
            }
        }
        return list;
    }

    public void insert(PaketLaundry paket) throws SQLException {
        String sql = "INSERT INTO paket_laundry (nama_paket, harga_per_kg, estimasi_hari) VALUES (?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, paket.getNamaPaket());
            ps.setDouble(2, paket.getHargaPerKg());
            ps.setInt(3, paket.getEstimasiHari());
            ps.executeUpdate();
        }
    }

    public void update(PaketLaundry paket) throws SQLException {
        String sql = "UPDATE paket_laundry SET nama_paket = ?, harga_per_kg = ?, estimasi_hari = ? WHERE id_paket = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, paket.getNamaPaket());
            ps.setDouble(2, paket.getHargaPerKg());
            ps.setInt(3, paket.getEstimasiHari());
            ps.setInt(4, paket.getId());
            ps.executeUpdate();
        }
    }

    public void delete(int idPaket) throws SQLException {
        String sql = "DELETE FROM paket_laundry WHERE id_paket = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idPaket);
            ps.executeUpdate();
        }
    }
}
