package com.arman.rentalkamera.view;

import com.arman.rentalkamera.model.DetailPenyewaan;
import com.arman.rentalkamera.model.Penyewa;
import com.arman.rentalkamera.model.Penyewaan;
import com.arman.rentalkamera.model.Perlengkapan;
import com.arman.rentalkamera.model.Petugas;
import com.arman.rentalkamera.service.PenyewaService;
import com.arman.rentalkamera.service.PenyewaanService;
import com.arman.rentalkamera.service.PerlengkapanService;

import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Form transaksi master-detail: sewa baru dan pengembalian. Form tidak berisi SQL. */
public class FormTransaksi extends JPanel {
    private final Petugas petugas;
    private final PenyewaanService service = new PenyewaanService();
    private final PenyewaService penyewaService = new PenyewaService();
    private final PerlengkapanService perlengkapanService = new PerlengkapanService();

    // tab sewa baru
    private final JComboBox<Penyewa> cmbPenyewa = new JComboBox<>();
    private final JLabel lblAturan = new JLabel(" ");
    private final JComboBox<Perlengkapan> cmbBarang = new JComboBox<>();
    private final JTextField txtJumlah = new JTextField("1", 4);
    private final Map<String, DetailPenyewaan> keranjang = new LinkedHashMap<>();
    private final DefaultTableModel modelKeranjang = modelBaca("Kode", "Nama", "Jumlah", "Subtotal");
    private final JTable tblKeranjang = new JTable(modelKeranjang);
    private final JLabel lblTotal = new JLabel(" ");

    // tab pengembalian
    private final DefaultTableModel modelSewa =
            modelBaca("No", "Tanggal", "Penyewa", "Jatuh tempo", "Item", "Status", "Denda");
    private final JTable tblSewa = new JTable(modelSewa);
    private final DefaultTableModel modelDetail = modelBaca("Kode", "Nama", "Jumlah", "Tgl kembali", "Denda");
    private final JTable tblDetail = new JTable(modelDetail);
    private final JCheckBox chkSemua = new JCheckBox("Tampilkan yang sudah kembali");
    private final JTextField txtTglKembali = new JTextField(LocalDate.now().toString(), 10);
    private final JLabel lblDenda = new JLabel(" ");
    private List<Penyewaan> dataSewa = new ArrayList<>();

