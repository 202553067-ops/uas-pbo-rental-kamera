package com.arman.rentalkamera.service;

import com.arman.rentalkamera.dao.PerlengkapanDao;
import com.arman.rentalkamera.model.Perlengkapan;

import java.sql.SQLException;
import java.util.List;

/** Aturan bisnis data perlengkapan; form hanya memanggil class ini. */
public class PerlengkapanService {
    private static final int KODE_FK_MASIH_DIPAKAI = 1451;

    private final PerlengkapanDao dao = new PerlengkapanDao();

    public List<Perlengkapan> cariSemua() throws SQLException {
        return dao.cariSemua();
    }

    public List<Perlengkapan> cari(String kata) throws SQLException {
        return dao.cari(kata);
    }

    public List<Perlengkapan> cari(String kata, String jenis) throws SQLException {
        return dao.cari(kata, jenis);
    }

    /** Menolak kode yang sudah dipakai. */
    public void simpan(Perlengkapan p) throws SQLException {
        if (dao.kodeSudahAda(p.getKode())) {
            throw new IllegalArgumentException("Kode " + p.getKode() + " sudah dipakai.");
        }
        dao.simpan(p);
    }

    public void ubah(Perlengkapan p) throws SQLException {
        dao.ubah(p);
    }

    /** Menolak penghapusan bila perlengkapan sudah pernah disewa (foreign key). */
    public void hapus(Perlengkapan p) throws SQLException {
        try {
            dao.hapus(p);
        } catch (SQLException e) {
            if (e.getErrorCode() == KODE_FK_MASIH_DIPAKAI) {
                throw new IllegalStateException(
                        "Perlengkapan tidak dapat dihapus karena sudah ada di transaksi penyewaan.");
            }
            throw e;
        }
    }
}
