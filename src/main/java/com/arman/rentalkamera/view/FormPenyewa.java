package com.arman.rentalkamera.view;

import com.arman.rentalkamera.model.Mahasiswa;
import com.arman.rentalkamera.model.Penyewa;
import com.arman.rentalkamera.model.Umum;
import com.arman.rentalkamera.service.PenyewaService;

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

/** Form master Penyewa: tabel, pencarian, dan CRUD. Form tidak berisi SQL. */
public class FormPenyewa extends JPanel {
    private static final String[] KOLOM = {"ID", "Jenis", "Nama", "No HP", "NIM / Alamat",
            "Batas Sewa", "Lama Sewa", "Diskon", "Jaminan"};

    private final PenyewaService service = new PenyewaService();
    private List<Penyewa> dataTampil = new ArrayList<>();

    private final DefaultTableModel modelTabel = new DefaultTableModel(KOLOM, 0) {
        @Override
        public boolean isCellEditable(int baris, int kolom) {
            return false;
        }
    };
    private final JTable tabel = new JTable(modelTabel);

    private final JTextField txtCari = new JTextField(18);
    private final JComboBox<String> cmbFilter = new JComboBox<>(new String[]{"Semua", "Mahasiswa", "Umum"});
    private final JLabel lblJumlah = new JLabel(" ");

    private final JComboBox<String> cmbJenis = new JComboBox<>(new String[]{"Mahasiswa", "Umum"});
    private final JTextField txtNama = new JTextField();
    private final JTextField txtNoHp = new JTextField();
    private final JTextField txtNim = new JTextField();
    private final JTextField txtProdi = new JTextField();
    private final JTextField txtAlamat = new JTextField();

