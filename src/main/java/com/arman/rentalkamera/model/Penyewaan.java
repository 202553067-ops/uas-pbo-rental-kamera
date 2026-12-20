package com.arman.rentalkamera.model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Header transaksi penyewaan: aggregation ke Penyewa dan Petugas, composition ke DetailPenyewaan. */
public class Penyewaan {
    public static final String STATUS_DISEWA = "DISEWA";
    public static final String STATUS_KEMBALI = "KEMBALI";

    private String no;
    private LocalDate tanggal;
    private Penyewa penyewa;
    private Petugas petugas;
    private String status = STATUS_DISEWA;
    private final List<DetailPenyewaan> details = new ArrayList<>();

    public Penyewaan() {
    }

    public Penyewaan(String no, LocalDate tanggal, Penyewa penyewa, Petugas petugas) {
        setNo(no);
        setTanggal(tanggal);
        setPenyewa(penyewa);
        setPetugas(petugas);
    }

    public String getNo() {
        return no;
    }

    public void setNo(String no) {
        if (no == null || no.trim().isEmpty()) {
            throw new IllegalArgumentException("Nomor transaksi tidak boleh kosong");
        }
        this.no = no.trim();
    }

    public LocalDate getTanggal() {
        return tanggal;
    }

    public void setTanggal(LocalDate tanggal) {
        if (tanggal == null) {
            throw new IllegalArgumentException("Tanggal tidak boleh kosong");
        }
        this.tanggal = tanggal;
    }

    public Penyewa getPenyewa() {
        return penyewa;
    }

    public void setPenyewa(Penyewa penyewa) {
        if (penyewa == null) {
            throw new IllegalArgumentException("Penyewa tidak boleh kosong");
        }
        this.penyewa = penyewa;
    }

    public Petugas getPetugas() {
        return petugas;
    }

    public void setPetugas(Petugas petugas) {
        if (petugas == null) {
            throw new IllegalArgumentException("Petugas tidak boleh kosong");
        }
        this.petugas = petugas;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        if (status == null || status.trim().isEmpty()) {
            throw new IllegalArgumentException("Status tidak boleh kosong");
        }
        this.status = status;
    }

    /** Daftar detail hanya-baca; tambah lewat tambahDetail. */
    public List<DetailPenyewaan> getDetails() {
        return Collections.unmodifiableList(details);
    }

    public void tambahDetail(DetailPenyewaan d) {
        if (d == null) {
            throw new IllegalArgumentException("Detail tidak boleh kosong");
        }
        details.add(d);
    }

    /** Total unit semua barang (dipakai untuk cek batas sewa di service nanti). */
    public int getTotalItem() {
        int total = 0;
        for (DetailPenyewaan d : details) {
            total += d.getJumlah();
        }
        return total;
    }

    /** Total sewa + asuransi; tanpa instanceof, cukup loop dan panggil method. */
    public double getTotalSewa() {
        double total = 0;
        for (DetailPenyewaan d : details) {
            total += d.hitungSubtotal(penyewa.getLamaSewa(), penyewa.getDiskon());
        }
        return total;
    }

    /** Total denda untuk hari terlambat tertentu (polymorphism lewat upcasting). */
    public double getTotalDenda(int hariTerlambat) {
        double total = 0;
        for (DetailPenyewaan d : details) {
            total += d.hitungDenda(hariTerlambat);
        }
        return total;
    }
}