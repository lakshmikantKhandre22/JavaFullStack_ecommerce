package com.ecommerce_backend.controller;

import com.ecommerce_backend.dto.AddressRequest;
import com.ecommerce_backend.dto.AddressResponse;
import com.ecommerce_backend.service.AddressService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/customer/addresses")
public class AddressController {

    private final AddressService addressService;

    public AddressController(AddressService addressService) {
        this.addressService = addressService;
    }

    @PostMapping
    public ResponseEntity<AddressResponse> addAddress(Authentication authentication,
                                                      @Valid @RequestBody AddressRequest request) {
        AddressResponse response = addressService.addAddress(authentication.getName(), request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    public ResponseEntity<List<AddressResponse>> getAddresses(Authentication authentication) {
        return ResponseEntity.ok(addressService.getAddresses(authentication.getName()));
    }

    @GetMapping("/{addressId}")
    public ResponseEntity<AddressResponse> getAddress(Authentication authentication,
                                                      @PathVariable Long addressId) {
        return ResponseEntity.ok(addressService.getAddress(authentication.getName(), addressId));
    }

    @PutMapping("/{addressId}")
    public ResponseEntity<AddressResponse> updateAddress(Authentication authentication,
                                                         @PathVariable Long addressId,
                                                         @Valid @RequestBody AddressRequest request) {
        return ResponseEntity.ok(addressService.updateAddress(
                authentication.getName(), addressId, request));
    }

    @DeleteMapping("/{addressId}")
    public ResponseEntity<Void> deleteAddress(Authentication authentication,
                                              @PathVariable Long addressId) {
        addressService.deleteAddress(authentication.getName(), addressId);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{addressId}/default")
    public ResponseEntity<AddressResponse> setDefaultAddress(Authentication authentication,
                                                             @PathVariable Long addressId) {
        return ResponseEntity.ok(addressService.setDefaultAddress(
                authentication.getName(), addressId));
    }
}
