package com.ecommerce_backend.dto;

import com.ecommerce_backend.enums.OrderStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record OrderResponse(
        Long id,
        String orderNumber,
        OrderStatus status,
        BigDecimal subtotal,
        BigDecimal deliveryCharge,
        BigDecimal totalAmount,
        AddressResponse deliveryAddress,
        List<OrderItemResponse> items,
        LocalDateTime createdAt
) {
}
