package com.arman.rentalkamera.view;

import com.arman.rentalkamera.model.Penyewaan;
import com.arman.rentalkamera.service.LaporanService;
import com.arman.rentalkamera.service.PenyewaanService;
import com.arman.rentalkamera.util.Laporan;
import com.arman.rentalkamera.util.PdfLaporan;

import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Desktop;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.io.File;
import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

/** Laporan L1 dan L2: preview di layar, lalu ekspor ke PDF untuk dicetak. */
public class FormLaporan extends JPanel {
    private final PenyewaanService penyewaanService = new PenyewaanService();
    private final LaporanService laporanService = new LaporanService();

    private final JComboBox<Penyewaan> cmbNo = new JComboBox<>();
    private final JTextField txtAwal = new JTextField(LocalDate.now().withDayOfMonth(1).toString(), 10);
    private final JTextField txtAkhir = new JTextField(LocalDate.now().toString(), 10);

    private final JLabel lblKeterangan = new JLabel(" ");
    private final DefaultTableModel modelTabel = new DefaultTableModel() {
        @Override
        public boolean isCellEditable(int baris, int kolom) {
            return false;
        }
    };
    private final JTable tabel = new JTable(modelTabel);
    private final JLabel lblRingkasan = new JLabel(" ");
    private Laporan tampil;

    public FormLaporan() {
        setLayout(new BorderLayout(0, 10));
        setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        cmbNo.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> l, Object v, int i, boolean s, boolean f) {
                super.getListCellRendererComponent(l, v, i, s, f);
                if (v instanceof Penyewaan p) {
                    setText(p.getNo() + " - " + p.getPenyewa().getNama() + " (" + p.getTanggal() + ")");
                }
                return this;
            }
        });
        Tema.styleTabel(tabel);
        Tema.styleField(txtAwal);
        Tema.styleField(txtAkhir);

        TombolMerah btnBukti = new TombolMerah("Tampilkan Bukti");
        btnBukti.addActionListener(e -> tampilBukti());
        TombolMerah btnRekap = new TombolMerah("Tampilkan Rekap");
        btnRekap.addActionListener(e -> tampilRekap());
        TombolMerah btnPdf = new TombolMerah("Ekspor PDF", Tema.MERAH_GELAP);
        btnPdf.addActionListener(e -> ekspor());

        JPanel atas = new JPanel(new GridLayout(2, 1, 0, 6));
        atas.add(baris(Tema.label("L1  No. transaksi"), cmbNo, btnBukti));
        atas.add(baris(Tema.label("L2  Periode"), txtAwal, Tema.label("s.d."), txtAkhir, btnRekap));

        JPanel tengah = new JPanel(new BorderLayout(0, 6));
        tengah.add(lblKeterangan, BorderLayout.NORTH);
        tengah.add(new JScrollPane(tabel), BorderLayout.CENTER);
        lblRingkasan.setFont(Tema.FONT_TEBAL);
        tengah.add(lblRingkasan, BorderLayout.SOUTH);

        add(atas, BorderLayout.NORTH);
        add(tengah, BorderLayout.CENTER);
        add(baris(btnPdf), BorderLayout.SOUTH);

        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentShown(ComponentEvent e) {
                muatNomor();
            }
        });
        muatNomor();
    }

    private static JPanel baris(Component... isi) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        for (Component c : isi) {
            p.add(c);
        }
        return p;
    }

    /** Memuat daftar transaksi dan mengosongkan preview agar tidak menampilkan data lama. */
    private void muatNomor() {
        try {
            cmbNo.removeAllItems();
            for (Penyewaan s : penyewaanService.cariSemua()) {
                cmbNo.addItem(s);
            }
            tampil = null;
            modelTabel.setDataVector(new Object[0][0], new Object[0]);
            lblKeterangan.setText("Pilih laporan yang akan ditampilkan.");
            lblRingkasan.setText(" ");
        } catch (SQLException ex) {
            Tema.error(this, ex.getMessage());
        }
    }

    private void tampilBukti() {
        Penyewaan s = (Penyewaan) cmbNo.getSelectedItem();
        if (s == null) {
            Tema.peringatan(this, "Belum ada transaksi.");
            return;
        }
        preview(laporanService.bukti(s));
    }

    private void tampilRekap() {
        try {
            LocalDate awal = LocalDate.parse(txtAwal.getText().trim());
            LocalDate akhir = LocalDate.parse(txtAkhir.getText().trim());
            preview(laporanService.rekap(awal, akhir));
            if (tampil.baris().isEmpty()) {
                Tema.info(this, "Tidak ada transaksi pada periode tersebut.");
            }
        } catch (DateTimeParseException ex) {
            Tema.peringatan(this, "Tanggal harus berformat yyyy-mm-dd, contoh 2026-12-23.");
        } catch (IllegalArgumentException ex) {
            Tema.peringatan(this, ex.getMessage());
        } catch (SQLException ex) {
            Tema.error(this, "Kesalahan database:\n" + ex.getMessage());
        }
    }

    private void preview(Laporan laporan) {
        tampil = laporan;
        modelTabel.setDataVector(laporan.baris().toArray(new String[0][]), laporan.kolom());
        lblKeterangan.setText("<html><b style='font-size:13px'>" + laporan.judul() + "</b><br>"
                + String.join("<br>", laporan.keterangan()) + "</html>");
        lblRingkasan.setText(String.join("     ", laporan.ringkasan()));
    }

    private void ekspor() {
        if (tampil == null) {
            Tema.peringatan(this, "Tampilkan laporan terlebih dahulu.");
            return;
        }
        JFileChooser pilih = new JFileChooser();
        pilih.setFileFilter(new FileNameExtensionFilter("Dokumen PDF", "pdf"));
        pilih.setSelectedFile(new File(tampil.judul().replace(' ', '_') + ".pdf"));
        if (pilih.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        File file = pilih.getSelectedFile();
        if (!file.getName().toLowerCase().endsWith(".pdf")) {
            file = new File(file.getPath() + ".pdf");
        }
        if (file.exists() && !Tema.konfirmasi(this, "File " + file.getName() + " sudah ada. Timpa?")) {
            return;
        }
        try {
            PdfLaporan.tulis(tampil, file);
        } catch (IOException ex) {
            Tema.error(this, "PDF tidak dapat disimpan (mungkin sedang dibuka).\n" + ex.getMessage());
            return;
        }
        if (Tema.konfirmasi(this, "PDF tersimpan. Buka sekarang untuk dicetak?")) {
            try {
                Desktop.getDesktop().open(file);
            } catch (IOException | UnsupportedOperationException ex) {
                Tema.peringatan(this, "Buka file secara manual: " + file.getAbsolutePath());
            }
        }
    }
}
