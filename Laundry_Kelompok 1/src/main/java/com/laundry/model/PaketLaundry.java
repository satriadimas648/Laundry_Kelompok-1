package com.laundry.model;

/**
 * Entitas 1: PaketLaundry (Master Layanan Laundry)
 */
public class PaketLaundry extends BaseEntity {
    private String namaPaket;
    private double hargaPerKg;
    private int estimasiHari;

    public PaketLaundry() {
    }

    public PaketLaundry(int id, String namaPaket, double hargaPerKg, int estimasiHari) {
        super(id);
        this.namaPaket = namaPaket;
        this.hargaPerKg = hargaPerKg;
        this.estimasiHari = estimasiHari;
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

    public int getEstimasiHari() {
        return estimasiHari;
    }

    public void setEstimasiHari(int estimasiHari) {
        this.estimasiHari = estimasiHari;
    }

    @Override
    public String getRingkasan() {
        return namaPaket + " (Rp " + String.format("%,.0f", hargaPerKg) + "/kg, " + estimasiHari + " hari)";
    }

    @Override
    public String toString() {
        return namaPaket + " - Rp " + String.format("%,.0f", hargaPerKg) + "/kg (" + estimasiHari + " hr)";
    }
}
