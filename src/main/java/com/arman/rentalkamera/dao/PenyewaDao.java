package com.arman.rentalkamera.dao;

import com.arman.rentalkamera.model.Mahasiswa;
import com.arman.rentalkamera.model.Penyewa;
import com.arman.rentalkamera.model.Umum;
import com.arman.rentalkamera.util.Koneksi;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

/** Akses tabel penyewa. Semua query memakai PreparedStatement. */
public class PenyewaDao implements Dao<Penyewa> {

    private static final String SELECT_DASAR =
            "SELECT id_penyewa, jenis, nama, no_hp, nim, prodi, alamat FROM penyewa";

    @Override
    public void simpan(Penyewa p) throws SQLException {
        String sql = "INSERT INTO penyewa (jenis, nama, no_hp, nim, prodi, alamat) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            isiParameter(ps, p);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    p.setId(rs.getInt(1));
                }
            }
        }
    }

    @Override
    public void ubah(Penyewa p) throws SQLException {
        String sql = "UPDATE penyewa SET jenis = ?, nama = ?, no_hp = ?, nim = ?, prodi = ?, alamat = ? "
                + "WHERE id_penyewa = ?";
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            isiParameter(ps, p);
            ps.setInt(7, p.getId());
            ps.executeUpdate();
        }
    }

    @Override
    public void hapus(Penyewa p) throws SQLException {
        String sql = "DELETE FROM penyewa WHERE id_penyewa = ?";
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, p.getId());
            ps.executeUpdate();
        }
    }

    @Override
    public List<Penyewa> cariSemua() throws SQLException {
        return ambil(SELECT_DASAR + " ORDER BY nama");
    }

    /** Overloading (F1): cari berdasarkan kata kunci pada nama, no HP, atau NIM. */
    public List<Penyewa> cari(String kata) throws SQLException {
        String pola = "%" + kata + "%";
        return ambil(SELECT_DASAR + " WHERE (nama LIKE ? OR no_hp LIKE ? OR nim LIKE ?) ORDER BY nama",
                pola, pola, pola);
    }

    /** Overloading (F1): cari berdasarkan kata kunci dan jenis (MAHASISWA / UMUM). */
    public List<Penyewa> cari(String kata, String jenis) throws SQLException {
        String pola = "%" + kata + "%";
        return ambil(SELECT_DASAR
                + " WHERE (nama LIKE ? OR no_hp LIKE ? OR nim LIKE ?) AND jenis = ? ORDER BY nama",
                pola, pola, pola, jenis);
    }

    /** Apakah no HP sudah dipakai penyewa lain (kecualiId = id yang sedang diubah, 0 untuk data baru). */
    public boolean noHpSudahAda(String noHp, int kecualiId) throws SQLException {
        return hitung("SELECT COUNT(*) FROM penyewa WHERE no_hp = ? AND id_penyewa <> ?", noHp, kecualiId) > 0;
    }

    /** Apakah NIM sudah dipakai penyewa lain. */
    public boolean nimSudahAda(String nim, int kecualiId) throws SQLException {
        return hitung("SELECT COUNT(*) FROM penyewa WHERE nim = ? AND id_penyewa <> ?", nim, kecualiId) > 0;
    }

    private int hitung(String sql, String nilai, int kecualiId) throws SQLException {
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, nilai);
            ps.setInt(2, kecualiId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    private List<Penyewa> ambil(String sql, String... param) throws SQLException {
        List<Penyewa> hasil = new ArrayList<>();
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

    /** Memetakan satu baris tabel menjadi objek Mahasiswa atau Umum (disimpan sebagai Penyewa). */
    private Penyewa petakan(ResultSet rs) throws SQLException {
        int id = rs.getInt("id_penyewa");
        String nama = rs.getString("nama");
        String noHp = rs.getString("no_hp");
        if ("MAHASISWA".equals(rs.getString("jenis"))) {
            return new Mahasiswa(id, nama, noHp, rs.getString("nim"), rs.getString("prodi"));
        }
        return new Umum(id, nama, noHp, rs.getString("alamat"));
    }

    private void isiParameter(PreparedStatement ps, Penyewa p) throws SQLException {
        ps.setString(1, p.getJenis());
        ps.setString(2, p.getNama());
        ps.setString(3, p.getNoHp());
        isiString(ps, 4, p.getNim());
        isiString(ps, 5, p.getProdi());
        isiString(ps, 6, p.getAlamat());
    }

    /** Menyimpan NULL bila nilainya kosong. */
    private void isiString(PreparedStatement ps, int indeks, String nilai) throws SQLException {
        if (nilai == null || nilai.isBlank()) {
            ps.setNull(indeks, Types.VARCHAR);
        } else {
            ps.setString(indeks, nilai);
        }
    }
}