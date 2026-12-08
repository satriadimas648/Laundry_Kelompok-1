package com.laundry.controller;

import com.laundry.model.PaketLaundry;
import com.laundry.model.TransaksiLaundry;
import com.laundry.model.TransaksiLaundryDAO;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

/**
 * Controller MVC untuk mengelola entitas TransaksiLaundry.
 */
public class TransaksiController {
    private final TransaksiLaundryDAO transaksiDAO;

    public TransaksiController() {
        this.transaksiDAO = new TransaksiLaundryDAO();
    }

    public List<TransaksiLaundry> getAllTransaksi(String keyword) throws SQLException {
        return transaksiDAO.getAll(keyword);
    }

    public double[] getStatistikDashboard() throws SQLException {
        return transaksiDAO.getStatistikDashboard();
    }

    public TransaksiLaundry hitungPreview(PaketLaundry paket, double beratKg, LocalDate tanggalMasuk) {
        TransaksiLaundry t = new TransaksiLaundry();
        t.setBeratKg(beratKg);
        t.setTanggalMasuk(tanggalMasuk != null ? tanggalMasuk : LocalDate.now());
        t.hitungBiayaDanEstimasi(paket);
        return t;
    }

    public void tambahTransaksi(String namaPelanggan, String noHp, PaketLaundry paket,
                                double beratKg, String status, byte[] fotoCucian) throws SQLException {
        validasi(namaPelanggan, noHp, paket, beratKg);

        TransaksiLaundry t = new TransaksiLaundry();
        t.setNamaPelanggan(namaPelanggan.trim());
        t.setNoHp(noHp.trim());
        t.setBeratKg(beratKg);
        t.setTanggalMasuk(LocalDate.now());
        t.setStatus(status);
        t.setFotoCucian(fotoCucian);
        t.hitungBiayaDanEstimasi(paket);

        transaksiDAO.insert(t);
    }

    public void ubahTransaksi(int id, String namaPelanggan, String noHp, PaketLaundry paket,
                              double beratKg, LocalDate tanggalMasuk, String status, byte[] fotoCucian) throws SQLException {
        if (id <= 0) {
            throw new IllegalArgumentException("Pilih data transaksi dari tabel terlebih dahulu.");
        }
        validasi(namaPelanggan, noHp, paket, beratKg);

        TransaksiLaundry t = new TransaksiLaundry();
        t.setId(id);
        t.setNamaPelanggan(namaPelanggan.trim());
        t.setNoHp(noHp.trim());
        t.setBeratKg(beratKg);
        t.setTanggalMasuk(tanggalMasuk != null ? tanggalMasuk : LocalDate.now());
        t.setStatus(status);
        t.setFotoCucian(fotoCucian);
        t.hitungBiayaDanEstimasi(paket);

        transaksiDAO.update(t);
    }

    public void hapusTransaksi(int id) throws SQLException {
        if (id <= 0) {
            throw new IllegalArgumentException("Pilih transaksi yang ingin dihapus.");
        }
        transaksiDAO.delete(id);
    }

    private void validasi(String namaPelanggan, String noHp, PaketLaundry paket, double beratKg) {
        if (namaPelanggan == null || namaPelanggan.trim().isEmpty()) {
            throw new IllegalArgumentException("Nama pelanggan tidak boleh kosong.");
        }
        if (noHp == null || noHp.trim().isEmpty()) {
            throw new IllegalArgumentException("Nomor HP tidak boleh kosong.");
        }
        if (paket == null) {
            throw new IllegalArgumentException("Silakan pilih paket laundry.");
        }
        if (beratKg <= 0) {
            throw new IllegalArgumentException("Berat cucian harus lebih dari 0 kg.");
        }
    }
}
