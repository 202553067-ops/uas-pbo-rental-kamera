package com.arman.rentalkamera.model;

/** Superclass abstract untuk barang yang disewakan (F3, F4). */
public abstract class Perlengkapan {
    private String kode;
    private String nama;
    private int stok;
    private double hargaSewaPerHari;

    public Perlengkapan() {
    }

    public Perlengkapan(String kode, String nama, int stok, double hargaSewaPerHari) {
        setKode(kode);
        setNama(nama);
        setStok(stok);
        setHargaSewaPerHari(hargaSewaPerHari);
    }

    public String getKode() {
        return kode;
    }

    /** Menolak kode kosong atau lebih panjang dari kolom database. */
    public void setKode(String kode) {
        if (kode == null || kode.trim().isEmpty()) {
            throw new IllegalArgumentException("Kode tidak boleh kosong");
        }
        if (kode.trim().length() > 10) {
            throw new IllegalArgumentException("Kode maksimal 10 karakter");
        }
        this.kode = kode.trim();
    }

    public String getNama() {
        return nama;
    }

    public void setNama(String nama) {
        if (nama == null || nama.trim().isEmpty()) {
            throw new IllegalArgumentException("Nama tidak boleh kosong");
        }
        this.nama = nama.trim();
    }

    public int getStok() {
        return stok;
    }

    /** Menolak stok negatif. */
    public void setStok(int stok) {
        if (stok < 0) {
            throw new IllegalArgumentException("Stok tidak boleh negatif");
        }
        this.stok = stok;
    }

    public double getHargaSewaPerHari() {
        return hargaSewaPerHari;
    }

    /** Menolak harga negatif. */
    public void setHargaSewaPerHari(double hargaSewaPerHari) {
        if (hargaSewaPerHari < 0) {
            throw new IllegalArgumentException("Harga sewa tidak boleh negatif");
        }
        this.hargaSewaPerHari = hargaSewaPerHari;
    }

    /** Denda keterlambatan: aturan berbeda tiap jenis (polymorphism). */
    public abstract double hitungDenda(int hari, int jumlah);

    /** Biaya asuransi per unit per hari (ciri khas). */
    public abstract double getBiayaAsuransiPerHari();

    /** Kode jenis untuk kolom "jenis" di database. */
    public abstract String getJenis();

    /** Info ciri khas subclass untuk ditampilkan di tabel. */
    public abstract String getInfoKhusus();

    /** Merek; hanya bernilai untuk Kamera (di-override), selain itu null. */
    public String getMerek() {
        return null;
    }

    /** Jenis aksesori; hanya bernilai untuk Aksesori (di-override), selain itu null. */
    public String getJenisAksesori() {
        return null;
    }

    @Override
    public String toString() {
        return kode + " - " + nama;
    }
}