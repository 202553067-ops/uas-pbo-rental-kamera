package com.arman.rentalkamera.dao;

import com.arman.rentalkamera.util.Koneksi;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** Query laporan rekap. */
public class LaporanDao {

    /** Satu baris rekap: seorang penyewa dalam periode yang dipilih. */
    public record Rekap(String nama, String jenis, int transaksi, int unit, double denda) {
    }

    /**
     * JOIN 3 tabel dengan agregasi per penyewa. COUNT(DISTINCT ...) dipakai karena satu transaksi
     * muncul sebanyak jumlah detailnya setelah di-JOIN.
     */
    public List<Rekap> rekapPerPenyewa(LocalDate awal, LocalDate akhir) throws SQLException {
        String sql = "SELECT p.nama, p.jenis, "
                + "COUNT(DISTINCT s.no_penyewaan) AS transaksi, "
                + "SUM(d.jumlah) AS unit, "
                + "SUM(d.denda) AS denda "
                + "FROM penyewaan s "
                + "JOIN penyewa p ON p.id_penyewa = s.id_penyewa "
                + "JOIN detail_penyewaan d ON d.no_penyewaan = s.no_penyewaan "
                + "WHERE s.tanggal BETWEEN ? AND ? "
                + "GROUP BY p.id_penyewa, p.nama, p.jenis "
                + "ORDER BY unit DESC, p.nama";
        List<Rekap> hasil = new ArrayList<>();
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(awal));
            ps.setDate(2, Date.valueOf(akhir));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    hasil.add(new Rekap(rs.getString("nama"), rs.getString("jenis"),
                            rs.getInt("transaksi"), rs.getInt("unit"), rs.getDouble("denda")));
                }
            }
        }
        return hasil;
    }
}
