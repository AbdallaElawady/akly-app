package dev.coding.akly.images;


import dev.coding.akly.exceptions.UnsupportedImageType;
import dev.coding.akly.s3.S3Service;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ImageService {

    private static final Map<String, String[]> ALLOWED = Map.of(
            "JPEG", new String[]{".jpg",  "image/jpeg"},
            "JPG", new String[]{".jpg",  "image/jpeg"},
            "PNG",  new String[]{".png",  "image/png"},
            "WEBP", new String[]{".webp", "image/webp"}
    );

    private final S3Service s3Service;
    private final ImageUtils imageUtils;
    private final ImageRepository imageRepository;

    @Transactional
    public Image uploadImage(
            MultipartFile image,
            String folder
    ) throws IOException {
        String format = imageUtils.getValidatedImageExtension(image);

        System.out.println("format: " + format + "    ");
        String[] meta = format == null ? null : ALLOWED.get(format.toUpperCase());
        if (meta == null) {
            throw new UnsupportedImageType("Only JPEG and PNG are supported.");
        }

        String key = folder + "/" + UUID.randomUUID() + meta[0];

        String imageKey = s3Service.uploadFile(image.getBytes(), key, meta[1]);

        Image toSaveImage = new Image();
        toSaveImage.setImageKey(imageKey);
        toSaveImage.setOriginalName(image.getOriginalFilename());
        return imageRepository.save(toSaveImage);
    }

    public byte[] downloadImage(String name, String folder) {
        String key = folder != null ? folder + "/" + name : name;
        return s3Service.downloadFile(key);
    }

    public void deleteImage(@Valid @NotBlank String key) {
        s3Service.deleteFile(key);
    }
}
