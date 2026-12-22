package com.arman.rentalkamera.dao;

import com.arman.rentalkamera.model.DetailPenyewaan;
import com.arman.rentalkamera.model.Penyewa;
import com.arman.rentalkamera.model.Penyewaan;
import com.arman.rentalkamera.model.Perlengkapan;
import com.arman.rentalkamera.model.Petugas;
import com.arman.rentalkamera.util.Koneksi;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Akses tabel penyewaan (header) dan detail_penyewaan. Setiap perubahan memakai satu transaksi JDBC. */
public class PenyewaanDao {

    /** Menyimpan header, semua detail, dan mengurangi stok. Semua berhasil atau semua dibatalkan. */
    public void simpan(Penyewaan s) throws SQLException {
        try (Connection c = Koneksi.getConnection()) {
            c.setAutoCommit(false);
            try {
                s.setNo(nomorBaru(c));
                simpanHeader(c, s);
                for (DetailPenyewaan d : s.getDetails()) {
                    kurangiStok(c, d);
                    simpanDetail(c, s.getNo(), d);
                }
                c.commit();
            } catch (SQLException | RuntimeException e) {
                c.rollback();
                throw e;
            }
        }
    }

    /** Menandai transaksi kembali, mencatat denda tiap detail, dan mengembalikan stok. */
    public void kembalikan(Penyewaan s) throws SQLException {
        try (Connection c = Koneksi.getConnection()) {
            c.setAutoCommit(false);
            try {
                tandaiKembali(c, s.getNo());
                for (DetailPenyewaan d : s.getDetails()) {
                    catatKembali(c, s.getNo(), d);
                    tambahStok(c, d);
                }
                c.commit();
            } catch (SQLException | RuntimeException e) {
                c.rollback();
                throw e;
            }
        }
    }

