package com.ecommerce_backend.dto;

import com.ecommerce_backend.enums.PaymentStatus;

import java.math.BigDecimal;

public record PaymentResponse(
        Long id,
        String razorpayOrderId,
        String razorpayKeyId,
        BigDecimal amount,
        String currency,
        PaymentStatus status
) {
}
