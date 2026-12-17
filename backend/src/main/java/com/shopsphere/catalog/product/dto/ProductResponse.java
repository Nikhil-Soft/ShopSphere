package com.shopsphere.catalog.product.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record ProductResponse(

        Long id,
        String name,
        String description,
        String sku,
        BigDecimal price,
        Long categoryId,
        String categoryName,
        String brand,
        String imageUrl,
        Boolean active,
        LocalDateTime createdAt,
        Integer stockQuantity

) {}
