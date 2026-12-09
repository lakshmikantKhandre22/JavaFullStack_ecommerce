package com.ecommerce_backend.dto;

import java.math.BigDecimal;

public record WishlistItemResponse(
        Long id,
        Long productId,
        String productName,
        String productSlug,
        BigDecimal price,
        boolean active
) {
}
