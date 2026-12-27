
package com.utem.parking.util;

import java.awt.image.BufferedImage;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.MultiFormatWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.client.j2se.MatrixToImageWriter;

public class QRCodeUtil {

    private QRCodeUtil() {
        // Prevent object creation
    }

    // Generate unique QR Code content
    public static String createPayload(int reservationId) {

        return "UTEM_SMART_PARKING\n"
                + "RESERVATION_ID=" + reservationId;
    }

    // Generate QR Code image
    public static BufferedImage generateQRCodeImage(
            String content, int width, int height) throws Exception {

        if (content == null || content.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "QR Code content cannot be empty.");
        }

        Map<EncodeHintType, Object> hints = new HashMap<>();

        hints.put(
                EncodeHintType.CHARACTER_SET,
                StandardCharsets.UTF_8.name()
        );

        hints.put(EncodeHintType.MARGIN, 2);

        BitMatrix matrix = new MultiFormatWriter().encode(
                content,
                BarcodeFormat.QR_CODE,
                width,
                height,
                hints
        );

        return MatrixToImageWriter.toBufferedImage(matrix);
    }
}
