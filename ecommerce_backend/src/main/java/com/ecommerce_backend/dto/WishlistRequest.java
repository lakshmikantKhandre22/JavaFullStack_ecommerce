package com.ecommerce_backend.dto;

import jakarta.validation.constraints.NotNull;

public record WishlistRequest(
        @NotNull Long productId
) {
}
