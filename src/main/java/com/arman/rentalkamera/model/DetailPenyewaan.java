package com.arman.rentalkamera.model;

import java.time.LocalDate;

/** Satu baris barang dalam penyewaan (composition di dalam Penyewaan). */
public class DetailPenyewaan {
    private Perlengkapan perlengkapan;
    private int jumlah;
    private LocalDate tglKembali;
    private double denda;

    public DetailPenyewaan() {
    }

    public DetailPenyewaan(Perlengkapan perlengkapan, int jumlah) {
        setPerlengkapan(perlengkapan);
        setJumlah(jumlah);
    }

    public Perlengkapan getPerlengkapan() {
        return perlengkapan;
    }

    public void setPerlengkapan(Perlengkapan perlengkapan) {
        if (perlengkapan == null) {
            throw new IllegalArgumentException("Perlengkapan tidak boleh kosong");
        }
        this.perlengkapan = perlengkapan;
    }

    public int getJumlah() {
        return jumlah;
    }

    /** Menolak jumlah kurang dari 1. */
    public void setJumlah(int jumlah) {
        if (jumlah < 1) {
            throw new IllegalArgumentException("Jumlah minimal 1");
        }
        this.jumlah = jumlah;
    }

    public LocalDate getTglKembali() {
        return tglKembali;
    }

    public void setTglKembali(LocalDate tglKembali) {
        this.tglKembali = tglKembali;
    }

    public double getDenda() {
        return denda;
    }

    public void setDenda(double denda) {
        this.denda = denda;
    }

    /** Subtotal dengan diskon; asuransi tidak didiskon. */
    public double hitungSubtotal(int lamaHari, double diskon) {
        double sewa = perlengkapan.getHargaSewaPerHari() * jumlah * lamaHari * (1 - diskon);
        double asuransi = perlengkapan.getBiayaAsuransiPerHari() * jumlah * lamaHari;
        return sewa + asuransi;
    }

    /** Overloading (F1): subtotal tanpa diskon. */
    public double hitungSubtotal(int lamaHari) {
        return hitungSubtotal(lamaHari, 0.0);
    }

    /** Denda baris ini; aturan ditentukan subclass Perlengkapan (polymorphism). */
    public double hitungDenda(int hariTerlambat) {
        return perlengkapan.hitungDenda(hariTerlambat, jumlah);
    }
}