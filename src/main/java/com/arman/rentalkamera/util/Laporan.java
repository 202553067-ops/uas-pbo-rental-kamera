package com.arman.rentalkamera.util;

import java.util.List;

/** Isi satu laporan; dipakai bersama oleh preview di layar dan ekspor PDF. */
public record Laporan(String judul, List<String> keterangan, String[] kolom,
                      List<String[]> baris, List<String> ringkasan) {

    /** Format rupiah dengan titik sebagai pemisah ribuan. */
    public static String rupiah(double nilai) {
        return String.format("Rp%,.0f", nilai).replace(',', '.');
    }
}
