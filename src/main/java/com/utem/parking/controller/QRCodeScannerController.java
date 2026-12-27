
package com.utem.parking.controller;

import java.awt.image.BufferedImage;
import java.io.File;

import javax.imageio.ImageIO;

import com.google.zxing.BinaryBitmap;
import com.google.zxing.MultiFormatReader;
import com.google.zxing.Result;
import com.google.zxing.client.j2se.BufferedImageLuminanceSource;
import com.google.zxing.common.HybridBinarizer;
import com.utem.parking.dao.QRCodeScannerDAO;
import com.utem.parking.model.QRCodeVerification;
import com.utem.parking.model.User;

public class QRCodeScannerController {

    private final QRCodeScannerDAO scannerDAO =
            new QRCodeScannerDAO();

    public QRCodeVerification scanQRCode(File imageFile, User currentUser)
            throws Exception {

        if (currentUser == null ||
                (!"ADMIN".equalsIgnoreCase(currentUser.getRole())
                && !"STAFF".equalsIgnoreCase(currentUser.getRole()))) {

            throw new IllegalArgumentException(
                    "Only Admin and Staff can scan reservation QR Codes.");
        }

        if (imageFile == null || !imageFile.exists()) {
            throw new IllegalArgumentException(
                    "Please select a valid QR Code image.");
        }

        BufferedImage image = ImageIO.read(imageFile);

        if (image == null) {
            throw new IllegalArgumentException(
                    "The selected file is not a supported image.");
        }

        BinaryBitmap bitmap = new BinaryBitmap(
                new HybridBinarizer(
                        new BufferedImageLuminanceSource(image)));

        Result decodedResult =
                new MultiFormatReader().decode(bitmap);

        String payload = decodedResult.getText();

        int reservationId = extractReservationId(payload);

        QRCodeVerification verification =
                scannerDAO.findByReservationId(reservationId);

        if (verification == null) {
            throw new IllegalArgumentException(
                    "Reservation ID " + reservationId
                    + " was not found or is no longer active.");
        }

        boolean confirmed =
                "CONFIRMED".equalsIgnoreCase(
                        verification.getReservationStatus());

        boolean notStarted =
                "NOT_STARTED".equalsIgnoreCase(
                        verification.getSessionStatus());

        boolean valid = confirmed && notStarted;

        verification.setValid(valid);

        if (valid) {
            verification.setMessage(
                    "VALID QR CODE - Reservation is confirmed and ready for check-in.");
        } else {
            verification.setMessage(
                    "INVALID FOR ENTRY - Reservation or parking session status is not valid.");
        }

        return verification;
    }

    private int extractReservationId(String payload) {

        if (payload == null) {
            throw new IllegalArgumentException(
                    "QR Code content is empty.");
        }

        String[] lines = payload.split("\\R");

        if (lines.length < 2 ||
                !"UTEM_SMART_PARKING".equals(lines[0].trim()) ||
                !lines[1].trim().startsWith("RESERVATION_ID=")) {

            throw new IllegalArgumentException(
                    "This QR Code does not belong to UTeM Smart Parking.");
        }

        try {
            return Integer.parseInt(
                    lines[1].trim().substring(
                            "RESERVATION_ID=".length()));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(
                    "Invalid Reservation ID in QR Code.");
        }
    }
}
