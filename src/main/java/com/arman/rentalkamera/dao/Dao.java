package com.arman.rentalkamera.dao;

import java.sql.SQLException;
import java.util.List;

/** Kontrak akses data generik; diimplementasikan PenyewaDao (Hari 2) dan PerlengkapanDao (Hari 3). */
public interface Dao<T> {

    void simpan(T objek) throws SQLException;

    void ubah(T objek) throws SQLException;

    void hapus(T objek) throws SQLException;

    List<T> cariSemua() throws SQLException;
}