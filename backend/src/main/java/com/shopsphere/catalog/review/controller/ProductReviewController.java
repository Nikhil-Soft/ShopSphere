package com.shopsphere.catalog.review.controller;

import com.shopsphere.catalog.review.dto.ProductReviewRequest;
import com.shopsphere.catalog.review.dto.ProductReviewResponse;
import com.shopsphere.catalog.review.service.ProductReviewService;
import com.shopsphere.user.entity.User;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import org.springframework.security.core.annotation.AuthenticationPrincipal;

import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1")
public class ProductReviewController {

    private final ProductReviewService reviewService;

    public ProductReviewController(ProductReviewService reviewService) {
        this.reviewService = reviewService;
    }

    // Get all reviews for a product
    @GetMapping("/products/{productId}/reviews")
    public ResponseEntity<List<ProductReviewResponse>> getProductReviews(
            @PathVariable Long productId
    ) {
        return ResponseEntity.ok(
                reviewService.getProductReviews(productId)
        );
    }

    // Add or update customer review
    @PostMapping("/products/{productId}/reviews")
    public ResponseEntity<ProductReviewResponse> saveReview(
            @PathVariable Long productId,
            @Valid @RequestBody ProductReviewRequest request,
            @AuthenticationPrincipal User user
    ) {
        ProductReviewResponse response =
                reviewService.saveReview(productId, user, request);

        return ResponseEntity.ok(response);
    }

    // Delete customer's own review
    @DeleteMapping("/reviews/{reviewId}")
    public ResponseEntity<Void> deleteReview(
            @PathVariable Long reviewId,
            @AuthenticationPrincipal User user
    ) {
        reviewService.deleteReview(reviewId, user);

        return ResponseEntity.noContent().build();
    }

    // Get average rating and total reviews
    @GetMapping("/products/{productId}/reviews/summary")
    public ResponseEntity<Map<String, Object>> getReviewSummary(
            @PathVariable Long productId
    ) {
        Double averageRating =
                reviewService.getAverageRating(productId);

        Long totalReviews =
                reviewService.getReviewCount(productId);

        Map<String, Object> response = Map.of(
                "averageRating", averageRating,
                "totalReviews", totalReviews
        );

        return ResponseEntity.ok(response);
    }
}