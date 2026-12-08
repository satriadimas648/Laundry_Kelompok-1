package com.laundry.controller;

import com.laundry.model.PaketLaundry;
import com.laundry.model.PaketLaundryDAO;
import java.sql.SQLException;
import java.util.List;

/**
 * Controller MVC untuk mengelola entitas PaketLaundry.
 */
public class PaketController {
    private final PaketLaundryDAO paketDAO;

    public PaketController() {
        this.paketDAO = new PaketLaundryDAO();
    }

    public List<PaketLaundry> getAllPaket() throws SQLException {
        return paketDAO.getAll();
    }

    public void tambahPaket(String namaPaket, double hargaPerKg, int estimasiHari) throws SQLException {
        validasi(namaPaket, hargaPerKg, estimasiHari);
        PaketLaundry p = new PaketLaundry(0, namaPaket.trim(), hargaPerKg, estimasiHari);
        paketDAO.insert(p);
    }

    public void ubahPaket(int id, String namaPaket, double hargaPerKg, int estimasiHari) throws SQLException {
        if (id <= 0) {
            throw new IllegalArgumentException("Pilih data paket dari tabel terlebih dahulu.");
        }
        validasi(namaPaket, hargaPerKg, estimasiHari);
        PaketLaundry p = new PaketLaundry(id, namaPaket.trim(), hargaPerKg, estimasiHari);
        paketDAO.update(p);
    }

    public void hapusPaket(int id) throws SQLException {
        if (id <= 0) {
            throw new IllegalArgumentException("Pilih data paket yang ingin dihapus.");
        }
        paketDAO.delete(id);
    }

    private void validasi(String namaPaket, double hargaPerKg, int estimasiHari) {
        if (namaPaket == null || namaPaket.trim().isEmpty()) {
            throw new IllegalArgumentException("Nama paket tidak boleh kosong.");
        }
        if (hargaPerKg <= 0) {
            throw new IllegalArgumentException("Harga per kg harus lebih dari 0.");
        }
        if (estimasiHari <= 0) {
            throw new IllegalArgumentException("Estimasi hari minimal 1 hari.");
        }
    }
}
