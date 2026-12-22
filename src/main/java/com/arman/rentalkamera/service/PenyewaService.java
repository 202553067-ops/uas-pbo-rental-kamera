package com.arman.rentalkamera.service;

import com.arman.rentalkamera.dao.PenyewaDao;
import com.arman.rentalkamera.model.Penyewa;

import java.sql.SQLException;
import java.util.List;

/** Aturan bisnis data penyewa; form hanya memanggil class ini. */
public class PenyewaService {
    private static final int KODE_FK_MASIH_DIPAKAI = 1451;

    private final PenyewaDao dao = new PenyewaDao();

    public List<Penyewa> cariSemua() throws SQLException {
        return dao.cariSemua();
    }

    public List<Penyewa> cari(String kata) throws SQLException {
        return dao.cari(kata);
    }

    public List<Penyewa> cari(String kata, String jenis) throws SQLException {
        return dao.cari(kata, jenis);
    }

    public void simpan(Penyewa p) throws SQLException {
        cekDuplikat(p, 0);
        dao.simpan(p);
    }

    public void ubah(Penyewa p) throws SQLException {
        cekDuplikat(p, p.getId());
        dao.ubah(p);
    }

    /** Menolak penghapusan bila penyewa sudah punya transaksi (foreign key). */
    public void hapus(Penyewa p) throws SQLException {
        try {
            dao.hapus(p);
        } catch (SQLException e) {
            if (e.getErrorCode() == KODE_FK_MASIH_DIPAKAI) {
                throw new IllegalStateException(
                        "Penyewa tidak dapat dihapus karena sudah memiliki transaksi penyewaan.");
            }
            throw e;
        }
    }

    private void cekDuplikat(Penyewa p, int kecualiId) throws SQLException {
        if (dao.noHpSudahAda(p.getNoHp(), kecualiId)) {
            throw new IllegalArgumentException("No HP sudah terdaftar pada penyewa lain.");
        }
        if (p.getNim() != null && dao.nimSudahAda(p.getNim(), kecualiId)) {
            throw new IllegalArgumentException("NIM sudah terdaftar pada penyewa lain.");
        }
    }
}