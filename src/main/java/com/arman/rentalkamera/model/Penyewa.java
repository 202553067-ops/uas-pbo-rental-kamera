package com.arman.rentalkamera.model;

/** Superclass abstract untuk semua penyewa (F3: inheritance, F2: encapsulation). */
public abstract class Penyewa {
    private int id;
    private String nama;
    private String noHp;

    /** Constructor kosong. */
    public Penyewa() {
    }

    /** Constructor berparameter; validasi lewat setter. */
    public Penyewa(int id, String nama, String noHp) {
        this.id = id;
        setNama(nama);
        setNoHp(noHp);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNama() {
        return nama;
    }

    /** Menolak nama kosong. */
    public void setNama(String nama) {
        if (nama == null || nama.trim().isEmpty()) {
            throw new IllegalArgumentException("Nama tidak boleh kosong");
        }
        this.nama = nama.trim();
    }

    public String getNoHp() {
        return noHp;
    }

    /** Menolak nomor HP yang bukan angka 8-15 digit. */
    public void setNoHp(String noHp) {
        if (noHp == null || !noHp.trim().matches("\\d{8,15}")) {
            throw new IllegalArgumentException("No HP harus angka 8-15 digit");
        }
        this.noHp = noHp.trim();
    }

    /** Batas jumlah item per transaksi (di-override subclass). */
    public abstract int getBatasSewa();

    /** Lama sewa standar dalam hari (di-override subclass). */
    public abstract int getLamaSewa();

    /** Diskon sewa, 0.20 berarti 20% (di-override subclass). */
    public abstract double getDiskon();

    /** Jaminan identitas yang wajib diserahkan (ciri khas). */
    public abstract String getJenisJaminan();

    /** Kode jenis untuk kolom "jenis" di database. */
    public abstract String getJenis();

        /** NIM; hanya bernilai untuk Mahasiswa (di-override), selain itu null. */
    public String getNim() {
        return null;
    }

    /** Prodi; hanya bernilai untuk Mahasiswa (di-override), selain itu null. */
    public String getProdi() {
        return null;
    }

    /** Alamat; hanya bernilai untuk Umum (di-override), selain itu null. */
    public String getAlamat() {
        return null;
    }

    /** Ringkasan info khusus subclass untuk ditampilkan di tabel. */
    public abstract String getInfoKhusus();

    @Override
    public String toString() {
        return getJenis() + " - " + nama;
    }
}