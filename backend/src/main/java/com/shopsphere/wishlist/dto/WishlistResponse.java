package com.shopsphere.wishlist.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record WishlistResponse(
        Long id,
        Long productId,
        String productName,
        String brand,
        BigDecimal price,
        String imageUrl,
        Integer stockQuantity,
        LocalDateTime createdAt
) {
}