package com.ecommerce_backend.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api")
public class AuthorizationTestController {

    @GetMapping("/customer/profile")
    public ResponseEntity<Map<String, String>> customerProfile(Authentication authentication) {
        return ResponseEntity.ok(Map.of(
                "message", "Customer endpoint accessed",
                "username", authentication.getName()
        ));
    }


    @GetMapping("/test/admin")
    public ResponseEntity<Map<String, String>> adminDashboard(Authentication authentication) {
        return ResponseEntity.ok(Map.of(
                "message", "Admin endpoint accessed",
                "username", authentication.getName()
        ));
    }
}
