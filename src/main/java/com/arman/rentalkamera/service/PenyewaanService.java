package com.arman.rentalkamera.service;

import com.arman.rentalkamera.dao.PenyewaanDao;
import com.arman.rentalkamera.dao.PerlengkapanDao;
import com.arman.rentalkamera.model.DetailPenyewaan;
import com.arman.rentalkamera.model.Penyewa;
import com.arman.rentalkamera.model.Penyewaan;
import com.arman.rentalkamera.model.Perlengkapan;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Aturan bisnis penyewaan: batas sewa, stok, jatuh tempo, dan denda. */
public class PenyewaanService {
    private final PenyewaanDao dao = new PenyewaanDao();
    private final PerlengkapanDao perlengkapanDao = new PerlengkapanDao();

    public List<Penyewaan> cariSemua() throws SQLException {
        return dao.cariSemua();
    }

    public int jumlahMasihDisewa(Penyewa p) throws SQLException {
        return dao.jumlahMasihDisewa(p.getId());
    }

    /** Memeriksa semua aturan, lalu menyimpan transaksi. */
    public void sewa(Penyewaan s) throws SQLException {
        if (s.getDetails().isEmpty()) {
            throw new IllegalArgumentException("Tambahkan minimal satu perlengkapan.");
        }
        Set<String> kode = new HashSet<>();
        for (DetailPenyewaan d : s.getDetails()) {
            if (!kode.add(d.getPerlengkapan().getKode().toUpperCase())) {
                throw new IllegalArgumentException("Perlengkapan yang sama ditulis dua kali.");
            }
        }
        cekBatasSewa(s);
        cekStok(s);
        dao.simpan(s);
    }

    /** Batas dihitung dari unit yang masih dipegang ditambah unit transaksi baru. */
    private void cekBatasSewa(Penyewaan s) throws SQLException {
        Penyewa p = s.getPenyewa();
        int dipegang = dao.jumlahMasihDisewa(p.getId());
        if (dipegang + s.getTotalItem() > p.getBatasSewa()) {
            throw new IllegalStateException("Melebihi batas sewa. Batas " + p.getBatasSewa()
                    + " item, sedang dipegang " + dipegang + ", diminta " + s.getTotalItem() + ".");
        }
    }

    /** Stok dibaca ulang dari database agar pesan sesuai kondisi terbaru. */
    private void cekStok(Penyewaan s) throws SQLException {
        for (DetailPenyewaan d : s.getDetails()) {
            String kode = d.getPerlengkapan().getKode();
            for (Perlengkapan p : perlengkapanDao.cari(kode)) {
                if (p.getKode().equalsIgnoreCase(kode) && d.getJumlah() > p.getStok()) {
                    throw new IllegalStateException("Stok " + p.getNama() + " tidak cukup (tersisa "
                            + p.getStok() + ").");
                }
            }
        }
    }

    public LocalDate jatuhTempo(Penyewaan s) {
        return s.getTanggal().plusDays(s.getPenyewa().getLamaSewa());
    }

    /** Nol bila dikembalikan sebelum atau tepat pada jatuh tempo. */
    public int hariTerlambat(Penyewaan s, LocalDate tglKembali) {
        return (int) Math.max(0, ChronoUnit.DAYS.between(jatuhTempo(s), tglKembali));
    }

    /** Menghitung denda tiap barang secara polimorfis, lalu menyimpan pengembalian. */
    public void kembalikan(Penyewaan s, LocalDate tglKembali) throws SQLException {
        if (Penyewaan.STATUS_KEMBALI.equals(s.getStatus())) {
            throw new IllegalStateException("Transaksi " + s.getNo() + " sudah dikembalikan.");
        }
        if (tglKembali.isBefore(s.getTanggal())) {
            throw new IllegalArgumentException("Tanggal kembali tidak boleh sebelum tanggal sewa.");
        }
        int hari = hariTerlambat(s, tglKembali);
        for (DetailPenyewaan d : s.getDetails()) {
            d.setTglKembali(tglKembali);
            d.setDenda(d.hitungDenda(hari));
        }
        dao.kembalikan(s);
    }
}
