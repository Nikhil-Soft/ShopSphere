package com.shopsphere.catalog.product.dto;

import java.time.LocalDateTime;

public record ProductImageResponse(
        Long id,
        String imageUrl,
        Boolean primary,
        Integer displayOrder,
        LocalDateTime createdAt
) {}
