
package com.utem.parking;

import javax.swing.SwingUtilities;

import com.formdev.flatlaf.FlatLightLaf;
import com.utem.parking.view.LoginFrame;

public class App {

    public static void main(String[] args) {

        // Set modern FlatLaf appearance
        FlatLightLaf.setup();

        // Launch application
        SwingUtilities.invokeLater(() -> {

            LoginFrame loginFrame = new LoginFrame();
            loginFrame.setVisible(true);

        });
    }
}
