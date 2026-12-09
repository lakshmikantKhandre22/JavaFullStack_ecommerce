package com.ecommerce_backend.controller;

import com.ecommerce_backend.dto.WishlistItemResponse;
import com.ecommerce_backend.dto.WishlistRequest;
import com.ecommerce_backend.service.WishlistService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/customer/wishlist")
public class WishlistController {

    private final WishlistService wishlistService;

    public WishlistController(WishlistService wishlistService) {
        this.wishlistService = wishlistService;
    }

    @GetMapping
    public ResponseEntity<List<WishlistItemResponse>> getWishlist(Authentication authentication) {
        return ResponseEntity.ok(wishlistService.getWishlist(authentication.getName()));
    }

    @PostMapping("/items")
    public ResponseEntity<List<WishlistItemResponse>> addProduct(
            Authentication authentication,
            @Valid @RequestBody WishlistRequest request) {
        List<WishlistItemResponse> wishlist =
                wishlistService.addProduct(authentication.getName(), request.productId());
        return ResponseEntity.status(HttpStatus.CREATED).body(wishlist);
    }

    @DeleteMapping("/items/{productId}")
    public ResponseEntity<List<WishlistItemResponse>> removeProduct(
            Authentication authentication,
            @PathVariable Long productId) {
        return ResponseEntity.ok(
                wishlistService.removeProduct(authentication.getName(), productId));
    }
}
