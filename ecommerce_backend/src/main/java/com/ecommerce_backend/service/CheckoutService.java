package com.ecommerce_backend.service;

import com.ecommerce_backend.dto.AddressResponse;
import com.ecommerce_backend.dto.CartItemResponse;
import com.ecommerce_backend.dto.CheckoutRequest;
import com.ecommerce_backend.dto.CheckoutResponse;
import com.ecommerce_backend.entity.Address;
import com.ecommerce_backend.entity.Cart;
import com.ecommerce_backend.entity.CartItem;
import com.ecommerce_backend.entity.Product;
import com.ecommerce_backend.entity.User;
import com.ecommerce_backend.exception.ResourceNotFoundException;
import com.ecommerce_backend.repository.AddressRepository;
import com.ecommerce_backend.repository.CartRepository;
import com.ecommerce_backend.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class CheckoutService {

    private static final BigDecimal FREE_DELIVERY_LIMIT = new BigDecimal("1000");
    private static final BigDecimal DELIVERY_CHARGE = new BigDecimal("100");

    private final CartRepository cartRepository;
    private final AddressRepository addressRepository;
    private final UserRepository userRepository;

    public CheckoutService(CartRepository cartRepository,
                           AddressRepository addressRepository,
                           UserRepository userRepository) {
        this.cartRepository = cartRepository;
        this.addressRepository = addressRepository;
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public CheckoutResponse createSummary(String email, CheckoutRequest request) {
        User user = findUser(email);

        Address address = addressRepository.findByIdAndUserId(request.addressId(), user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Delivery address not found for this customer."));

        Cart cart = cartRepository.findByUserId(user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Cart is empty."));

        if (cart.getItems().isEmpty()) {
            throw new IllegalArgumentException("Cart is empty.");
        }

        List<CartItemResponse> items = cart.getItems().stream()
                .map(this::validateAndMapItem)
                .toList();

        BigDecimal subtotal = items.stream()
                .map(CartItemResponse::subtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal deliveryCharge = subtotal.compareTo(FREE_DELIVERY_LIMIT) >= 0
                ? BigDecimal.ZERO
                : DELIVERY_CHARGE;

        return new CheckoutResponse(
                toAddressResponse(address),
                items,
                subtotal,
                deliveryCharge,
                subtotal.add(deliveryCharge)
        );
    }

    private CartItemResponse validateAndMapItem(CartItem item) {
        Product product = item.getProduct();

        if (!product.isActive()) {
            throw new IllegalArgumentException("Product is unavailable: " + product.getName());
        }

        if (item.getQuantity() > product.getStockQuantity()) {
            throw new IllegalArgumentException("Insufficient stock for: " + product.getName());
        }

        BigDecimal subtotal = product.getPrice()
                .multiply(BigDecimal.valueOf(item.getQuantity()));

        return new CartItemResponse(
                item.getId(),
                product.getId(),
                product.getName(),
                item.getQuantity(),
                product.getPrice(),
                subtotal
        );
    }

    private User findUser(String email) {
        return userRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new ResourceNotFoundException("Authenticated customer not found."));
    }

    private AddressResponse toAddressResponse(Address address) {
        return new AddressResponse(
                address.getId(), address.getFullName(), address.getPhone(),
                address.getAddressLine1(), address.getAddressLine2(), address.getCity(),
                address.getState(), address.getPostalCode(), address.getCountry(),
                address.getAddressType(), address.isDefaultAddress()
        );
    }
}
