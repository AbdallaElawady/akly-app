package dev.coding.akly.images;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;

@Component
public class ImageUtils {

    @Value("${aws.base-url}")
    private String baseUrl;

    public String getImageUrl(String imageKey) {
        return baseUrl + imageKey;
    }

    public String getValidatedImageExtension(MultipartFile file) throws IOException {
        if (file == null || file.isEmpty()) {
            return null;
        }

        InputStream is = file.getInputStream();
        byte[] headerBytes = new byte[12];
        int bytesRead = is.read(headerBytes);

        if (bytesRead < 4) {
            return null;
        }

        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < bytesRead; i++) {
            sb.append(String.format("%02X", headerBytes[i]));
        }
        String hexSignature = sb.toString();

        // 1. Check PNG (Starts with 89 50 4E 47)
        if (hexSignature.startsWith("89504E47")) {
            return "png";
        }

        // 2. Check JPEG/JPG (Starts with FF D8 FF)
        if (hexSignature.startsWith("FFD8FF")) {
            return "jpg";
        }

        // 3. Check GIF (Starts with 47 49 46 38)
        if (hexSignature.startsWith("47494638")) {
            return "gif";
        }

        // 4. Check WebP (Starts with RIFF '52494646' and has '57454250' at bytes 8-11)
        if (hexSignature.startsWith("52494646") && hexSignature.length() >= 24) {
            String webpMarker = hexSignature.substring(16, 24); // Index for bytes 8-11
            if ("57454250".equals(webpMarker)) {
                return "webp";
            }
        }

        return null;
    }
}
