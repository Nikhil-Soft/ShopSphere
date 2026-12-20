package com.shopsphere.catalog.product.storage;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.*;
        import java.util.Map;
import java.util.UUID;

@Service
public class ProductImageStorageService {

    private final Path storageLocation;

    private static final Map<String, String> ALLOWED_TYPES = Map.of(
            "image/jpeg", ".jpg",
            "image/png", ".png",
            "image/webp", ".webp"
    );

    public ProductImageStorageService(
            @Value("${app.upload.dir:uploads/products}") String uploadDir) {

        this.storageLocation = Paths.get(uploadDir)
                .toAbsolutePath()
                .normalize();

        try {
            Files.createDirectories(storageLocation);
        } catch (IOException exception) {
            throw new IllegalStateException(
                    "Could not initialize image storage",
                    exception
            );
        }
    }

    public String store(MultipartFile file) {

        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("Image file is empty");
        }

        String contentType = file.getContentType();

        String extension = ALLOWED_TYPES.get(contentType);

        if (extension == null) {
            throw new IllegalArgumentException(
                    "Only JPEG, PNG and WEBP images are allowed"
            );
        }

        String filename = UUID.randomUUID() + extension;

        Path destination = storageLocation.resolve(filename).normalize();

        if (!destination.startsWith(storageLocation)) {
            throw new IllegalArgumentException("Invalid image path");
        }

        try {
            Files.copy(
                    file.getInputStream(),
                    destination,
                    StandardCopyOption.REPLACE_EXISTING
            );
        } catch (IOException exception) {
            throw new IllegalStateException(
                    "Failed to store product image",
                    exception
            );
        }

        return "/uploads/products/" + filename;
    }

    public void delete(String imageUrl) {

        if (imageUrl == null || imageUrl.isBlank()) {
            return;
        }

        String prefix = "/uploads/products/";

        if (!imageUrl.startsWith(prefix)) {
            return;
        }

        String filename = imageUrl.substring(prefix.length());

        if (filename.contains("/") || filename.contains("\\")) {
            return;
        }

        try {
            Files.deleteIfExists(storageLocation.resolve(filename).normalize());
        } catch (IOException exception) {
            throw new IllegalStateException(
                    "Failed to delete product image",
                    exception
            );
        }
    }
}
