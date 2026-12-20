package com.shopsphere.wishlist.controller;

import com.shopsphere.user.entity.User;
import com.shopsphere.wishlist.dto.WishlistResponse;
import com.shopsphere.wishlist.service.WishlistService;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/wishlist")
public class WishlistController {

    private final WishlistService wishlistService;

    public WishlistController(WishlistService wishlistService) {
        this.wishlistService = wishlistService;
    }

    @GetMapping
    public List<WishlistResponse> getWishlist(
            @AuthenticationPrincipal User user) {
        return wishlistService.getWishlist(user);
    }

    @PostMapping("/{productId}")
    @ResponseStatus(HttpStatus.CREATED)
    public WishlistResponse addToWishlist(
            @AuthenticationPrincipal User user,
            @PathVariable Long productId) {
        return wishlistService.addToWishlist(user, productId);
    }

    @DeleteMapping("/{productId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void removeFromWishlist(
            @AuthenticationPrincipal User user,
            @PathVariable Long productId) {
        wishlistService.removeFromWishlist(user, productId);
    }

    @GetMapping("/count")
    public long getWishlistCount(
            @AuthenticationPrincipal User user) {
        return wishlistService.getWishlistCount(user);
    }

}