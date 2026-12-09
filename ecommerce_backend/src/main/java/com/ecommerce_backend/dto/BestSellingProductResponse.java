package com.ecommerce_backend.dto;

import java.math.BigDecimal;

public record BestSellingProductResponse(
        Long productId,
        String productName,
        Long quantitySold,
        BigDecimal revenue
) {
}
