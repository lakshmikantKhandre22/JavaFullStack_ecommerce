package com.ecommerce_backend.service;

import com.ecommerce_backend.dto.CartItemRequest;
import com.ecommerce_backend.dto.CartItemResponse;
import com.ecommerce_backend.dto.CartResponse;
import com.ecommerce_backend.entity.Cart;
import com.ecommerce_backend.entity.CartItem;
import com.ecommerce_backend.entity.Product;
import com.ecommerce_backend.entity.User;
import com.ecommerce_backend.exception.ResourceNotFoundException;
import com.ecommerce_backend.repository.CartItemRepository;
import com.ecommerce_backend.repository.CartRepository;
import com.ecommerce_backend.repository.ProductRepository;
import com.ecommerce_backend.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class CartService {

    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;

    public CartService(CartRepository cartRepository,
                       CartItemRepository cartItemRepository,
                       ProductRepository productRepository,
                       UserRepository userRepository) {
        this.cartRepository = cartRepository;
        this.cartItemRepository = cartItemRepository;
        this.productRepository = productRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public CartResponse addItem(String email, CartItemRequest request) {
        User user = findUser(email);
        Cart cart = getOrCreateCart(user);
        Product product = findAvailableProduct(request.productId());

        validateQuantity(product, request.quantity());

        CartItem item = cartItemRepository
                .findByCartIdAndProductId(cart.getId(), product.getId())
                .orElseGet(() -> new CartItem(cart, product, 0));

        int newQuantity = item.getId() == null
                ? request.quantity()
                : item.getQuantity() + request.quantity();

        validateQuantity(product, newQuantity);
        item.setQuantity(newQuantity);
        cartItemRepository.save(item);

        return getCart(email);
    }

    @Transactional
    public CartResponse updateQuantity(String email, Long cartItemId, Integer quantity) {
        Cart cart = getCartByUserEmail(email);
        CartItem item = cartItemRepository.findById(cartItemId)
                .orElseThrow(() -> new ResourceNotFoundException("Cart item not found with id: " + cartItemId));

        if (!item.getCart().getId().equals(cart.getId())) {
            throw new ResourceNotFoundException("Cart item not found for this customer.");
        }

        validateQuantity(item.getProduct(), quantity);
        item.setQuantity(quantity);
        cartItemRepository.save(item);

        return getCart(email);
    }

    @Transactional
    public void removeItem(String email, Long cartItemId) {
        Cart cart = getCartByUserEmail(email);
        CartItem item = cartItemRepository.findById(cartItemId)
                .orElseThrow(() -> new ResourceNotFoundException("Cart item not found with id: " + cartItemId));

        if (!item.getCart().getId().equals(cart.getId())) {
            throw new ResourceNotFoundException("Cart item not found for this customer.");
        }

        cartItemRepository.delete(item);
    }

    @Transactional(readOnly = true)
    public CartResponse getCart(String email) {
        User user = findUser(email);
        Cart cart = cartRepository.findByUserId(user.getId()).orElse(null);

        if (cart == null) {
            return new CartResponse(null, List.of(), BigDecimal.ZERO);
        }

        List<CartItemResponse> items = cart.getItems().stream()
                .filter(item -> item.getProduct().isActive())
                .map(this::toItemResponse)
                .toList();

        BigDecimal total = items.stream()
                .map(CartItemResponse::subtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return new CartResponse(cart.getId(), items, total);
    }

    private Cart getCartByUserEmail(String email) {
        User user = findUser(email);
        return cartRepository.findByUserId(user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Cart not found for this customer."));
    }

    private Cart getOrCreateCart(User user) {
        return cartRepository.findByUserId(user.getId())
                .orElseGet(() -> cartRepository.save(new Cart(user)));
    }

    private User findUser(String email) {
        return userRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new ResourceNotFoundException("Authenticated customer not found."));
    }

    private Product findAvailableProduct(Long productId) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + productId));

        if (!product.isActive()) {
            throw new IllegalArgumentException("Product is not available.");
        }

        return product;
    }

    private void validateQuantity(Product product, Integer quantity) {
        if (quantity == null || quantity < 1) {
            throw new IllegalArgumentException("Quantity must be at least 1.");
        }
        if (quantity > product.getStockQuantity()) {
            throw new IllegalArgumentException("Requested quantity exceeds available stock.");
        }
    }

    private CartItemResponse toItemResponse(CartItem item) {
        Product product = item.getProduct();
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
}
