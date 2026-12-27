
package com.utem.parking.view;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.io.File;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.filechooser.FileNameExtensionFilter;

import com.utem.parking.controller.QRCodeScannerController;
import com.utem.parking.model.QRCodeVerification;
import com.utem.parking.model.User;

public class QRCodeScannerFrame extends JFrame {

    private final User currentUser;
    private final QRCodeScannerController controller =
            new QRCodeScannerController();

    private File selectedImage;
    private final JLabel fileLabel =
            new JLabel("No QR Code image selected.");

    private final JTextArea resultArea =
            new JTextArea();

    private final JButton scanButton =
            new JButton("Scan QR Code");

    public QRCodeScannerFrame(User currentUser) {

        this.currentUser = currentUser;

        setTitle("UTeM Smart Parking - QR Code Scanner");
        setSize(650, 520);
        setMinimumSize(new Dimension(550, 450));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        createHeader();
        createContent();
        createFooter();

        setVisible(true);
    }

    private void createHeader() {

        JPanel header = new JPanel(new BorderLayout());
        header.setBorder(BorderFactory.createEmptyBorder(
                15, 20, 10, 20));

        JLabel title = new JLabel("QR Code Scanner");
        title.setFont(title.getFont().deriveFont(22f));

        JLabel subtitle = new JLabel(
                "Verify UTeM Smart Parking reservations before entry.");

        JPanel textPanel = new JPanel(new BorderLayout(5, 5));
        textPanel.add(title, BorderLayout.NORTH);
        textPanel.add(subtitle, BorderLayout.SOUTH);

        header.add(textPanel, BorderLayout.CENTER);

        add(header, BorderLayout.NORTH);
    }

    private void createContent() {

        JPanel content = new JPanel(new BorderLayout(10, 15));
        content.setBorder(BorderFactory.createEmptyBorder(
                10, 20, 10, 20));

        JButton chooseButton =
                new JButton("Choose QR Code Image");

        chooseButton.addActionListener(e -> chooseImage());

        JPanel filePanel = new JPanel(new BorderLayout(10, 10));
        filePanel.add(chooseButton, BorderLayout.WEST);
        filePanel.add(fileLabel, BorderLayout.CENTER);

        resultArea.setEditable(false);
        resultArea.setLineWrap(true);
        resultArea.setWrapStyleWord(true);
        resultArea.setText(
                "Select a QR Code image and click Scan QR Code.");

        JScrollPane scrollPane =
                new JScrollPane(resultArea);

        scrollPane.setBorder(BorderFactory.createTitledBorder(
                "QR Code Verification Result"));

        content.add(filePanel, BorderLayout.NORTH);
        content.add(scrollPane, BorderLayout.CENTER);

        add(content, BorderLayout.CENTER);
    }

    private void createFooter() {

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        footer.setBorder(BorderFactory.createEmptyBorder(
                5, 15, 15, 15));

        JButton closeButton = new JButton("Close");

        scanButton.setEnabled(false);

        scanButton.addActionListener(e -> scanImage());

        closeButton.addActionListener(e -> dispose());

        footer.add(scanButton);
        footer.add(closeButton);

        add(footer, BorderLayout.SOUTH);
    }

    private void chooseImage() {

        JFileChooser chooser = new JFileChooser();

        chooser.setDialogTitle("Select Reservation QR Code");

        chooser.setFileFilter(
                new FileNameExtensionFilter(
                        "QR Code Images (PNG, JPG, JPEG)",
                        "png", "jpg", "jpeg"));

        int result = chooser.showOpenDialog(this);

        if (result == JFileChooser.APPROVE_OPTION) {

            selectedImage = chooser.getSelectedFile();

            fileLabel.setText(selectedImage.getName());

            resultArea.setText(
                    "Image selected successfully.\n"
                    + "Click Scan QR Code to verify the reservation.");

            scanButton.setEnabled(true);
        }
    }

    private void scanImage() {

        if (selectedImage == null) {
            JOptionPane.showMessageDialog(
                    this,
                    "Please select a QR Code image first.",
                    "No Image Selected",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {

            QRCodeVerification verification =
                    controller.scanQRCode(selectedImage, currentUser);

            displayVerification(verification);

        } catch (Exception e) {

            resultArea.setText(
                    "QR CODE VERIFICATION FAILED\n\n"
                    + e.getMessage());

            JOptionPane.showMessageDialog(
                    this,
                    e.getMessage(),
                    "QR Code Scan Failed",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void displayVerification(
            QRCodeVerification verification) {

        StringBuilder details = new StringBuilder();

        details.append("QR CODE VERIFICATION RESULT\n");
        details.append("============================\n\n");

        details.append("Reservation ID: ")
                .append(verification.getReservationId())
                .append("\n");

        details.append("Customer Name: ")
                .append(verification.getCustomerName())
                .append("\n");

        details.append("Student/Staff ID: ")
                .append(verification.getUserIdentifier())
                .append("\n");

        details.append("Vehicle Plate: ")
                .append(verification.getPlateNumber())
                .append("\n");

        details.append("Parking Area: ")
                .append(verification.getAreaName())
                .append("\n");

        details.append("Parking Slot: ")
                .append(verification.getSlotCode())
                .append("\n");

        details.append("Start Time: ")
                .append(verification.getStartTime())
                .append("\n");

        details.append("End Time: ")
                .append(verification.getEndTime())
                .append("\n\n");

        details.append("Reservation Status: ")
                .append(verification.getReservationStatus())
                .append("\n");

        details.append("Parking Session Status: ")
                .append(verification.getSessionStatus())
                .append("\n\n");

        details.append("VERIFICATION: ")
                .append(verification.isValid()
                        ? "VALID"
                        : "INVALID")
                .append("\n\n");

        details.append(verification.getMessage());

        resultArea.setText(details.toString());
        resultArea.setCaretPosition(0);

        if (verification.isValid()) {

            JOptionPane.showMessageDialog(
                    this,
                    "Valid reservation. The vehicle is eligible for check-in.",
                    "QR Code Valid",
                    JOptionPane.INFORMATION_MESSAGE);

        } else {

            JOptionPane.showMessageDialog(
                    this,
                    verification.getMessage(),
                    "Reservation Not Valid",
                    JOptionPane.WARNING_MESSAGE);
        }
    }
}
