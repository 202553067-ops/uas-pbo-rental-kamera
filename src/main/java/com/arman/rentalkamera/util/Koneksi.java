package com.arman.rentalkamera.util;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/** Satu-satunya tempat membuat koneksi JDBC; konfigurasi dibaca dari db.properties. */
public final class Koneksi {
    private static Properties konfigurasi;

    private Koneksi() {
    }

    /** Membaca db.properties satu kali dari classpath. */
    private static synchronized Properties muat() throws SQLException {
        if (konfigurasi == null) {
            Properties p = new Properties();
            try (InputStream in = Koneksi.class.getClassLoader().getResourceAsStream("db.properties")) {
                if (in == null) {
                    throw new SQLException("File db.properties tidak ditemukan. "
                            + "Salin db.properties.example menjadi db.properties di src/main/resources.");
                }
                p.load(in);
            } catch (IOException e) {
                throw new SQLException("Gagal membaca db.properties: " + e.getMessage(), e);
            }
            konfigurasi = p;
        }
        return konfigurasi;
    }

    /** Membuka koneksi baru; penutupnya adalah pemanggil (try-with-resources). */
    public static Connection getConnection() throws SQLException {
        Properties p = muat();
        try {
            return DriverManager.getConnection(
                    p.getProperty("db.url"),
                    p.getProperty("db.user"),
                    p.getProperty("db.password", ""));
        } catch (SQLException e) {
            throw new SQLException("Tidak dapat terhubung ke database MySQL.\n"
                    + "Pastikan MySQL di XAMPP sudah Start dan database 'rental_kamera' sudah dibuat.\n\n"
                    + "Detail: " + e.getMessage(), e.getSQLState(), e.getErrorCode(), e);
        }
    }
}
