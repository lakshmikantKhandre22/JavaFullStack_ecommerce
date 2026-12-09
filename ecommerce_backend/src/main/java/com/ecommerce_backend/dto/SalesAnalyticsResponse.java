package com.ecommerce_backend.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record SalesAnalyticsResponse(
        LocalDate date,
        long orderCount,
        BigDecimal revenue
) {
}
