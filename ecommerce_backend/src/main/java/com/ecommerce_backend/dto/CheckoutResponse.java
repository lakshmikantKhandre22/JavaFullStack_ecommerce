package com.ecommerce_backend.dto;

import java.math.BigDecimal;
import java.util.List;

public record CheckoutResponse(
        AddressResponse deliveryAddress,
        List<CartItemResponse> items,
        BigDecimal subtotal,
        BigDecimal deliveryCharge,
        BigDecimal grandTotal
) {
}
