package com.arman.rentalkamera.model;

/** Kamera: denda Rp30.000 per unit per hari, asuransi Rp10.000 per unit per hari. */
public class Kamera extends Perlengkapan {
    private String merek;

    public Kamera() {
        super();
    }

    public Kamera(String kode, String nama, int stok, double hargaSewaPerHari, String merek) {
        super(kode, nama, stok, hargaSewaPerHari);
        setMerek(merek);
    }

    public String getMerek() {
        return merek;
    }

    public void setMerek(String merek) {
        if (merek == null || merek.trim().isEmpty()) {
            throw new IllegalArgumentException("Merek tidak boleh kosong");
        }
        this.merek = merek.trim();
    }

    @Override
    public double hitungDenda(int hari, int jumlah) {
        return hari * jumlah * 30000.0;
    }

    @Override
    public double getBiayaAsuransiPerHari() {
        return 10000.0;
    }

    @Override
    public String getJenis() {
        return "KAMERA";
    }

    @Override
    public String getInfoKhusus() {
        return merek;
    }
}