    /** Jumlah unit yang masih dipegang seorang penyewa (belum dikembalikan). */
    public int jumlahMasihDisewa(int idPenyewa) throws SQLException {
        String sql = "SELECT COALESCE(SUM(d.jumlah), 0) FROM penyewaan s "
                + "JOIN detail_penyewaan d ON d.no_penyewaan = s.no_penyewaan "
                + "WHERE s.id_penyewa = ? AND s.status = 'DISEWA'";
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, idPenyewa);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    /** Semua transaksi beserta detailnya, terbaru di atas. */
    public List<Penyewaan> cariSemua() throws SQLException {
        Map<Integer, Penyewa> penyewa = new LinkedHashMap<>();
        for (Penyewa p : new PenyewaDao().cariSemua()) {
            penyewa.put(p.getId(), p);
        }
        Map<String, Perlengkapan> barang = new LinkedHashMap<>();
        for (Perlengkapan p : new PerlengkapanDao().cariSemua()) {
            barang.put(p.getKode(), p);
        }

        String sql = "SELECT s.no_penyewaan, s.tanggal, s.status, s.id_penyewa, "
                + "pt.id_petugas, pt.username, pt.password, pt.nama, "
                + "d.kode_perlengkapan, d.jumlah, d.tgl_kembali, d.denda "
                + "FROM penyewaan s "
                + "JOIN petugas pt ON pt.id_petugas = s.id_petugas "
                + "JOIN detail_penyewaan d ON d.no_penyewaan = s.no_penyewaan "
                + "ORDER BY s.no_penyewaan DESC, d.id_detail";
        Map<String, Penyewaan> hasil = new LinkedHashMap<>();
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                String no = rs.getString("no_penyewaan");
                Penyewaan s = hasil.get(no);
                if (s == null) {
                    Petugas petugas = new Petugas(rs.getInt("id_petugas"), rs.getString("username"),
                            rs.getString("password"), rs.getString("nama"));
                    s = new Penyewaan(no, rs.getDate("tanggal").toLocalDate(),
                            penyewa.get(rs.getInt("id_penyewa")), petugas);
                    s.setStatus(rs.getString("status"));
                    hasil.put(no, s);
                }
                DetailPenyewaan d = new DetailPenyewaan(barang.get(rs.getString("kode_perlengkapan")),
                        rs.getInt("jumlah"));
                Date kembali = rs.getDate("tgl_kembali");
                d.setTglKembali(kembali == null ? null : kembali.toLocalDate());
                d.setDenda(rs.getDouble("denda"));
                s.tambahDetail(d);
            }
        }
        return new ArrayList<>(hasil.values());
    }

    /** Nomor berikutnya berbentuk PNY-001, PNY-002, dan seterusnya. */
    private String nomorBaru(Connection c) throws SQLException {
        String sql = "SELECT COALESCE(MAX(CAST(SUBSTRING(no_penyewaan, 5) AS UNSIGNED)), 0) + 1 FROM penyewaan";
        try (PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            rs.next();
            return String.format("PNY-%03d", rs.getInt(1));
        }
    }

    private void simpanHeader(Connection c, Penyewaan s) throws SQLException {
        String sql = "INSERT INTO penyewaan (no_penyewaan, tanggal, id_penyewa, id_petugas, status) "
                + "VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, s.getNo());
            ps.setDate(2, Date.valueOf(s.getTanggal()));
            ps.setInt(3, s.getPenyewa().getId());
            ps.setInt(4, s.getPetugas().getId());
            ps.setString(5, s.getStatus());
            ps.executeUpdate();
        }
    }

    private void simpanDetail(Connection c, String no, DetailPenyewaan d) throws SQLException {
        String sql = "INSERT INTO detail_penyewaan (no_penyewaan, kode_perlengkapan, jumlah) VALUES (?, ?, ?)";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, no);
            ps.setString(2, d.getPerlengkapan().getKode());
            ps.setInt(3, d.getJumlah());
            ps.executeUpdate();
        }
    }

    /** Syarat stok >= jumlah diperiksa di dalam UPDATE, sehingga stok tidak bisa menjadi negatif. */
    private void kurangiStok(Connection c, DetailPenyewaan d) throws SQLException {
        String sql = "UPDATE perlengkapan SET stok = stok - ? WHERE kode = ? AND stok >= ?";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, d.getJumlah());
            ps.setString(2, d.getPerlengkapan().getKode());
            ps.setInt(3, d.getJumlah());
            if (ps.executeUpdate() == 0) {
                throw new IllegalStateException("Stok " + d.getPerlengkapan().getNama() + " tidak cukup.");
            }
        }
    }

    private void tambahStok(Connection c, DetailPenyewaan d) throws SQLException {
        String sql = "UPDATE perlengkapan SET stok = stok + ? WHERE kode = ?";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, d.getJumlah());
            ps.setString(2, d.getPerlengkapan().getKode());
            ps.executeUpdate();
        }
    }

    /** Hanya transaksi berstatus DISEWA yang bisa dikembalikan, jadi stok tidak bertambah dua kali. */
    private void tandaiKembali(Connection c, String no) throws SQLException {
        String sql = "UPDATE penyewaan SET status = 'KEMBALI' WHERE no_penyewaan = ? AND status = 'DISEWA'";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, no);
            if (ps.executeUpdate() == 0) {
                throw new IllegalStateException("Transaksi " + no + " sudah dikembalikan.");
            }
        }
    }

    private void catatKembali(Connection c, String no, DetailPenyewaan d) throws SQLException {
        String sql = "UPDATE detail_penyewaan SET tgl_kembali = ?, denda = ? "
                + "WHERE no_penyewaan = ? AND kode_perlengkapan = ?";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(d.getTglKembali()));
            ps.setDouble(2, d.getDenda());
            ps.setString(3, no);
            ps.setString(4, d.getPerlengkapan().getKode());
            ps.executeUpdate();
        }
    }
}
