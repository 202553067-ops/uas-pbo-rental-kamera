package com.arman.rentalkamera.dao;

import com.arman.rentalkamera.model.Petugas;
import com.arman.rentalkamera.util.Keamanan;
import com.arman.rentalkamera.util.Koneksi;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/** Akses tabel petugas untuk proses login. */
public class PetugasDao {

    /** Mengembalikan Petugas bila username dan password cocok, selain itu null. */
    public Petugas login(String username, String password) throws SQLException {
        String sql = "SELECT id_petugas, username, password, nama FROM petugas "
                + "WHERE username = ? AND password = ?";
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, Keamanan.sha256(password));
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    // password pada objek berisi hash, bukan teks asli
                    return new Petugas(rs.getInt("id_petugas"), rs.getString("username"),
                            rs.getString("password"), rs.getString("nama"));
                }
                return null;
            }
        }
    }
}