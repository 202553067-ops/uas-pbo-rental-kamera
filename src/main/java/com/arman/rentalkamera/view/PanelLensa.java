package com.arman.rentalkamera.view;

import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

/** Header bertema kamera: gradasi arang ke merah, lubang bingkai film, dan lensa. */
public class PanelLensa extends JPanel {
    private final String judul;
    private final String subjudul;

    public PanelLensa(String judul, String subjudul) {
        this.judul = judul;
        this.subjudul = subjudul;
        setPreferredSize(new Dimension(100, 88));
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        int w = getWidth();
        int h = getHeight();

        g2.setPaint(new GradientPaint(0, 0, Tema.ARANG, w, 0, Tema.MERAH_GELAP));
        g2.fillRect(0, 0, w, h);

        // lubang bingkai film di tepi atas dan bawah
        g2.setColor(new Color(255, 255, 255, 40));
        for (int x = 14; x < w - 150; x += 26) {
            g2.fillRoundRect(x, 6, 14, 8, 3, 3);
            g2.fillRoundRect(x, h - 14, 14, 8, 3, 3);
        }

        int r = Math.min(h / 2 - 8, 38);
        gambarLensa(g2, w - r - 28, h / 2, r);

        g2.setColor(Color.WHITE);
        g2.setFont(Tema.FONT_JUDUL);
        g2.drawString(judul, 28, 50);
        g2.setFont(Tema.FONT_DASAR);
        g2.setColor(new Color(255, 205, 200));
        g2.drawString(subjudul, 30, 72);
        g2.dispose();
    }

    /** Menggambar lensa kamera dari lingkaran bersusun; dipakai juga oleh halaman login. */
    public static void gambarLensa(Graphics2D g2, int cx, int cy, int r) {
        lingkaran(g2, cx, cy, r, new Color(0x0D0D10));
        lingkaran(g2, cx, cy, r - 5, Tema.MERAH);
        lingkaran(g2, cx, cy, r - 10, new Color(0x16090B));
        lingkaran(g2, cx, cy, r - r / 3, new Color(0x3A0E13));
        lingkaran(g2, cx, cy, r / 4, new Color(0x0D0D10));
        g2.setColor(new Color(255, 255, 255, 150));
        g2.fillOval(cx - r / 2, cy - r / 2, r / 4, r / 5);
    }

    private static void lingkaran(Graphics2D g2, int cx, int cy, int r, Color warna) {
        g2.setColor(warna);
        g2.fillOval(cx - r, cy - r, 2 * r, 2 * r);
    }
}