
package com.shopsphere.catalog.product.service;

import com.shopsphere.catalog.product.dto.ProductImageResponse;
import com.shopsphere.catalog.product.entity.Product;
import com.shopsphere.catalog.product.entity.ProductImage;
import com.shopsphere.catalog.product.repository.ProductImageRepository;
import com.shopsphere.catalog.product.repository.ProductRepository;
import com.shopsphere.catalog.product.storage.ProductImageStorageService;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.List;

@Service
public class ProductImageService {

    private static final int MAX_IMAGES_PER_PRODUCT = 10;

    private final ProductRepository productRepository;
    private final ProductImageRepository imageRepository;
    private final ProductImageStorageService storageService;

    public ProductImageService(
            ProductRepository productRepository,
            ProductImageRepository imageRepository,
            ProductImageStorageService storageService) {

        this.productRepository = productRepository;
        this.imageRepository = imageRepository;
        this.storageService = storageService;
    }

    // Upload multiple images

    @Transactional
    public List<ProductImageResponse> uploadImages(
            Long productId,
            MultipartFile[] files) {

        Product product = getProduct(productId);

        if (files == null || files.length == 0) {
            throw new IllegalArgumentException(
                    "Please select at least one image"
            );
        }

        long existingCount = imageRepository.countByProduct_Id(productId);

        if (existingCount + files.length > MAX_IMAGES_PER_PRODUCT) {
            throw new IllegalArgumentException(
                    "Maximum 10 images are allowed per product"
            );
        }

        List<String> storedUrls = new ArrayList<>();

        try {
            boolean hasPrimary = imageRepository
                    .findByProduct_IdOrderByDisplayOrderAscIdAsc(productId)
                    .stream()
                    .anyMatch(image ->
                            Boolean.TRUE.equals(image.getPrimary())
                    );

            int displayOrder = (int) existingCount;

            for (MultipartFile file : files) {

                String imageUrl = storageService.store(file);
                storedUrls.add(imageUrl);

                ProductImage image = new ProductImage();
                image.setImageUrl(imageUrl);
                image.setDisplayOrder(displayOrder++);
                image.setPrimary(!hasPrimary);

                if (!hasPrimary) {
                    product.setImageUrl(imageUrl);
                    hasPrimary = true;
                }

                product.addImage(image);
            }

            // Cascade persists all ProductImage entities.
            productRepository.save(product);

            // Force database inserts and generated values.
            productRepository.flush();

            return product.getImages()
                    .stream()
                    .filter(image ->
                            storedUrls.contains(image.getImageUrl())
                    )
                    .map(this::mapResponse)
                    .toList();

        } catch (RuntimeException exception) {

            for (String imageUrl : storedUrls) {
                try {
                    storageService.delete(imageUrl);
                } catch (RuntimeException cleanupException) {
                    exception.addSuppressed(cleanupException);
                }
            }

            throw exception;
        }
    }

    // Retrieve product gallery
    @Transactional(readOnly = true)
    public List<ProductImageResponse> getImages(Long productId) {

        getProduct(productId);

        return imageRepository
                .findByProduct_IdOrderByDisplayOrderAscIdAsc(productId)
                .stream()
                .map(this::mapResponse)
                .toList();
    }

    // Change primary image
    @Transactional
    public ProductImageResponse setPrimaryImage(
            Long productId,
            Long imageId) {

        Product product = getProduct(productId);

        List<ProductImage> images = imageRepository
                .findByProduct_IdOrderByDisplayOrderAscIdAsc(productId);

        ProductImage selectedImage = images.stream()
                .filter(image -> image.getId().equals(imageId))
                .findFirst()
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Product image not found: " + imageId
                        )
                );

        for (ProductImage image : images) {
            image.setPrimary(image.getId().equals(imageId));
        }

        product.setImageUrl(selectedImage.getImageUrl());

        productRepository.save(product);
        imageRepository.saveAll(images);

        return mapResponse(selectedImage);
    }

    // Delete product image
    @Transactional
    public void deleteImage(Long productId, Long imageId) {

        Product product = getProduct(productId);

        ProductImage image = imageRepository
                .findByIdAndProduct_Id(imageId, productId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Product image not found: " + imageId
                        )
                );

        boolean wasPrimary = Boolean.TRUE.equals(image.getPrimary());

        String deletedImageUrl = image.getImageUrl();

        product.removeImage(image);
        imageRepository.delete(image);

        if (wasPrimary) {

            List<ProductImage> remainingImages = imageRepository
                    .findByProduct_IdOrderByDisplayOrderAscIdAsc(productId)
                    .stream()
                    .filter(existing ->
                            !existing.getId().equals(imageId))
                    .toList();

            ProductImage nextPrimary = remainingImages.isEmpty()
                    ? null
                    : remainingImages.get(0);

            if (nextPrimary != null) {
                nextPrimary.setPrimary(true);
                product.setImageUrl(nextPrimary.getImageUrl());
            } else {
                product.setImageUrl(null);
            }

            imageRepository.saveAll(remainingImages);
        }

        productRepository.save(product);

        storageService.delete(deletedImageUrl);
    }

    private Product getProduct(Long productId) {

        return productRepository.findById(productId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Product not found: " + productId
                        )
                );
    }

    private ProductImageResponse mapResponse(ProductImage image) {

        return new ProductImageResponse(
                image.getId(),
                image.getImageUrl(),
                image.getPrimary(),
                image.getDisplayOrder(),
                image.getCreatedAt()
        );
    }
}
