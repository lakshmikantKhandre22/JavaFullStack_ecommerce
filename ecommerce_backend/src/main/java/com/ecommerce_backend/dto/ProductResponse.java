package com.ecommerce_backend.dto;

import java.math.BigDecimal;

public record ProductResponse(
        Long id,
        String name,
        String slug,
        String description,
        String imageUrl,
        BigDecimal price,
        Integer stockQuantity,
        boolean active,
        CategoryResponse category
) {
}
