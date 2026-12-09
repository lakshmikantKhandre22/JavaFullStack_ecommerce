package com.ecommerce_backend.controller;

import com.ecommerce_backend.dto.ProductRatingResponse;
import com.ecommerce_backend.dto.ReviewRequest;
import com.ecommerce_backend.dto.ReviewResponse;
import com.ecommerce_backend.service.ReviewService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class ReviewController {

    private final ReviewService reviewService;

    public ReviewController(ReviewService reviewService) {
        this.reviewService = reviewService;
    }

    @GetMapping("/products/{productId}/reviews")
    public ResponseEntity<ProductRatingResponse> getReviews(@PathVariable Long productId) {
        return ResponseEntity.ok(reviewService.getProductReviews(productId));
    }

    @PostMapping("/customer/products/{productId}/reviews")
    public ResponseEntity<ReviewResponse> addReview(Authentication authentication,
                                                    @PathVariable Long productId,
                                                    @Valid @RequestBody ReviewRequest request) {
        ReviewResponse response = reviewService.addReview(
                authentication.getName(), productId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PutMapping("/customer/products/{productId}/reviews")
    public ResponseEntity<ReviewResponse> updateReview(Authentication authentication,
                                                       @PathVariable Long productId,
                                                       @Valid @RequestBody ReviewRequest request) {
        return ResponseEntity.ok(reviewService.updateReview(
                authentication.getName(), productId, request));
    }

    @DeleteMapping("/customer/products/{productId}/reviews")
    public ResponseEntity<Void> deleteReview(Authentication authentication,
                                             @PathVariable Long productId) {
        reviewService.deleteReview(authentication.getName(), productId);
        return ResponseEntity.noContent().build();
    }
}
