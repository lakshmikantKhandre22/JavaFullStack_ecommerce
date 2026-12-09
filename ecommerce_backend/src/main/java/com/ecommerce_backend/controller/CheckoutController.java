package com.ecommerce_backend.controller;

import com.ecommerce_backend.dto.CheckoutRequest;
import com.ecommerce_backend.dto.CheckoutResponse;
import com.ecommerce_backend.service.CheckoutService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/customer/checkout")
public class CheckoutController {

    private final CheckoutService checkoutService;

    public CheckoutController(CheckoutService checkoutService) {
        this.checkoutService = checkoutService;
    }

    @PostMapping("/summary")
    public ResponseEntity<CheckoutResponse> createSummary(
            Authentication authentication,
            @Valid @RequestBody CheckoutRequest request) {
        CheckoutResponse response = checkoutService.createSummary(
                authentication.getName(), request);
        return ResponseEntity.ok(response);
    }
}
