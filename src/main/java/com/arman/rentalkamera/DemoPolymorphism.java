package com.arman.rentalkamera;

import com.arman.rentalkamera.model.Aksesori;
import com.arman.rentalkamera.model.DetailPenyewaan;
import com.arman.rentalkamera.model.Kamera;
import com.arman.rentalkamera.model.Mahasiswa;
import com.arman.rentalkamera.model.Penyewa;
import com.arman.rentalkamera.model.Penyewaan;
import com.arman.rentalkamera.model.Perlengkapan;
import com.arman.rentalkamera.model.Petugas;
import com.arman.rentalkamera.model.Umum;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Demo konsol Hari 1: inheritance, polymorphism, overloading, encapsulation. */
public class DemoPolymorphism {

    private static String rp(double nilai) {
        return String.format(new Locale("id", "ID"), "Rp%,.0f", nilai);
    }

    public static void main(String[] args) {
        // Upcasting: Kamera dan Aksesori disimpan sebagai Perlengkapan
        List<Perlengkapan> daftar = new ArrayList<>();
        daftar.add(new Kamera("K001", "Canon EOS 800D", 3, 150000, "Canon"));
        daftar.add(new Aksesori("A001", "Tripod", 5, 30000, "Penyangga"));

        System.out.println("=== Polymorphism: denda 2 hari, 1 unit ===");
        for (Perlengkapan p : daftar) {
            System.out.println(p.getJenis() + " | " + p.getNama()
                    + " | denda: " + rp(p.hitungDenda(2, 1))
                    + " | asuransi/hari: " + rp(p.getBiayaAsuransiPerHari()));
        }

        // Upcasting: Mahasiswa dan Umum disimpan sebagai Penyewa
        Penyewa mhs = new Mahasiswa(1, "Andi Pratama", "081234567890", "202553001", "Sistem Informasi");
        Penyewa umum = new Umum(2, "Budi Santoso", "082345678901", "Kudus");

        System.out.println();
        System.out.println("=== Aturan penyewa ===");
        Penyewa[] semua = {mhs, umum};
        for (Penyewa p : semua) {
            System.out.println(p.getJenis() + " | " + p.getNama()
                    + " | batas: " + p.getBatasSewa() + " item"
                    + " | lama: " + p.getLamaSewa() + " hari"
                    + " | diskon: " + (int) (p.getDiskon() * 100) + "%"
                    + " | jaminan: " + p.getJenisJaminan());
        }

        Petugas petugas = new Petugas(1, "admin", "admin123", "Petugas Satu");
        Penyewaan sewa = new Penyewaan("PNY-001", LocalDate.now(), mhs, petugas);
        sewa.tambahDetail(new DetailPenyewaan(daftar.get(0), 1));
        sewa.tambahDetail(new DetailPenyewaan(daftar.get(1), 1));

        System.out.println();
        System.out.println("=== Penyewaan " + sewa.getNo() + " (" + sewa.getPenyewa().getNama() + ") ===");
        System.out.println("Total item  : " + sewa.getTotalItem() + " (batas " + mhs.getBatasSewa() + ")");
        System.out.println("Total sewa  : " + rp(sewa.getTotalSewa()));
        System.out.println("Denda 2 hari: " + rp(sewa.getTotalDenda(2)));

        // Overloading: hitungSubtotal(lama) dan hitungSubtotal(lama, diskon)
        DetailPenyewaan d = sewa.getDetails().get(0);
        System.out.println("Overloading : tanpa diskon " + rp(d.hitungSubtotal(3))
                + " | diskon 20% " + rp(d.hitungSubtotal(3, 0.20)));

        // Encapsulation: setter menolak nilai tidak sah
        System.out.println();
        System.out.println("=== Validasi setter ===");
        try {
            daftar.get(0).setStok(-1);
        } catch (IllegalArgumentException e) {
            System.out.println("Ditolak: " + e.getMessage());
        }
    }
}