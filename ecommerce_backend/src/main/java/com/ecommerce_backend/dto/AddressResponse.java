package com.ecommerce_backend.dto;

import com.ecommerce_backend.enums.AddressType;

public record AddressResponse(
        Long id,
        String fullName,
        String phone,
        String addressLine1,
        String addressLine2,
        String city,
        String state,
        String postalCode,
        String country,
        AddressType addressType,
        boolean defaultAddress
) {
}
