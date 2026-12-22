package com.arman.rentalkamera.view;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/** Tombol bulat yang menggambar dirinya sendiri, agar warnanya konsisten di semua look and feel. */
public class TombolMerah extends JButton {
    private final Color warna;
    private boolean melayang;

    public TombolMerah(String teks) {
        this(teks, Tema.MERAH);
    }

    public TombolMerah(String teks, Color warna) {
        super(teks);
        this.warna = warna;
        setContentAreaFilled(false);
        setFocusPainted(false);
        setBorderPainted(false);
        setOpaque(false);
        setForeground(Color.WHITE);
        setFont(Tema.FONT_TEBAL);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setBorder(BorderFactory.createEmptyBorder(9, 20, 9, 20));
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                melayang = true;
                repaint();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                melayang = false;
                repaint();
            }
        });
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        Color isi;
        if (!isEnabled()) {
            isi = new Color(0xB9A9A6);
        } else if (getModel().isPressed()) {
            isi = warna.darker();
        } else if (melayang) {
            isi = warna.brighter();
        } else {
            isi = warna;
        }
        g2.setColor(isi);
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), 18, 18);
        g2.dispose();
        super.paintComponent(g);
    }
}