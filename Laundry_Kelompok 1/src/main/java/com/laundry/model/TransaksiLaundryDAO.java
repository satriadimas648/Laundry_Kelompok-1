package com.laundry.model;

import com.laundry.config.DatabaseConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO (Data Access Object) untuk operasi CRUD tabel transaksi_laundry
 * dengan relasi JOIN ke tabel paket_laundry serta dukungan gambar LONGBLOB.
 */
public class TransaksiLaundryDAO {

    public List<TransaksiLaundry> getAll(String keyword) throws SQLException {
        List<TransaksiLaundry> list = new ArrayList<>();
        String sql =
            "SELECT t.id_transaksi, t.nama_pelanggan, t.no_hp, t.id_paket, " +
            "p.nama_paket, p.harga_per_kg, t.berat_kg, t.subtotal, t.diskon, " +
            "t.total_harga, t.tanggal_masuk, t.tanggal_selesai, t.status, t.foto_cucian " +
            "FROM transaksi_laundry t " +
            "INNER JOIN paket_laundry p ON t.id_paket = p.id_paket " +
            "WHERE t.nama_pelanggan LIKE ? OR t.no_hp LIKE ? OR p.nama_paket LIKE ? OR t.status LIKE ? " +
            "ORDER BY t.id_transaksi DESC";

        String search = "%" + (keyword == null ? "" : keyword.trim()) + "%";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, search);
            ps.setString(2, search);
            ps.setString(3, search);
            ps.setString(4, search);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    TransaksiLaundry t = new TransaksiLaundry();
                    t.setId(rs.getInt("id_transaksi"));
                    t.setNamaPelanggan(rs.getString("nama_pelanggan"));
                    t.setNoHp(rs.getString("no_hp"));
                    t.setIdPaket(rs.getInt("id_paket"));
                    t.setNamaPaket(rs.getString("nama_paket"));
                    t.setHargaPerKg(rs.getDouble("harga_per_kg"));
                    t.setBeratKg(rs.getDouble("berat_kg"));
                    t.setSubtotal(rs.getDouble("subtotal"));
                    t.setDiskon(rs.getDouble("diskon"));
                    t.setTotalHarga(rs.getDouble("total_harga"));

                    Date tglMasuk = rs.getDate("tanggal_masuk");
                    Date tglSelesai = rs.getDate("tanggal_selesai");
                    if (tglMasuk != null) t.setTanggalMasuk(tglMasuk.toLocalDate());
                    if (tglSelesai != null) t.setTanggalSelesai(tglSelesai.toLocalDate());

                    t.setStatus(rs.getString("status"));
                    t.setFotoCucian(rs.getBytes("foto_cucian"));
                    list.add(t);
                }
            }
        }
        return list;
    }

    public void insert(TransaksiLaundry t) throws SQLException {
        String sql =
            "INSERT INTO transaksi_laundry " +
            "(nama_pelanggan, no_hp, id_paket, berat_kg, subtotal, diskon, total_harga, tanggal_masuk, tanggal_selesai, status, foto_cucian) " +
            "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, t.getNamaPelanggan());
            ps.setString(2, t.getNoHp());
            ps.setInt(3, t.getIdPaket());
            ps.setDouble(4, t.getBeratKg());
            ps.setDouble(5, t.getSubtotal());
            ps.setDouble(6, t.getDiskon());
            ps.setDouble(7, t.getTotalHarga());
            ps.setDate(8, Date.valueOf(t.getTanggalMasuk()));
            ps.setDate(9, Date.valueOf(t.getTanggalSelesai()));
            ps.setString(10, t.getStatus());
            if (t.getFotoCucian() != null) {
                ps.setBytes(11, t.getFotoCucian());
            } else {
                ps.setNull(11, Types.LONGVARBINARY);
            }
            ps.executeUpdate();
        }
    }

    public void update(TransaksiLaundry t) throws SQLException {
        String sql =
            "UPDATE transaksi_laundry SET " +
            "nama_pelanggan = ?, no_hp = ?, id_paket = ?, berat_kg = ?, " +
            "subtotal = ?, diskon = ?, total_harga = ?, tanggal_masuk = ?, " +
            "tanggal_selesai = ?, status = ?, foto_cucian = ? " +
            "WHERE id_transaksi = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, t.getNamaPelanggan());
            ps.setString(2, t.getNoHp());
            ps.setInt(3, t.getIdPaket());
            ps.setDouble(4, t.getBeratKg());
            ps.setDouble(5, t.getSubtotal());
            ps.setDouble(6, t.getDiskon());
            ps.setDouble(7, t.getTotalHarga());
            ps.setDate(8, Date.valueOf(t.getTanggalMasuk()));
            ps.setDate(9, Date.valueOf(t.getTanggalSelesai()));
            ps.setString(10, t.getStatus());
            if (t.getFotoCucian() != null) {
                ps.setBytes(11, t.getFotoCucian());
            } else {
                ps.setNull(11, Types.LONGVARBINARY);
            }
            ps.setInt(12, t.getId());
            ps.executeUpdate();
        }
    }

    public void delete(int idTransaksi) throws SQLException {
        String sql = "DELETE FROM transaksi_laundry WHERE id_transaksi = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idTransaksi);
            ps.executeUpdate();
        }
    }

    /**
     * Mengambil statistik ringkas langsung dari database untuk Dashboard.
     * Index: [0]=totalTransaksi, [1]=totalPendapatan, [2]=sedangProses, [3]=totalBeratKg
     */
    public double[] getStatistikDashboard() throws SQLException {
        double[] stats = new double[4];
        String sql =
            "SELECT COUNT(*) AS total_trx, " +
            "COALESCE(SUM(total_harga), 0) AS total_pendapatan, " +
            "SUM(CASE WHEN status = 'Proses' THEN 1 ELSE 0 END) AS sedang_proses, " +
            "COALESCE(SUM(berat_kg), 0) AS total_berat " +
            "FROM transaksi_laundry";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                stats[0] = rs.getDouble("total_trx");
                stats[1] = rs.getDouble("total_pendapatan");
                stats[2] = rs.getDouble("sedang_proses");
                stats[3] = rs.getDouble("total_berat");
            }
        }
        return stats;
    }
}
