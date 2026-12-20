package com.shopsphere.catalog.review.service;

import com.shopsphere.catalog.product.entity.Product;
import com.shopsphere.catalog.product.repository.ProductRepository;

import com.shopsphere.catalog.review.dto.ProductReviewRequest;
import com.shopsphere.catalog.review.dto.ProductReviewResponse;
import com.shopsphere.catalog.review.entity.ProductReview;
import com.shopsphere.catalog.review.repository.ProductReviewRepository;

import com.shopsphere.user.entity.User;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ProductReviewService {

    private final ProductReviewRepository reviewRepository;
    private final ProductRepository productRepository;

    public ProductReviewService(
            ProductReviewRepository reviewRepository,
            ProductRepository productRepository
    ) {
        this.reviewRepository = reviewRepository;
        this.productRepository = productRepository;
    }

    // Get all reviews for a product
    @Transactional(readOnly = true)
    public List<ProductReviewResponse> getProductReviews(Long productId) {

        if (!productRepository.existsById(productId)) {
            throw new RuntimeException("Product not found");
        }

        return reviewRepository
                .findByProduct_IdOrderByCreatedAtDesc(productId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // Add or update customer review
    @Transactional
    public ProductReviewResponse saveReview(
            Long productId,
            User user,
            ProductReviewRequest request
    ) {

        Product product = productRepository.findById(productId)
                .orElseThrow(() ->
                        new RuntimeException("Product not found")
                );

        ProductReview review = reviewRepository
                .findByProduct_IdAndUser_Id(productId, user.getId())
                .orElseGet(ProductReview::new);

        review.setProduct(product);
        review.setUser(user);
        review.setRating(request.rating());
        review.setComment(request.comment());

        ProductReview savedReview = reviewRepository.save(review);

        return mapToResponse(savedReview);
    }

    // Delete customer's own review
    @Transactional
    public void deleteReview(Long reviewId, User user) {

        ProductReview review = reviewRepository.findById(reviewId)
                .orElseThrow(() ->
                        new RuntimeException("Review not found")
                );

        if (!review.getUser().getId().equals(user.getId())) {
            throw new RuntimeException(
                    "You are not allowed to delete this review"
            );
        }

        reviewRepository.delete(review);
    }

    // Average rating
    @Transactional(readOnly = true)
    public Double getAverageRating(Long productId) {

        if (!productRepository.existsById(productId)) {
            throw new RuntimeException("Product not found");
        }

        return reviewRepository.getAverageRating(productId);
    }

    // Total reviews
    @Transactional(readOnly = true)
    public Long getReviewCount(Long productId) {

        if (!productRepository.existsById(productId)) {
            throw new RuntimeException("Product not found");
        }

        return reviewRepository.countByProduct_Id(productId);
    }

    // Map entity to response
    private ProductReviewResponse mapToResponse(ProductReview review) {

        User user = review.getUser();

        String customerName = user.getFirstName();

        if (user.getLastName() != null &&
                !user.getLastName().isBlank()) {
            customerName += " " + user.getLastName();
        }

        return new ProductReviewResponse(
                review.getId(),
                review.getProduct().getId(),
                user.getId(),
                customerName,
                review.getRating(),
                review.getComment(),
                review.getCreatedAt(),
                review.getUpdatedAt()
        );
    }
}