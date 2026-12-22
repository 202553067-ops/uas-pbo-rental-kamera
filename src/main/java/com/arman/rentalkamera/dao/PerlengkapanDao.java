package com.arman.rentalkamera.dao;

import com.arman.rentalkamera.model.Aksesori;
import com.arman.rentalkamera.model.Kamera;
import com.arman.rentalkamera.model.Perlengkapan;
import com.arman.rentalkamera.util.Koneksi;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** Akses tabel perlengkapan. Implementasi kedua dari Dao<T>. */
public class PerlengkapanDao implements Dao<Perlengkapan> {

    private static final String SELECT_DASAR =
            "SELECT kode, jenis, nama, stok, harga_sewa_per_hari, merek, jenis_aksesori FROM perlengkapan";

    @Override
    public void simpan(Perlengkapan p) throws SQLException {
        String sql = "INSERT INTO perlengkapan (kode, jenis, nama, stok, harga_sewa_per_hari, merek, "
                + "jenis_aksesori) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, p.getKode());
            ps.setString(2, p.getJenis());
            ps.setString(3, p.getNama());
            ps.setInt(4, p.getStok());
            ps.setDouble(5, p.getHargaSewaPerHari());
            ps.setString(6, p.getMerek());          // null untuk aksesori
            ps.setString(7, p.getJenisAksesori());  // null untuk kamera
            ps.executeUpdate();
        }
    }

    @Override
    public void ubah(Perlengkapan p) throws SQLException {
        String sql = "UPDATE perlengkapan SET jenis = ?, nama = ?, stok = ?, harga_sewa_per_hari = ?, "
                + "merek = ?, jenis_aksesori = ? WHERE kode = ?";
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, p.getJenis());
            ps.setString(2, p.getNama());
            ps.setInt(3, p.getStok());
            ps.setDouble(4, p.getHargaSewaPerHari());
            ps.setString(5, p.getMerek());
            ps.setString(6, p.getJenisAksesori());
            ps.setString(7, p.getKode());
            ps.executeUpdate();
        }
    }

    @Override
    public void hapus(Perlengkapan p) throws SQLException {
        String sql = "DELETE FROM perlengkapan WHERE kode = ?";
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, p.getKode());
            ps.executeUpdate();
        }
    }

    @Override
    public List<Perlengkapan> cariSemua() throws SQLException {
        return ambil(SELECT_DASAR + " ORDER BY kode");
    }

    /** Overloading (F1): cari berdasarkan kode atau nama. */
    public List<Perlengkapan> cari(String kata) throws SQLException {
        String pola = "%" + kata + "%";
        return ambil(SELECT_DASAR + " WHERE (kode LIKE ? OR nama LIKE ?) ORDER BY kode", pola, pola);
    }

    /** Overloading (F1): cari berdasarkan kode atau nama, dibatasi jenis (KAMERA / AKSESORI). */
    public List<Perlengkapan> cari(String kata, String jenis) throws SQLException {
        String pola = "%" + kata + "%";
        return ambil(SELECT_DASAR + " WHERE (kode LIKE ? OR nama LIKE ?) AND jenis = ? ORDER BY kode",
                pola, pola, jenis);
    }

    public boolean kodeSudahAda(String kode) throws SQLException {
        String sql = "SELECT COUNT(*) FROM perlengkapan WHERE kode = ?";
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, kode);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    private List<Perlengkapan> ambil(String sql, String... param) throws SQLException {
        List<Perlengkapan> hasil = new ArrayList<>();
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            for (int i = 0; i < param.length; i++) {
                ps.setString(i + 1, param[i]);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    hasil.add(petakan(rs));
                }
            }
        }
        return hasil;
    }

    /** Satu baris tabel menjadi objek Kamera atau Aksesori (disimpan sebagai Perlengkapan). */
    private Perlengkapan petakan(ResultSet rs) throws SQLException {
        String kode = rs.getString("kode");
        String nama = rs.getString("nama");
        int stok = rs.getInt("stok");
        double harga = rs.getDouble("harga_sewa_per_hari");
        if ("KAMERA".equals(rs.getString("jenis"))) {
            return new Kamera(kode, nama, stok, harga, rs.getString("merek"));
        }
        return new Aksesori(kode, nama, stok, harga, rs.getString("jenis_aksesori"));
    }
}