    public FormPenyewa() {
        setLayout(new BorderLayout(0, 12));
        setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        Tema.styleTabel(tabel);
        tabel.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabel.getColumnModel().getColumn(0).setMaxWidth(50);
        tabel.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                isiFormDariBaris();
            }
        });

        for (JTextField f : new JTextField[]{txtCari, txtNama, txtNoHp, txtNim, txtProdi, txtAlamat}) {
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
        kiri.add(Tema.label("Cari"));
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
                BorderFactory.createLineBorder(Tema.MERAH, 2), " Form Penyewa ");
        judul.setTitleFont(Tema.FONT_TEBAL);
        judul.setTitleColor(Tema.MERAH_GELAP);
        p.setBorder(BorderFactory.createCompoundBorder(judul, BorderFactory.createEmptyBorder(6, 10, 10, 10)));

        tambah(p, "Jenis", cmbJenis, 0, 0);
        tambah(p, "Nama", txtNama, 0, 2);
        tambah(p, "No HP", txtNoHp, 1, 0);
        tambah(p, "NIM", txtNim, 1, 2);
        tambah(p, "Prodi", txtProdi, 2, 0);
        tambah(p, "Alamat", txtAlamat, 2, 2);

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
        gc.gridy = 3;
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

    /** Hanya field yang relevan dengan jenis penyewa yang aktif. */
    private void aturFieldJenis() {
        boolean mahasiswa = "Mahasiswa".equals(cmbJenis.getSelectedItem());
        txtNim.setEnabled(mahasiswa);
        txtProdi.setEnabled(mahasiswa);
        txtAlamat.setEnabled(!mahasiswa);
        if (mahasiswa) {
            txtAlamat.setText("");
        } else {
            txtNim.setText("");
            txtProdi.setText("");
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
            List<Penyewa> hasil = "Semua".equals(filter)
                    ? service.cari(kata)
                    : service.cari(kata, filter.toUpperCase());
            isiTabel(hasil);
            if (hasil.isEmpty()) {
                Tema.info(this, "Tidak ada penyewa yang cocok dengan pencarian.");
            }
        } catch (SQLException ex) {
            Tema.error(this, ex.getMessage());
        }
    }

    /** Aturan batas, lama, diskon, dan jaminan diambil lewat method polimorfis tiap penyewa. */
    private void isiTabel(List<Penyewa> data) {
        dataTampil = data;
        modelTabel.setRowCount(0);
        for (Penyewa p : data) {
            modelTabel.addRow(new Object[]{
                    p.getId(),
                    p.getJenis(),
                    p.getNama(),
                    p.getNoHp(),
                    p.getInfoKhusus(),
                    p.getBatasSewa() + " item",
                    p.getLamaSewa() + " hari",
                    Math.round(p.getDiskon() * 100) + "%",
                    p.getJenisJaminan()
            });
        }
        lblJumlah.setText(data.size() + " penyewa");
    }

    private void isiFormDariBaris() {
        int baris = tabel.getSelectedRow();
        if (baris < 0 || baris >= dataTampil.size()) {
            return;
        }
        Penyewa p = dataTampil.get(baris);
        String jenis = p.getJenis();
        cmbJenis.setSelectedItem(jenis.charAt(0) + jenis.substring(1).toLowerCase());
        txtNama.setText(p.getNama());
        txtNoHp.setText(p.getNoHp());
        txtNim.setText(kosongBilaNull(p.getNim()));
        txtProdi.setText(kosongBilaNull(p.getProdi()));
        txtAlamat.setText(kosongBilaNull(p.getAlamat()));
    }

    private static String kosongBilaNull(String s) {
        return s == null ? "" : s;
    }

    /** Membuat objek model dari isian form; validasi dilakukan oleh setter di class model. */
    private Penyewa buatDariForm(int id) {
        String nama = txtNama.getText();
        String noHp = txtNoHp.getText();
        if ("Mahasiswa".equals(cmbJenis.getSelectedItem())) {
            return new Mahasiswa(id, nama, noHp, txtNim.getText(), txtProdi.getText());
        }
        return new Umum(id, nama, noHp, txtAlamat.getText());
    }

    private Penyewa terpilih() {
        int baris = tabel.getSelectedRow();
        if (baris < 0 || baris >= dataTampil.size()) {
            return null;
        }
        return dataTampil.get(baris);
    }

    private void simpan() {
        try {
            service.simpan(buatDariForm(0));
            Tema.info(this, "Data penyewa berhasil disimpan.");
            bersihkan();
            muatSemua();
        } catch (IllegalArgumentException | IllegalStateException ex) {
            Tema.peringatan(this, ex.getMessage());
        } catch (SQLException ex) {
            Tema.error(this, "Kesalahan database:\n" + ex.getMessage());
        }
    }

    private void ubah() {
        Penyewa dipilih = terpilih();
        if (dipilih == null) {
            Tema.peringatan(this, "Pilih data pada tabel terlebih dahulu.");
            return;
        }
        try {
            service.ubah(buatDariForm(dipilih.getId()));
            Tema.info(this, "Data penyewa berhasil diubah.");
            bersihkan();
            muatSemua();
        } catch (IllegalArgumentException | IllegalStateException ex) {
            Tema.peringatan(this, ex.getMessage());
        } catch (SQLException ex) {
            Tema.error(this, "Kesalahan database:\n" + ex.getMessage());
        }
    }

    private void hapus() {
        Penyewa dipilih = terpilih();
        if (dipilih == null) {
            Tema.peringatan(this, "Pilih data pada tabel terlebih dahulu.");
            return;
        }
        if (!Tema.konfirmasi(this, "Hapus penyewa \"" + dipilih.getNama() + "\"?")) {
            return;
        }
        try {
            service.hapus(dipilih);
            Tema.info(this, "Data penyewa berhasil dihapus.");
            bersihkan();
            muatSemua();
        } catch (IllegalArgumentException | IllegalStateException ex) {
            Tema.peringatan(this, ex.getMessage());
        } catch (SQLException ex) {
            Tema.error(this, "Kesalahan database:\n" + ex.getMessage());
        }
    }

    private void bersihkan() {
        tabel.clearSelection();
        cmbJenis.setSelectedIndex(0);
        txtNama.setText("");
        txtNoHp.setText("");
        txtNim.setText("");
        txtProdi.setText("");
        txtAlamat.setText("");
        aturFieldJenis();
        txtNama.requestFocus();
    }
}