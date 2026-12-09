package com.ecommerce_backend.dto;

import java.util.List;

public record ProductRatingResponse(
        double averageRating,
        long reviewCount,
        List<ReviewResponse> reviews
) {
}
