package com.shopsphere.catalog.product.controller;

import com.shopsphere.catalog.product.dto.ProductImageResponse;
import com.shopsphere.catalog.product.service.ProductImageService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.http.MediaType;

import java.util.List;
import java.util.Map;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.Part;
import java.util.HashMap;

@RestController
@RequestMapping("/api/v1")
public class ProductImageController {

    private final ProductImageService imageService;

    public ProductImageController(ProductImageService imageService) {
        this.imageService = imageService;
    }

    // Admin: Upload multiple product images
    @PostMapping("/admin/products/{id}/images")
    @ResponseStatus(HttpStatus.CREATED)
    public List<ProductImageResponse> uploadImages(
            @PathVariable Long id,
            @RequestParam("files") MultipartFile[] files) {

        return imageService.uploadImages(id, files);
    }

    @PostMapping(
            value = "/test-upload",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    public ResponseEntity<?> testUpload(
            HttpServletRequest request) throws Exception {

        Map<String, Object> result = new HashMap<>();

        result.put("contentType", request.getContentType());
        result.put("isMultipart",
                request.getContentType() != null &&
                        request.getContentType().startsWith("multipart/"));

        result.put("contentLength", request.getContentLength());

        Map<String, Object> parts = new HashMap<>();

        for (Part part : request.getParts()) {
            parts.put(
                    part.getName(),
                    Map.of(
                            "size", part.getSize(),
                            "contentType",
                            String.valueOf(part.getContentType())
                    )
            );
        }

        result.put("parts", parts);

        return ResponseEntity.ok(result);
    }

//    @PostMapping(
//            value = "/test-upload",
//            consumes = MediaType.MULTIPART_FORM_DATA_VALUE
//    )
//    public String testUpload(
//            @RequestParam("files") MultipartFile[] files) {
//
//        return "Received files: " + files.length;
//    }

    // Public: Get product image gallery
    @GetMapping("/products/{id}/images")
    public List<ProductImageResponse> getImages(
            @PathVariable Long id) {

        return imageService.getImages(id);
    }

    // Admin: Set primary image
    @PatchMapping("/admin/products/{id}/images/{imageId}/primary")
    public ProductImageResponse setPrimaryImage(
            @PathVariable Long id,
            @PathVariable Long imageId) {

        return imageService.setPrimaryImage(id, imageId);
    }

    // Admin: Delete image
    @DeleteMapping("/admin/products/{id}/images/{imageId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteImage(
            @PathVariable Long id,
            @PathVariable Long imageId) {

        imageService.deleteImage(id, imageId);
    }
}
