package com.ducmanh.product_service.service.impl;

import com.cloudinary.Cloudinary;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Map;
import java.util.Set;

@Service
public class CloudinaryService {
    private final Cloudinary cloudinary;

    private static final Set<String> ALLOWED_CONTENT_TYPES = Set.of(
            MediaType.IMAGE_JPEG_VALUE,
            MediaType.IMAGE_PNG_VALUE,
            "image/webp"
    );

    public CloudinaryService(Cloudinary cloudinary) {
        this.cloudinary = cloudinary;
    }

    public CloudinaryUploadResult uploadProductImage(MultipartFile file, String folder) {
        validateImage(file);

        try {
            // upload parameters: folder + auto resource type + unique filename
            Map<?, ?> result = cloudinary.uploader().upload(
                    file.getBytes(),
                    Map.of(
                            "folder", folder,
                            "resource_type", "image",
                            "unique_filename", true
                    )
            );

            String secureUrl = (String) result.get("secure_url");
            String publicId = (String) result.get("public_id");

            return new CloudinaryUploadResult(secureUrl, publicId);

        } catch (IOException e) {
            throw new RuntimeException("Upload failed. Please try again.", e);
        }
    }

    public void deleteByPublicId(String publicId) {
        try {
            cloudinary.uploader().destroy(publicId, Map.of("resource_type", "image"));
        } catch (Exception e) {
            // tuỳ nghiệp vụ: có thể log warning thay vì fail hard
            throw new RuntimeException("Failed to delete image on Cloudinary.", e);
        }
    }

    private void validateImage(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("File is required.");
        }
        if (!ALLOWED_CONTENT_TYPES.contains(file.getContentType())) {
            throw new IllegalArgumentException("Only JPG/PNG/WEBP images are allowed.");
        }
        long maxBytes = 20L * 1024 * 1024; // 20MB
        if (file.getSize() > maxBytes) {
            throw new IllegalArgumentException("File size must be <= 20MB.");
        }
    }

    public record CloudinaryUploadResult(String secureUrl, String publicId) {}
}
