package com.arman.rentalkamera.view;

import com.arman.rentalkamera.model.Petugas;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.GridBagLayout;

/** Menu utama: header lensa, sidebar navigasi, dan area isi berganti-ganti (CardLayout). */
public class MenuUtama extends JFrame {
    private final CardLayout kartu = new CardLayout();
    private final JPanel isi = new JPanel(kartu);

    public MenuUtama(Petugas petugas) {
        super("SIRentKam - Menu Utama");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1180, 720);
        setMinimumSize(new Dimension(1000, 620));
        setLocationRelativeTo(null);
        getContentPane().setLayout(new BorderLayout());

        getContentPane().add(new PanelLensa("SIRentKam",
                "Sistem Informasi Rental Kamera   |   Petugas: " + petugas.getNama()), BorderLayout.NORTH);
        getContentPane().add(buatSidebar(), BorderLayout.WEST);

        isi.add(new FormPenyewa(), "penyewa");
        isi.add(buatPlaceholder("Data Perlengkapan", "Dikerjakan pada Hari 3"), "perlengkapan");
        isi.add(buatPlaceholder("Transaksi Penyewaan", "Dikerjakan pada Hari 4"), "transaksi");
        isi.add(buatPlaceholder("Laporan", "Dikerjakan pada Hari 5"), "laporan");
        getContentPane().add(isi, BorderLayout.CENTER);
        kartu.show(isi, "penyewa");
    }

    private JPanel buatSidebar() {
        JPanel sisi = new JPanel();
        sisi.setLayout(new BoxLayout(sisi, BoxLayout.Y_AXIS));
        sisi.setBackground(Tema.ARANG);
        sisi.setBorder(BorderFactory.createEmptyBorder(18, 14, 18, 14));
        sisi.setPreferredSize(new Dimension(200, 100));

        sisi.add(tombolMenu("Penyewa", "penyewa"));
        sisi.add(Box.createVerticalStrut(10));
        sisi.add(tombolMenu("Perlengkapan", "perlengkapan"));
        sisi.add(Box.createVerticalStrut(10));
        sisi.add(tombolMenu("Transaksi", "transaksi"));
        sisi.add(Box.createVerticalStrut(10));
        sisi.add(tombolMenu("Laporan", "laporan"));
        sisi.add(Box.createVerticalGlue());

        TombolMerah keluar = new TombolMerah("Keluar", Tema.ABU);
        keluar.setAlignmentX(Component.CENTER_ALIGNMENT);
        keluar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        keluar.addActionListener(e -> {
            if (Tema.konfirmasi(this, "Keluar dari akun petugas ini?")) {
                dispose();
                new LoginForm().setVisible(true);
            }
        });
        sisi.add(keluar);
        return sisi;
    }

    private TombolMerah tombolMenu(String teks, String namaKartu) {
        TombolMerah t = new TombolMerah(teks);
        t.setAlignmentX(Component.CENTER_ALIGNMENT);
        t.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        t.addActionListener(e -> kartu.show(isi, namaKartu));
        return t;
    }

    private JPanel buatPlaceholder(String judul, String keterangan) {
        JPanel p = new JPanel(new GridBagLayout());
        p.add(new JLabel("<html><div style='text-align:center'>"
                + "<span style='font-size:22px;color:#7F0000'><b>" + judul + "</b></span>"
                + "<br><br>" + keterangan + "</div></html>", SwingConstants.CENTER));
        return p;
    }
}