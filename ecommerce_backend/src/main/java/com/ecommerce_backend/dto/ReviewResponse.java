package com.ecommerce_backend.dto;

import java.time.LocalDateTime;

public record ReviewResponse(
        Long id,
        Long productId,
        String customerName,
        Integer rating,
        String comment,
        LocalDateTime createdAt
) {
}
