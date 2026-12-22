package com.arman.rentalkamera.view;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JTable;
import javax.swing.UIManager;
import javax.swing.border.Border;
import javax.swing.plaf.ColorUIResource;
import javax.swing.plaf.FontUIResource;
import javax.swing.plaf.metal.DefaultMetalTheme;
import javax.swing.plaf.metal.MetalLookAndFeel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import javax.swing.text.JTextComponent;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;

/** Tema "Shutter Red": warna, font, dan helper tampilan yang dipakai semua form. */
public final class Tema {
    public static final Color MERAH = new Color(0xC62828);
    public static final Color MERAH_GELAP = new Color(0x7F0000);
    public static final Color MERAH_TERANG = new Color(0xEF5350);
    public static final Color ARANG = new Color(0x1B1B1F);
    public static final Color KRIM = new Color(0xFFF6F3);
    public static final Color ABU = new Color(0x6E6E75);
    public static final Color SELEKSI = new Color(0xFFD9D5);

    public static final Font FONT_DASAR = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FONT_TEBAL = new Font("Segoe UI", Font.BOLD, 13);
    public static final Font FONT_JUDUL = new Font("Segoe UI", Font.BOLD, 26);

    private Tema() {
    }

    /** Memasang look and feel Metal dengan palet merah. Panggil sebelum membuat form apa pun. */
    public static void terapkan() {
        try {
            MetalLookAndFeel.setCurrentTheme(new DefaultMetalTheme() {
                private final ColorUIResource p1 = new ColorUIResource(MERAH_GELAP);
                private final ColorUIResource p2 = new ColorUIResource(new Color(0xE57373));
                private final ColorUIResource p3 = new ColorUIResource(new Color(0xFFCDD2));
                private final ColorUIResource s1 = new ColorUIResource(new Color(0x8A6E6B));
                private final ColorUIResource s2 = new ColorUIResource(new Color(0xD7C4C1));
                private final ColorUIResource s3 = new ColorUIResource(KRIM);
                private final FontUIResource font = new FontUIResource(FONT_DASAR);

                @Override public String getName() { return "Shutter Red"; }
                @Override protected ColorUIResource getPrimary1() { return p1; }
                @Override protected ColorUIResource getPrimary2() { return p2; }
                @Override protected ColorUIResource getPrimary3() { return p3; }
                @Override protected ColorUIResource getSecondary1() { return s1; }
                @Override protected ColorUIResource getSecondary2() { return s2; }
                @Override protected ColorUIResource getSecondary3() { return s3; }
                @Override public FontUIResource getControlTextFont() { return font; }
                @Override public FontUIResource getSystemTextFont() { return font; }
                @Override public FontUIResource getUserTextFont() { return font; }
                @Override public FontUIResource getMenuTextFont() { return font; }
                @Override public FontUIResource getWindowTitleFont() { return font; }
                @Override public FontUIResource getSubTextFont() { return font; }
            });
            UIManager.setLookAndFeel(new MetalLookAndFeel());
        } catch (Exception e) {
            // bila gagal, aplikasi tetap jalan dengan tampilan bawaan
        }
        UIManager.put("Panel.background", KRIM);
        UIManager.put("OptionPane.background", KRIM);
    }

    /** Memberi gaya merah pada JTable dan kepalanya. */
    public static void styleTabel(JTable tabel) {
        tabel.setRowHeight(28);
        tabel.setFont(FONT_DASAR);
        tabel.setGridColor(new Color(0xEAD5D1));
        tabel.setShowVerticalLines(false);
        tabel.setSelectionBackground(SELEKSI);
        tabel.setSelectionForeground(ARANG);
        tabel.setFillsViewportHeight(true);

        JTableHeader kepala = tabel.getTableHeader();
        kepala.setReorderingAllowed(false);
        kepala.setPreferredSize(new Dimension(0, 34));
        kepala.setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object nilai, boolean dipilih,
                                                           boolean fokus, int baris, int kolom) {
                super.getTableCellRendererComponent(t, nilai, dipilih, fokus, baris, kolom);
                setOpaque(true);
                setBackground(MERAH_GELAP);
                setForeground(Color.WHITE);
                setFont(FONT_TEBAL);
                setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
                return this;
            }
        });
    }

    /** Memberi gaya pada field teks (termasuk JPasswordField). */
    public static void styleField(JTextComponent field) {
        field.setFont(FONT_DASAR);
        Border garis = BorderFactory.createLineBorder(new Color(0xD7B8B3));
        field.setBorder(BorderFactory.createCompoundBorder(garis, BorderFactory.createEmptyBorder(5, 8, 5, 8)));
    }

    /** Label tebal untuk isian form. */
    public static JLabel label(String teks) {
        JLabel l = new JLabel(teks);
        l.setFont(FONT_TEBAL);
        l.setForeground(ARANG);
        return l;
    }

    /** Format rupiah dengan titik sebagai pemisah ribuan, dipakai semua form. */
    public static String rupiah(double nilai) {
        return com.arman.rentalkamera.util.Laporan.rupiah(nilai);
    }

    public static void info(Component induk, String pesan) {
        JOptionPane.showMessageDialog(induk, pesan, "SIRentKam", JOptionPane.INFORMATION_MESSAGE);
    }

    public static void peringatan(Component induk, String pesan) {
        JOptionPane.showMessageDialog(induk, pesan, "Perhatian", JOptionPane.WARNING_MESSAGE);
    }

    public static void error(Component induk, String pesan) {
        JOptionPane.showMessageDialog(induk, pesan, "Kesalahan", JOptionPane.ERROR_MESSAGE);
    }

    public static boolean konfirmasi(Component induk, String pesan) {
        return JOptionPane.showConfirmDialog(induk, pesan, "Konfirmasi",
                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE) == JOptionPane.YES_OPTION;
    }
}