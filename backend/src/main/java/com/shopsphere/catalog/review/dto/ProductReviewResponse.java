package com.shopsphere.catalog.review.dto;

import java.time.LocalDateTime;

public record ProductReviewResponse(

        Long id,
        Long productId,
        Long userId,
        String customerName,
        Integer rating,
        String comment,
        LocalDateTime createdAt,
        LocalDateTime updatedAt

) {
}