    public FormTransaksi(Petugas petugas) {
        this.petugas = petugas;
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        JTabbedPane tab = new JTabbedPane();
        tab.addTab("Sewa Baru", buatTabSewa());
        tab.addTab("Pengembalian", buatTabKembali());
        add(tab, BorderLayout.CENTER);

        // muat ulang setiap kali halaman dibuka, agar stok dan penyewa selalu terbaru
        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentShown(ComponentEvent e) {
                muatData();
            }
        });
        muatData();
    }

    private static DefaultTableModel modelBaca(String... kolom) {
        return new DefaultTableModel(kolom, 0) {
            @Override
            public boolean isCellEditable(int baris, int k) {
                return false;
            }
        };
    }

    private JPanel buatTabSewa() {
        cmbPenyewa.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> l, Object v, int i, boolean s, boolean f) {
                super.getListCellRendererComponent(l, v, i, s, f);
                if (v instanceof Penyewa p) {
                    setText(p.getNama() + " (" + p.getJenis() + ")");
                }
                return this;
            }
        });
        cmbPenyewa.addActionListener(e -> {
            tampilAturan();
            tampilKeranjang();
        });
        Tema.styleField(txtJumlah);
        Tema.styleTabel(tblKeranjang);
        lblAturan.setForeground(Tema.MERAH_GELAP);
        lblTotal.setFont(Tema.FONT_TEBAL);

        TombolMerah btnTambah = new TombolMerah("Tambah Item");
        btnTambah.addActionListener(e -> tambahItem());
        TombolMerah btnBuang = new TombolMerah("Buang Item", Tema.ABU);
        btnBuang.addActionListener(e -> buangItem());
        TombolMerah btnSimpan = new TombolMerah("Simpan Transaksi", Tema.MERAH_GELAP);
        btnSimpan.addActionListener(e -> simpanSewa());

        JPanel atas = new JPanel(new GridLayout(3, 1));
        atas.add(baris(Tema.label("Penyewa"), cmbPenyewa));
        atas.add(baris(lblAturan));
        atas.add(baris(Tema.label("Perlengkapan"), cmbBarang, Tema.label("Jumlah"), txtJumlah,
                btnTambah, btnBuang));

        JPanel bawah = new JPanel(new BorderLayout());
        bawah.add(lblTotal, BorderLayout.WEST);
        bawah.add(baris(btnSimpan), BorderLayout.EAST);

        JPanel p = new JPanel(new BorderLayout(0, 10));
        p.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        p.add(atas, BorderLayout.NORTH);
        p.add(new JScrollPane(tblKeranjang), BorderLayout.CENTER);
        p.add(bawah, BorderLayout.SOUTH);
        return p;
    }

    private JPanel buatTabKembali() {
        Tema.styleTabel(tblSewa);
        Tema.styleTabel(tblDetail);
        Tema.styleField(txtTglKembali);
        tblSewa.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tblSewa.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                tampilDetail();
            }
        });
        chkSemua.addActionListener(e -> muatTransaksi());
        txtTglKembali.addActionListener(e -> tampilDetail());
        lblDenda.setFont(Tema.FONT_TEBAL);
        lblDenda.setForeground(Tema.MERAH_GELAP);

        TombolMerah btnHitung = new TombolMerah("Hitung Denda", Tema.ARANG);
        btnHitung.addActionListener(e -> tampilDetail());
        TombolMerah btnKembali = new TombolMerah("Proses Pengembalian", Tema.MERAH_GELAP);
        btnKembali.addActionListener(e -> prosesKembali());

        JPanel bawah = new JPanel(new GridLayout(2, 1));
        bawah.add(baris(Tema.label("Tanggal kembali (yyyy-mm-dd)"), txtTglKembali, btnHitung, btnKembali));
        bawah.add(baris(lblDenda));

        JSplitPane belah = new JSplitPane(JSplitPane.VERTICAL_SPLIT,
                new JScrollPane(tblSewa), new JScrollPane(tblDetail));
        belah.setResizeWeight(0.6);

        JPanel p = new JPanel(new BorderLayout(0, 10));
        p.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        p.add(baris(chkSemua), BorderLayout.NORTH);
        p.add(belah, BorderLayout.CENTER);
        p.add(bawah, BorderLayout.SOUTH);
        return p;
    }

    private static JPanel baris(Component... isi) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 2));
        for (Component c : isi) {
            p.add(c);
        }
        return p;
    }

    private void muatData() {
        try {
            keranjang.clear();
            cmbPenyewa.removeAllItems();
            for (Penyewa p : penyewaService.cariSemua()) {
                cmbPenyewa.addItem(p);
            }
            cmbBarang.removeAllItems();
            for (Perlengkapan p : perlengkapanService.cariSemua()) {
                cmbBarang.addItem(p);
            }
            tampilAturan();
            tampilKeranjang();
            muatTransaksi();
        } catch (SQLException ex) {
            Tema.error(this, ex.getMessage());
        }
    }

    private void tampilAturan() {
        Penyewa p = (Penyewa) cmbPenyewa.getSelectedItem();
        if (p == null) {
            lblAturan.setText(" ");
            return;
        }
        try {
            lblAturan.setText("Batas " + p.getBatasSewa() + " item (sedang dipegang "
                    + service.jumlahMasihDisewa(p) + "), lama " + p.getLamaSewa() + " hari, diskon "
                    + Math.round(p.getDiskon() * 100) + "%, jaminan " + p.getJenisJaminan());
        } catch (SQLException ex) {
            Tema.error(this, ex.getMessage());
        }
    }

    private void tambahItem() {
        Perlengkapan barang = (Perlengkapan) cmbBarang.getSelectedItem();
        if (barang == null) {
            return;
        }
        try {
            int jumlah = Integer.parseInt(txtJumlah.getText().trim());
            DetailPenyewaan baru = new DetailPenyewaan(barang, jumlah); // menolak jumlah < 1
            DetailPenyewaan lama = keranjang.get(barang.getKode());
            if (lama != null) {
                baru.setJumlah(lama.getJumlah() + jumlah);
            }
            if (baru.getJumlah() > barang.getStok()) {
                throw new IllegalArgumentException("Stok " + barang.getNama() + " tidak cukup (tersisa "
                        + barang.getStok() + ").");
            }
            keranjang.put(barang.getKode(), baru);
            tampilKeranjang();
        } catch (NumberFormatException ex) {
            Tema.peringatan(this, "Jumlah harus angka bulat.");
        } catch (IllegalArgumentException ex) {
            Tema.peringatan(this, ex.getMessage());
        }
    }

    private void buangItem() {
        int baris = tblKeranjang.getSelectedRow();
        if (baris < 0) {
            Tema.peringatan(this, "Pilih item yang akan dibuang.");
            return;
        }
        keranjang.remove((String) modelKeranjang.getValueAt(baris, 0));
        tampilKeranjang();
    }

    private void tampilKeranjang() {
        modelKeranjang.setRowCount(0);
        Penyewa p = (Penyewa) cmbPenyewa.getSelectedItem();
        if (p == null) {
            lblTotal.setText(" ");
            return;
        }
        double total = 0;
        int item = 0;
        for (DetailPenyewaan d : keranjang.values()) {
            double subtotal = d.hitungSubtotal(p.getLamaSewa(), p.getDiskon());
            total += subtotal;
            item += d.getJumlah();
            modelKeranjang.addRow(new Object[]{d.getPerlengkapan().getKode(),
                    d.getPerlengkapan().getNama(), d.getJumlah(), Tema.rupiah(subtotal)});
        }
        lblTotal.setText("  " + item + " item, total sewa " + Tema.rupiah(total));
    }

    private void simpanSewa() {
        Penyewa p = (Penyewa) cmbPenyewa.getSelectedItem();
        if (p == null) {
            Tema.peringatan(this, "Pilih penyewa terlebih dahulu.");
            return;
        }
        try {
            // nomor "BARU" diganti nomor sebenarnya oleh DAO di dalam transaksi
            Penyewaan s = new Penyewaan("BARU", LocalDate.now(), p, petugas);
            keranjang.values().forEach(s::tambahDetail);
            service.sewa(s);
            Tema.info(this, "Transaksi " + s.getNo() + " tersimpan. Jatuh tempo "
                    + service.jatuhTempo(s) + ".");
            muatData();
        } catch (IllegalArgumentException | IllegalStateException ex) {
            Tema.peringatan(this, ex.getMessage());
        } catch (SQLException ex) {
            Tema.error(this, "Transaksi dibatalkan:\n" + ex.getMessage());
        }
    }

    private void muatTransaksi() {
        try {
            dataSewa = new ArrayList<>(service.cariSemua());
            if (!chkSemua.isSelected()) {
                dataSewa.removeIf(s -> Penyewaan.STATUS_KEMBALI.equals(s.getStatus()));
            }
            modelSewa.setRowCount(0);
            for (Penyewaan s : dataSewa) {
                double denda = 0;
                for (DetailPenyewaan d : s.getDetails()) {
                    denda += d.getDenda();
                }
                modelSewa.addRow(new Object[]{s.getNo(), s.getTanggal(), s.getPenyewa().getNama(),
                        service.jatuhTempo(s), s.getTotalItem(), s.getStatus(), Tema.rupiah(denda)});
            }
            tampilDetail();
        } catch (SQLException ex) {
            Tema.error(this, ex.getMessage());
        }
    }

    private Penyewaan terpilih() {
        int baris = tblSewa.getSelectedRow();
        return baris < 0 || baris >= dataSewa.size() ? null : dataSewa.get(baris);
    }

    private LocalDate tanggalKembali() {
        try {
            return LocalDate.parse(txtTglKembali.getText().trim());
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Tanggal harus berformat yyyy-mm-dd, contoh 2026-12-23.");
        }
    }

    /** Untuk transaksi yang masih disewa, denda yang tampil adalah perkiraan per tanggal kembali. */
    private void tampilDetail() {
        modelDetail.setRowCount(0);
        lblDenda.setText(" ");
        Penyewaan s = terpilih();
        if (s == null) {
            return;
        }
        try {
            boolean disewa = Penyewaan.STATUS_DISEWA.equals(s.getStatus());
            int hari = disewa ? service.hariTerlambat(s, tanggalKembali()) : 0;
            double total = 0;
            for (DetailPenyewaan d : s.getDetails()) {
                double denda = disewa ? d.hitungDenda(hari) : d.getDenda();
                total += denda;
                modelDetail.addRow(new Object[]{d.getPerlengkapan().getKode(), d.getPerlengkapan().getNama(),
                        d.getJumlah(), disewa ? "-" : d.getTglKembali(), Tema.rupiah(denda)});
            }
            lblDenda.setText(disewa
                    ? "Terlambat " + hari + " hari, perkiraan denda " + Tema.rupiah(total)
                    : "Sudah kembali, total denda " + Tema.rupiah(total));
        } catch (IllegalArgumentException ex) {
            Tema.peringatan(this, ex.getMessage());
        }
    }

    private void prosesKembali() {
        Penyewaan s = terpilih();
        if (s == null) {
            Tema.peringatan(this, "Pilih transaksi terlebih dahulu.");
            return;
        }
        try {
            LocalDate tgl = tanggalKembali();
            if (!Tema.konfirmasi(this, "Proses pengembalian " + s.getNo() + " pada " + tgl + "?")) {
                return;
            }
            service.kembalikan(s, tgl);
            double total = 0;
            for (DetailPenyewaan d : s.getDetails()) {
                total += d.getDenda();
            }
            Tema.info(this, "Pengembalian berhasil. Total denda " + Tema.rupiah(total) + ".");
            muatData();
        } catch (IllegalArgumentException | IllegalStateException ex) {
            Tema.peringatan(this, ex.getMessage());
        } catch (SQLException ex) {
            Tema.error(this, "Pengembalian dibatalkan:\n" + ex.getMessage());
        }
    }
}
