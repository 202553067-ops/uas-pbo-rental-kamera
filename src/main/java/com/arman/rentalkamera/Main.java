package com.arman.rentalkamera;

import com.arman.rentalkamera.view.LoginForm;
import com.arman.rentalkamera.view.Tema;

import javax.swing.SwingUtilities;

/** Titik masuk aplikasi: memasang tema lalu membuka jendela login. */
public class Main {
    public static void main(String[] args) {
        Tema.terapkan();
        SwingUtilities.invokeLater(() -> new LoginForm().setVisible(true));
    }
}