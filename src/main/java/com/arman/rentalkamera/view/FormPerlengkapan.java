package com.arman.rentalkamera.view;

import com.arman.rentalkamera.model.Aksesori;
import com.arman.rentalkamera.model.Kamera;
import com.arman.rentalkamera.model.Perlengkapan;
import com.arman.rentalkamera.service.PerlengkapanService;

import javax.swing.BorderFactory;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** Form master Perlengkapan: tabel, pencarian, dan CRUD. Form tidak berisi SQL. */
public class FormPerlengkapan extends JPanel {
    private static final String[] KOLOM = {"Kode", "Jenis", "Nama", "Stok", "Harga / hari",
            "Merek / Tipe", "Denda / hari", "Asuransi / hari"};

    private final PerlengkapanService service = new PerlengkapanService();
    private List<Perlengkapan> dataTampil = new ArrayList<>();

    private final DefaultTableModel modelTabel = new DefaultTableModel(KOLOM, 0) {
        @Override
        public boolean isCellEditable(int baris, int kolom) {
            return false;
        }
    };
    private final JTable tabel = new JTable(modelTabel);

    private final JTextField txtCari = new JTextField(18);
    private final JComboBox<String> cmbFilter = new JComboBox<>(new String[]{"Semua", "Kamera", "Aksesori"});
    private final JLabel lblJumlah = new JLabel(" ");

    private final JComboBox<String> cmbJenis = new JComboBox<>(new String[]{"Kamera", "Aksesori"});
    private final JTextField txtKode = new JTextField();
    private final JTextField txtNama = new JTextField();
    private final JTextField txtStok = new JTextField();
    private final JTextField txtHarga = new JTextField();
    private final JTextField txtMerek = new JTextField();
    private final JTextField txtTipe = new JTextField();

