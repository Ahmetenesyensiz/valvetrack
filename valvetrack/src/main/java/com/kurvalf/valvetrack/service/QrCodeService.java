package com.kurvalf.valvetrack.service;

import com.google.zxing.*;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.nio.file.*;
import java.util.HashMap;
import java.util.Map;

@Slf4j
@Service
public class QrCodeService {

    @Value("${server.port:8080}")
    private String serverPort;

    private static final String QR_DIR = "uploads/qrcodes/";

    public byte[] generateQrCodeBytes(String content) throws Exception {
        QRCodeWriter writer = new QRCodeWriter();
        Map<EncodeHintType, Object> hints = new HashMap<>();
        hints.put(EncodeHintType.CHARACTER_SET, "UTF-8");
        hints.put(EncodeHintType.MARGIN, 2);

        BitMatrix matrix = writer.encode(content, BarcodeFormat.QR_CODE, 300, 300, hints);
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        MatrixToImageWriter.writeToStream(matrix, "PNG", out);
        return out.toByteArray();
    }

    public String generateAndSaveQrCode(Long valveId, String serialNo) {
        try {
            String url = "http://localhost:" + serverPort + "/valves/" + valveId;
            byte[] qrBytes = generateQrCodeBytes(url);

            Path dir = Paths.get(QR_DIR);
            if (!Files.exists(dir)) Files.createDirectories(dir);

            String fileName = "valve_" + serialNo + ".png";
            Path filePath = dir.resolve(fileName);
            Files.write(filePath, qrBytes);

            return QR_DIR + fileName;
        } catch (Exception e) {
            log.error("QR kod olusturulamadi: {}", e.getMessage());
            return null;
        }
    }
}
