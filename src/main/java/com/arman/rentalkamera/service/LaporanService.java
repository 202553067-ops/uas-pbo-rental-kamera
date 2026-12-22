package com.arman.rentalkamera.service;

import com.arman.rentalkamera.dao.LaporanDao;
import com.arman.rentalkamera.model.DetailPenyewaan;
import com.arman.rentalkamera.model.Penyewa;
import com.arman.rentalkamera.model.Penyewaan;
import com.arman.rentalkamera.util.Laporan;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** Menyusun isi laporan L1 (bukti penyewaan) dan L2 (rekap per periode). */
public class LaporanService {
    private final PenyewaanService penyewaanService = new PenyewaanService();
    private final LaporanDao dao = new LaporanDao();

    /** L1: header transaksi ditambah seluruh detailnya. */
    public Laporan bukti(Penyewaan s) {
        Penyewa p = s.getPenyewa();
        List<String[]> baris = new ArrayList<>();
        double denda = 0;
        for (DetailPenyewaan d : s.getDetails()) {
            baris.add(new String[]{d.getPerlengkapan().getKode(), d.getPerlengkapan().getNama(),
                    String.valueOf(d.getJumlah()),
                    Laporan.rupiah(d.hitungSubtotal(p.getLamaSewa(), p.getDiskon())),
                    Laporan.rupiah(d.getDenda())});
            denda += d.getDenda();
        }
        List<String> keterangan = List.of(
                "No. transaksi : " + s.getNo(),
                "Tanggal sewa : " + s.getTanggal() + "   Jatuh tempo : " + penyewaanService.jatuhTempo(s),
                "Penyewa : " + p.getNama() + " (" + p.getJenis() + "), HP " + p.getNoHp(),
                "Petugas : " + s.getPetugas().getNama() + "   Status : " + s.getStatus(),
                "Jaminan : " + p.getJenisJaminan());
        List<String> ringkasan = List.of(
                "Total item : " + s.getTotalItem(),
                "Total sewa : " + Laporan.rupiah(s.getTotalSewa()),
                "Total denda : " + Laporan.rupiah(denda));
        return new Laporan("Bukti Penyewaan", keterangan,
                new String[]{"Kode", "Perlengkapan", "Jumlah", "Subtotal", "Denda"}, baris, ringkasan);
    }

    /** L2: rekap per penyewa antara tanggal awal dan akhir (keduanya ikut dihitung). */
    public Laporan rekap(LocalDate awal, LocalDate akhir) throws SQLException {
        if (awal.isAfter(akhir)) {
            throw new IllegalArgumentException("Tanggal awal tidak boleh sesudah tanggal akhir.");
        }
        List<String[]> baris = new ArrayList<>();
        int transaksi = 0;
        int unit = 0;
        double denda = 0;
        for (LaporanDao.Rekap r : dao.rekapPerPenyewa(awal, akhir)) {
            baris.add(new String[]{r.nama(), r.jenis(), String.valueOf(r.transaksi()),
                    String.valueOf(r.unit()), Laporan.rupiah(r.denda())});
            transaksi += r.transaksi();
            unit += r.unit();
            denda += r.denda();
        }
        return new Laporan("Rekap Penyewaan per Periode",
                List.of("Periode : " + awal + " s.d. " + akhir),
                new String[]{"Penyewa", "Jenis", "Jml transaksi", "Jml unit", "Total denda"}, baris,
                List.of("Total transaksi : " + transaksi, "Total unit : " + unit,
                        "Total denda : " + Laporan.rupiah(denda)));
    }
}