    public FormPerlengkapan() {
        setLayout(new BorderLayout(0, 12));
        setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        Tema.styleTabel(tabel);
        tabel.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabel.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                isiFormDariBaris();
            }
        });

        for (JTextField f : new JTextField[]{txtCari, txtKode, txtNama, txtStok, txtHarga, txtMerek, txtTipe}) {
            Tema.styleField(f);
        }
        cmbJenis.addActionListener(e -> aturFieldJenis());
        txtCari.addActionListener(e -> cari());

        add(buatPanelCari(), BorderLayout.NORTH);
        JScrollPane gulung = new JScrollPane(tabel);
        gulung.setBorder(BorderFactory.createLineBorder(Tema.MERAH, 2));
        add(gulung, BorderLayout.CENTER);
        add(buatPanelForm(), BorderLayout.SOUTH);

        aturFieldJenis();
        muatSemua();
        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentShown(ComponentEvent e) {
                muatSemua();
            }
        });
    }

    private JPanel buatPanelCari() {
        JPanel kiri = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        kiri.setOpaque(false);
        kiri.add(Tema.label("Cari kode/nama"));
        kiri.add(txtCari);
        kiri.add(cmbFilter);
        TombolMerah btnCari = new TombolMerah("Cari");
        btnCari.addActionListener(e -> cari());
        TombolMerah btnReset = new TombolMerah("Tampilkan Semua", Tema.ARANG);
        btnReset.addActionListener(e -> {
            txtCari.setText("");
            cmbFilter.setSelectedIndex(0);
            muatSemua();
        });
        kiri.add(btnCari);
        kiri.add(btnReset);

        lblJumlah.setFont(Tema.FONT_TEBAL);
        lblJumlah.setForeground(Tema.MERAH_GELAP);

        JPanel p = new JPanel(new BorderLayout());
        p.setOpaque(false);
        p.add(kiri, BorderLayout.WEST);
        p.add(lblJumlah, BorderLayout.EAST);
        return p;
    }

    private JPanel buatPanelForm() {
        JPanel p = new JPanel(new GridBagLayout());
        TitledBorder judul = BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(Tema.MERAH, 2), " Form Perlengkapan ");
        judul.setTitleFont(Tema.FONT_TEBAL);
        judul.setTitleColor(Tema.MERAH_GELAP);
        p.setBorder(BorderFactory.createCompoundBorder(judul, BorderFactory.createEmptyBorder(6, 10, 10, 10)));

        tambah(p, "Jenis", cmbJenis, 0, 0);
        tambah(p, "Kode", txtKode, 0, 2);
        tambah(p, "Nama", txtNama, 1, 0);
        tambah(p, "Stok", txtStok, 1, 2);
        tambah(p, "Harga / hari", txtHarga, 2, 0);
        tambah(p, "Merek (kamera)", txtMerek, 2, 2);
        tambah(p, "Tipe (aksesori)", txtTipe, 3, 0);

        JPanel tombol = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        tombol.setOpaque(false);
        TombolMerah btnSimpan = new TombolMerah("Simpan");
        TombolMerah btnUbah = new TombolMerah("Ubah", Tema.ARANG);
        TombolMerah btnHapus = new TombolMerah("Hapus", Tema.MERAH_GELAP);
        TombolMerah btnBersih = new TombolMerah("Bersihkan", Tema.ABU);
        btnSimpan.addActionListener(e -> simpan());
        btnUbah.addActionListener(e -> ubah());
        btnHapus.addActionListener(e -> hapus());
        btnBersih.addActionListener(e -> bersihkan());
        tombol.add(btnSimpan);
        tombol.add(btnUbah);
        tombol.add(btnHapus);
        tombol.add(btnBersih);

        GridBagConstraints gc = new GridBagConstraints();
        gc.gridx = 0;
        gc.gridy = 4;
        gc.gridwidth = 4;
        gc.fill = GridBagConstraints.HORIZONTAL;
        gc.insets = new Insets(10, 0, 0, 0);
        p.add(tombol, gc);
        return p;
    }

    private void tambah(JPanel p, String label, JComponent komponen, int baris, int kolom) {
        GridBagConstraints gl = new GridBagConstraints();
        gl.gridx = kolom;
        gl.gridy = baris;
        gl.anchor = GridBagConstraints.WEST;
        gl.insets = new Insets(4, 4, 4, 8);
        p.add(Tema.label(label), gl);

        GridBagConstraints gf = new GridBagConstraints();
        gf.gridx = kolom + 1;
        gf.gridy = baris;
        gf.weightx = 1;
        gf.fill = GridBagConstraints.HORIZONTAL;
        gf.insets = new Insets(4, 0, 4, 16);
        p.add(komponen, gf);
    }

    /** Merek hanya untuk kamera, tipe hanya untuk aksesori. */
    private void aturFieldJenis() {
        boolean kamera = "Kamera".equals(cmbJenis.getSelectedItem());
        txtMerek.setEnabled(kamera);
        txtTipe.setEnabled(!kamera);
        if (kamera) {
            txtTipe.setText("");
        } else {
            txtMerek.setText("");
        }
    }

    private void muatSemua() {
        try {
            isiTabel(service.cariSemua());
        } catch (SQLException ex) {
            Tema.error(this, ex.getMessage());
        }
    }

    private void cari() {
        String kata = txtCari.getText().trim();
        String filter = (String) cmbFilter.getSelectedItem();
        try {
            List<Perlengkapan> hasil = "Semua".equals(filter)
                    ? service.cari(kata)
                    : service.cari(kata, filter.toUpperCase());
            isiTabel(hasil);
            if (hasil.isEmpty()) {
                Tema.info(this, "Tidak ada perlengkapan yang cocok dengan pencarian.");
            }
        } catch (SQLException ex) {
            Tema.error(this, ex.getMessage());
        }
    }

    /** Denda dan asuransi diambil lewat method polimorfis, tanpa memeriksa jenis. */
    private void isiTabel(List<Perlengkapan> data) {
        dataTampil = data;
        modelTabel.setRowCount(0);
        for (Perlengkapan p : data) {
            modelTabel.addRow(new Object[]{
                    p.getKode(),
                    p.getJenis(),
                    p.getNama(),
                    p.getStok(),
                    Tema.rupiah(p.getHargaSewaPerHari()),
                    p.getInfoKhusus(),
                    Tema.rupiah(p.hitungDenda(1, 1)),
                    Tema.rupiah(p.getBiayaAsuransiPerHari())
            });
        }
        lblJumlah.setText(data.size() + " perlengkapan");
    }

    private void isiFormDariBaris() {
        Perlengkapan p = terpilih();
        if (p == null) {
            txtKode.setEditable(true);
            return;
        }
        String jenis = p.getJenis();
        cmbJenis.setSelectedItem(jenis.charAt(0) + jenis.substring(1).toLowerCase());
        txtKode.setText(p.getKode());
        txtKode.setEditable(false); // kode adalah primary key
        txtNama.setText(p.getNama());
        txtStok.setText(String.valueOf(p.getStok()));
        txtHarga.setText(String.valueOf((long) p.getHargaSewaPerHari()));
        txtMerek.setText(p.getMerek() == null ? "" : p.getMerek());
        txtTipe.setText(p.getJenisAksesori() == null ? "" : p.getJenisAksesori());
    }

    private Perlengkapan terpilih() {
        int baris = tabel.getSelectedRow();
        if (baris < 0 || baris >= dataTampil.size()) {
            return null;
        }
        return dataTampil.get(baris);
    }

    /** Teks harus bilangan bulat; "150.000" atau "abc" ditolak. */
    private static int angka(String teks, String namaField) {
        try {
            return Integer.parseInt(teks.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(namaField + " harus angka bulat tanpa titik atau koma.");
        }
    }

    /** Membuat objek model dari isian form; validasi nilai dilakukan setter. */
    private Perlengkapan buatDariForm() {
        String kode = txtKode.getText();
        String nama = txtNama.getText();
        int stok = angka(txtStok.getText(), "Stok");
        int harga = angka(txtHarga.getText(), "Harga sewa");
        if ("Kamera".equals(cmbJenis.getSelectedItem())) {
            return new Kamera(kode, nama, stok, harga, txtMerek.getText());
        }
        return new Aksesori(kode, nama, stok, harga, txtTipe.getText());
    }

    private void simpan() {
        try {
            service.simpan(buatDariForm());
            Tema.info(this, "Data perlengkapan berhasil disimpan.");
            bersihkan();
            muatSemua();
        } catch (IllegalArgumentException | IllegalStateException ex) {
            Tema.peringatan(this, ex.getMessage());
        } catch (SQLException ex) {
            Tema.error(this, "Kesalahan database:\n" + ex.getMessage());
        }
    }

    private void ubah() {
        if (terpilih() == null) {
            Tema.peringatan(this, "Pilih data pada tabel terlebih dahulu.");
            return;
        }
        try {
            service.ubah(buatDariForm());
            Tema.info(this, "Data perlengkapan berhasil diubah.");
            bersihkan();
            muatSemua();
        } catch (IllegalArgumentException | IllegalStateException ex) {
            Tema.peringatan(this, ex.getMessage());
        } catch (SQLException ex) {
            Tema.error(this, "Kesalahan database:\n" + ex.getMessage());
        }
    }

    private void hapus() {
        Perlengkapan dipilih = terpilih();
        if (dipilih == null) {
            Tema.peringatan(this, "Pilih data pada tabel terlebih dahulu.");
            return;
        }
        if (!Tema.konfirmasi(this, "Hapus perlengkapan \"" + dipilih.getNama() + "\"?")) {
            return;
        }
        try {
            service.hapus(dipilih);
            Tema.info(this, "Data perlengkapan berhasil dihapus.");
            bersihkan();
            muatSemua();
        } catch (IllegalStateException ex) {
            Tema.peringatan(this, ex.getMessage());
        } catch (SQLException ex) {
            Tema.error(this, "Kesalahan database:\n" + ex.getMessage());
        }
    }

    private void bersihkan() {
        tabel.clearSelection();
        cmbJenis.setSelectedIndex(0);
        txtKode.setText("");
        txtKode.setEditable(true);
        txtNama.setText("");
        txtStok.setText("");
        txtHarga.setText("");
        txtMerek.setText("");
        txtTipe.setText("");
        aturFieldJenis();
        txtKode.requestFocus();
    }
}
