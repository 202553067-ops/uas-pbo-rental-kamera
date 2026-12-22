package com.arman.rentalkamera.model;

/** Penyewa umum (non-mahasiswa). */
public class Umum extends Penyewa {
    private String alamat;

    public Umum() {
        super();
    }

    public Umum(int id, String nama, String noHp, String alamat) {
        super(id, nama, noHp);
        setAlamat(alamat);
    }

    public String getAlamat() {
        return alamat;
    }

    public void setAlamat(String alamat) {
        if (alamat == null || alamat.trim().isEmpty()) {
            throw new IllegalArgumentException("Alamat tidak boleh kosong");
        }
        this.alamat = alamat.trim();
    }

    @Override
    public int getBatasSewa() {
        return 4;
    }

    @Override
    public int getLamaSewa() {
        return 7;
    }

    @Override
    public double getDiskon() {
        return 0.0;
    }

    @Override
    public String getJenisJaminan() {
        return "KTP asli";
    }

    @Override
    public String getJenis() {
        return "UMUM";
    }

    @Override
    public String getInfoKhusus() {
        return alamat;
    }
}