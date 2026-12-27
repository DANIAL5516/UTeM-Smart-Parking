
package com.utem.parking;

import javax.swing.SwingUtilities;
import com.utem.parking.view.RegisterFrame;

public class RegisterFrameTest {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new RegisterFrame().setVisible(true);
        });
    }
}
