package com.arman.rentalkamera.model;

/** Aksesori: denda Rp5.000 per unit per hari, tanpa asuransi. */
public class Aksesori extends Perlengkapan {
    private String jenisAksesori;

    public Aksesori() {
        super();
    }

    public Aksesori(String kode, String nama, int stok, double hargaSewaPerHari, String jenisAksesori) {
        super(kode, nama, stok, hargaSewaPerHari);
        setJenisAksesori(jenisAksesori);
    }

    public String getJenisAksesori() {
        return jenisAksesori;
    }

    public void setJenisAksesori(String jenisAksesori) {
        if (jenisAksesori == null || jenisAksesori.trim().isEmpty()) {
            throw new IllegalArgumentException("Jenis aksesori tidak boleh kosong");
        }
        this.jenisAksesori = jenisAksesori.trim();
    }

    @Override
    public double hitungDenda(int hari, int jumlah) {
        return hari * jumlah * 5000.0;
    }

    @Override
    public double getBiayaAsuransiPerHari() {
        return 0.0;
    }

    @Override
    public String getJenis() {
        return "AKSESORI";
    }

    @Override
    public String getInfoKhusus() {
        return jenisAksesori;
    }
}