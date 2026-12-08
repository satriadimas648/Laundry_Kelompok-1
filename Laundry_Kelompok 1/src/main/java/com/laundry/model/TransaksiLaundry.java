package com.laundry.model;

import java.time.LocalDate;

/**
 * Entitas 2: TransaksiLaundry (Berelasi dengan PaketLaundry melalui idPaket)
 * Menyimpan logika bisnis pengolahan data (subtotal, diskon otomatis, total, estimasi selesai)
 * serta data gambar cucian (byte[]).
 */
public class TransaksiLaundry extends BaseEntity {
    private String namaPelanggan;
    private String noHp;
    private int idPaket;
    private String namaPaket; // Diambil dari hasil JOIN
    private double hargaPerKg; // Diambil dari hasil JOIN
    private double beratKg;
    private double subtotal;
    private double diskon;
    private double totalHarga;
    private LocalDate tanggalMasuk;
    private LocalDate tanggalSelesai;
    private String status;
    private byte[] fotoCucian;

    public static final double BATAS_DISKON_KG = 5.0;
    public static final double PERSEN_DISKON = 0.10; // Diskon 10% jika berat >= 5 kg

    public TransaksiLaundry() {
    }

    /**
     * Mengolah data mentah (berat, harga paket, estimasi hari) menjadi nilai tambah:
     * - Subtotal = berat * hargaPerKg
     * - Diskon otomatis 10% jika berat >= 5 kg
     * - Total Harga = subtotal - diskon
     * - Tanggal Selesai = tanggalMasuk + estimasiHari
     */
    public void hitungBiayaDanEstimasi(PaketLaundry paket) {
        this.idPaket = paket.getId();
        this.namaPaket = paket.getNamaPaket();
        this.hargaPerKg = paket.getHargaPerKg();
        this.subtotal = this.beratKg * paket.getHargaPerKg();
        this.diskon = (this.beratKg >= BATAS_DISKON_KG) ? (this.subtotal * PERSEN_DISKON) : 0.0;
        this.totalHarga = this.subtotal - this.diskon;
        if (this.tanggalMasuk == null) {
            this.tanggalMasuk = LocalDate.now();
        }
        this.tanggalSelesai = this.tanggalMasuk.plusDays(paket.getEstimasiHari());
    }

    public String getNamaPelanggan() {
        return namaPelanggan;
    }

    public void setNamaPelanggan(String namaPelanggan) {
        this.namaPelanggan = namaPelanggan;
    }

    public String getNoHp() {
        return noHp;
    }

    public void setNoHp(String noHp) {
        this.noHp = noHp;
    }

    public int getIdPaket() {
        return idPaket;
    }

    public void setIdPaket(int idPaket) {
        this.idPaket = idPaket;
    }

    public String getNamaPaket() {
        return namaPaket;
    }

    public void setNamaPaket(String namaPaket) {
        this.namaPaket = namaPaket;
    }

    public double getHargaPerKg() {
        return hargaPerKg;
    }

    public void setHargaPerKg(double hargaPerKg) {
        this.hargaPerKg = hargaPerKg;
    }

    public double getBeratKg() {
        return beratKg;
    }

    public void setBeratKg(double beratKg) {
        this.beratKg = beratKg;
    }

    public double getSubtotal() {
        return subtotal;
    }

    public void setSubtotal(double subtotal) {
        this.subtotal = subtotal;
    }

    public double getDiskon() {
        return diskon;
    }

    public void setDiskon(double diskon) {
        this.diskon = diskon;
    }

    public double getTotalHarga() {
        return totalHarga;
    }

    public void setTotalHarga(double totalHarga) {
        this.totalHarga = totalHarga;
    }

    public LocalDate getTanggalMasuk() {
        return tanggalMasuk;
    }

    public void setTanggalMasuk(LocalDate tanggalMasuk) {
        this.tanggalMasuk = tanggalMasuk;
    }

    public LocalDate getTanggalSelesai() {
        return tanggalSelesai;
    }

    public void setTanggalSelesai(LocalDate tanggalSelesai) {
        this.tanggalSelesai = tanggalSelesai;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public byte[] getFotoCucian() {
        return fotoCucian;
    }

    public void setFotoCucian(byte[] fotoCucian) {
        this.fotoCucian = fotoCucian;
    }

    @Override
    public String getRingkasan() {
        return "#" + id + " - " + namaPelanggan + " (" + namaPaket + ", " + beratKg + " kg) = Rp " + String.format("%,.0f", totalHarga);
    }
}
