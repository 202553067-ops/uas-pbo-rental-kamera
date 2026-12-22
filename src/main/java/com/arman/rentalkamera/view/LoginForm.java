package com.arman.rentalkamera.view;

import com.arman.rentalkamera.dao.PetugasDao;
import com.arman.rentalkamera.model.Petugas;

import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import java.awt.Color;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.sql.SQLException;

/** Jendela login petugas. */
public class LoginForm extends JFrame {
    private final JTextField txtUsername = new JTextField();
    private final JPasswordField txtPassword = new JPasswordField();
    private final JLabel lblPesan = new JLabel(" ");
    private final PetugasDao petugasDao = new PetugasDao();

    public LoginForm() {
        super("SIRentKam - Login");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(780, 440);
        setResizable(false);
        setLocationRelativeTo(null);
        getContentPane().setLayout(new GridLayout(1, 2));
        getContentPane().add(new PanelMerek());
        getContentPane().add(buatPanelForm());
    }

    private JPanel buatPanelForm() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(Tema.KRIM);
        Tema.styleField(txtUsername);
        Tema.styleField(txtPassword);

        JLabel judul = new JLabel("Masuk Petugas");
        judul.setFont(new Font("Segoe UI", Font.BOLD, 24));
        judul.setForeground(Tema.MERAH_GELAP);
        JLabel sub = new JLabel("Silakan login untuk membuka kasir rental");
        sub.setForeground(Tema.ABU);

        lblPesan.setForeground(Tema.MERAH);
        lblPesan.setFont(Tema.FONT_TEBAL);

        TombolMerah btnMasuk = new TombolMerah("MASUK");
        btnMasuk.addActionListener(e -> prosesLogin());

        GridBagConstraints gc = new GridBagConstraints();
        gc.gridx = 0;
        gc.weightx = 1;
        gc.fill = GridBagConstraints.HORIZONTAL;
        gc.insets = new Insets(3, 44, 3, 44);

        gc.gridy = 0;
        p.add(judul, gc);
        gc.gridy = 1;
        gc.insets = new Insets(0, 44, 18, 44);
        p.add(sub, gc);
        gc.insets = new Insets(3, 44, 3, 44);
        gc.gridy = 2;
        p.add(Tema.label("Username"), gc);
        gc.gridy = 3;
        p.add(txtUsername, gc);
        gc.gridy = 4;
        p.add(Tema.label("Password"), gc);
        gc.gridy = 5;
        p.add(txtPassword, gc);
        gc.gridy = 6;
        p.add(lblPesan, gc);
        gc.gridy = 7;
        gc.insets = new Insets(8, 44, 3, 44);
        p.add(btnMasuk, gc);

        getRootPane().setDefaultButton(btnMasuk);
        return p;
    }

    private void prosesLogin() {
        String username = txtUsername.getText().trim();
        String password = new String(txtPassword.getPassword());
        if (username.isEmpty() || password.isEmpty()) {
            lblPesan.setText("Username dan password wajib diisi.");
            return;
        }
        try {
            Petugas petugas = petugasDao.login(username, password);
            if (petugas == null) {
                lblPesan.setText("Username atau password salah.");
                txtPassword.setText("");
                return;
            }
            new MenuUtama(petugas).setVisible(true);
            dispose();
        } catch (SQLException ex) {
            Tema.error(this, ex.getMessage());
        }
    }

    /** Panel kiri bergambar lensa besar. */
    private static class PanelMerek extends JPanel {
        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            int w = getWidth();
            int h = getHeight();
            g2.setPaint(new GradientPaint(0, 0, Tema.MERAH, w, h, Tema.MERAH_GELAP));
            g2.fillRect(0, 0, w, h);

            g2.setColor(new Color(0, 0, 0, 60));
            for (int y = 14; y < h - 20; y += 28) {
                g2.fillRoundRect(10, y, 10, 16, 4, 4);
                g2.fillRoundRect(w - 20, y, 10, 16, 4, 4);
            }

            PanelLensa.gambarLensa(g2, w / 2, h / 2 - 40, 86);

            g2.setColor(Color.WHITE);
            g2.setFont(new Font("Segoe UI", Font.BOLD, 32));
            tengah(g2, "SIRentKam", w, h / 2 + 92);
            g2.setFont(Tema.FONT_DASAR);
            g2.setColor(new Color(255, 215, 210));
            tengah(g2, "Sewa kamera, tangkap momen.", w, h / 2 + 118);
            g2.dispose();
        }

        private void tengah(Graphics2D g2, String teks, int lebar, int y) {
            int tw = g2.getFontMetrics().stringWidth(teks);
            g2.drawString(teks, (lebar - tw) / 2, y);
        }
    }
}