package com.shopsphere.wishlist.service;

import com.shopsphere.catalog.product.entity.Product;
import com.shopsphere.catalog.product.repository.ProductRepository;
import com.shopsphere.user.entity.User;
import com.shopsphere.wishlist.dto.WishlistResponse;
import com.shopsphere.wishlist.entity.WishlistItem;
import com.shopsphere.wishlist.repository.WishlistRepository;
import jakarta.transaction.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@Transactional
public class WishlistService {

    private final WishlistRepository wishlistRepository;
    private final ProductRepository productRepository;

    public WishlistService(
            WishlistRepository wishlistRepository,
            ProductRepository productRepository) {
        this.wishlistRepository = wishlistRepository;
        this.productRepository = productRepository;
    }

    public List<WishlistResponse> getWishlist(User user) {
        return wishlistRepository
                .findByUser_IdOrderByCreatedAtDesc(user.getId())
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    public WishlistResponse addToWishlist(User user, Long productId) {

        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Product not found"));

        if (!Boolean.TRUE.equals(product.getActive())) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Product is not available");
        }

        WishlistItem existing = wishlistRepository
                .findByUser_IdAndProduct_Id(user.getId(), productId)
                .orElse(null);

        if (existing != null) {
            return mapToResponse(existing);
        }

        WishlistItem item = new WishlistItem();
        item.setUser(user);
        item.setProduct(product);

        return mapToResponse(wishlistRepository.save(item));
    }

    public void removeFromWishlist(User user, Long productId) {
        wishlistRepository.deleteByUser_IdAndProduct_Id(
                user.getId(), productId);
    }

    public long getWishlistCount(User user) {
        return wishlistRepository.countByUser_Id(user.getId());
    }

    private WishlistResponse mapToResponse(WishlistItem item) {

        Product product = item.getProduct();

        return new WishlistResponse(
                item.getId(),
                product.getId(),
                product.getName(),
                product.getBrand(),
                product.getPrice(),
                product.getImageUrl(),
                product.getStockQuantity(),
                item.getCreatedAt()
        );
    }
}