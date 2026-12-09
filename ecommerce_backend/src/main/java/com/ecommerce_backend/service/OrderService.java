package com.ecommerce_backend.service;

import com.ecommerce_backend.dto.AddressResponse;
import com.ecommerce_backend.dto.OrderItemResponse;
import com.ecommerce_backend.dto.OrderResponse;
import com.ecommerce_backend.dto.PlaceOrderRequest;
import com.ecommerce_backend.entity.Address;
import com.ecommerce_backend.entity.Cart;
import com.ecommerce_backend.entity.CartItem;
import com.ecommerce_backend.entity.Order;
import com.ecommerce_backend.entity.OrderItem;
import com.ecommerce_backend.entity.Payment;
import com.ecommerce_backend.entity.User;
import com.ecommerce_backend.enums.OrderStatus;
import com.ecommerce_backend.enums.PaymentStatus;
import com.ecommerce_backend.exception.InvalidCredentialsException;
import com.ecommerce_backend.exception.ResourceNotFoundException;
import com.ecommerce_backend.repository.AddressRepository;
import com.ecommerce_backend.repository.CartRepository;
import com.ecommerce_backend.repository.OrderRepository;
import com.ecommerce_backend.repository.ProductRepository;
import com.ecommerce_backend.repository.PaymentRepository;
import com.ecommerce_backend.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final PaymentRepository paymentRepository;
    private final CartRepository cartRepository;
    private final AddressRepository addressRepository;
    private final UserRepository userRepository;
    private final ProductRepository productRepository;

    public OrderService(OrderRepository orderRepository,
                        PaymentRepository paymentRepository,
                        CartRepository cartRepository,
                        AddressRepository addressRepository,
                        UserRepository userRepository,
                        ProductRepository productRepository) {
        this.orderRepository = orderRepository;
        this.paymentRepository = paymentRepository;
        this.cartRepository = cartRepository;
        this.addressRepository = addressRepository;
        this.userRepository = userRepository;
        this.productRepository = productRepository;
    }

    @Transactional
    public OrderResponse placeOrder(String email, PlaceOrderRequest request) {
        User user = findUser(email);

        Payment payment = paymentRepository.findByRazorpayOrderId(request.razorpayOrderId())
                .orElseThrow(() -> new ResourceNotFoundException("Payment order not found."));

        if (!payment.getUser().getId().equals(user.getId())) {
            throw new InvalidCredentialsException("Payment does not belong to this customer.");
        }
        if (payment.getStatus() != PaymentStatus.SUCCESS) {
            throw new IllegalArgumentException("Payment must be verified successfully before placing an order.");
        }

        if (orderRepository.findByPaymentId(payment.getId()).isPresent()) {
            throw new IllegalArgumentException("An order has already been placed for this payment.");
        }

        Cart cart = cartRepository.findByUserId(user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Cart is empty."));
        if (cart.getItems().isEmpty()) {
            throw new IllegalArgumentException("Cart is empty.");
        }

        Address address = addressRepository.findByIdAndUserId(request.addressId(), user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Delivery address not found."));

        BigDecimal subtotal = BigDecimal.ZERO;
        for (CartItem item : cart.getItems()) {
            var lockedProduct = productRepository.findByIdForUpdate(item.getProduct().getId())
                    .orElseThrow(() -> new ResourceNotFoundException("Product not found: " + item.getProduct().getName()));

            if (!lockedProduct.isActive()) {
                throw new IllegalArgumentException("Product is unavailable: " + lockedProduct.getName());
            }
            if (item.getQuantity() > lockedProduct.getStockQuantity()) {
                throw new IllegalArgumentException("Insufficient stock for: " + lockedProduct.getName());
            }

            subtotal = subtotal.add(lockedProduct.getPrice()
                    .multiply(BigDecimal.valueOf(item.getQuantity())));
        }

        BigDecimal deliveryCharge = subtotal.compareTo(new BigDecimal("1000")) >= 0
                ? BigDecimal.ZERO
                : new BigDecimal("100");

        if (payment.getAmount().compareTo(subtotal.add(deliveryCharge)) != 0) {
            throw new IllegalArgumentException("Payment amount does not match the current checkout total.");
        }

        Order order = new Order();
        order.setOrderDetails(
                generateOrderNumber(), user, payment, subtotal,
                deliveryCharge, subtotal.add(deliveryCharge), address);

        for (CartItem cartItem : cart.getItems()) {
            var lockedProduct = productRepository.findByIdForUpdate(cartItem.getProduct().getId())
                    .orElseThrow(() -> new ResourceNotFoundException("Product not found: " + cartItem.getProduct().getName()));

            if (cartItem.getQuantity() > lockedProduct.getStockQuantity()) {
                throw new IllegalArgumentException("Insufficient stock for: " + lockedProduct.getName());
            }

            lockedProduct.reduceStock(cartItem.getQuantity());
            productRepository.save(lockedProduct);
            order.getItems().add(new OrderItem(order, lockedProduct, cartItem.getQuantity()));
        }

        Order savedOrder = orderRepository.save(order);
        cart.getItems().clear();
        cartRepository.save(cart);
        return toResponse(savedOrder);
    }

    @Transactional(readOnly = true)
    public List<OrderResponse> getCustomerOrders(String email) {
        User user = findUser(email);
        return orderRepository.findByUserIdOrderByCreatedAtDesc(user.getId()).stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public OrderResponse getCustomerOrder(String email, Long orderId) {
        User user = findUser(email);
        Order order = orderRepository.findByIdAndUserId(orderId, user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Order not found."));
        return toResponse(order);
    }

    @Transactional
    public OrderResponse cancelCustomerOrder(String email, Long orderId) {
        User user = findUser(email);
        Order order = orderRepository.findByIdAndUserId(orderId, user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Order not found."));

        if (order.getStatus() == OrderStatus.SHIPPED
                || order.getStatus() == OrderStatus.DELIVERED
                || order.getStatus() == OrderStatus.CANCELLED) {
            throw new IllegalArgumentException("This order cannot be cancelled.");
        }

        for (OrderItem item : order.getItems()) {
            if (item.getProduct() != null) {
                var lockedProduct = productRepository.findByIdForUpdate(item.getProduct().getId())
                        .orElseThrow(() -> new ResourceNotFoundException("Product not found."));
                lockedProduct.restoreStock(item.getQuantity());
                productRepository.save(lockedProduct);
            }
        }

        order.setStatus(OrderStatus.CANCELLED);
        return toResponse(orderRepository.save(order));
    }

    @Transactional(readOnly = true)
    public List<OrderResponse> getAllOrders() {
        return orderRepository.findAll().stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public OrderResponse updateOrderStatus(Long orderId, OrderStatus status) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with id: " + orderId));

        if (order.getStatus() == OrderStatus.CANCELLED) {
            throw new IllegalArgumentException("Cancelled orders cannot be updated.");
        }

        if (status == OrderStatus.CANCELLED) {
            for (OrderItem item : order.getItems()) {
                if (item.getProduct() != null) {
                    var lockedProduct = productRepository.findByIdForUpdate(item.getProduct().getId())
                            .orElseThrow(() -> new ResourceNotFoundException("Product not found."));
                    lockedProduct.restoreStock(item.getQuantity());
                    productRepository.save(lockedProduct);
                }
            }
        }

        order.setStatus(status);
        return toResponse(orderRepository.save(order));
    }

    private String generateOrderNumber() {
        String date = LocalDate.now().format(DateTimeFormatter.BASIC_ISO_DATE);
        return "ORD-" + date + "-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }

    private User findUser(String email) {
        return userRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new ResourceNotFoundException("Authenticated customer not found."));
    }

    private OrderResponse toResponse(Order order) {
        AddressResponse address = new AddressResponse(
                null,
                order.getDeliveryFullName(),
                order.getDeliveryPhone(),
                order.getDeliveryAddressLine1(),
                order.getDeliveryAddressLine2(),
                order.getDeliveryCity(),
                order.getDeliveryState(),
                order.getDeliveryPostalCode(),
                order.getDeliveryCountry(),
                com.ecommerce_backend.enums.AddressType.SHIPPING,
                false
        );

        List<OrderItemResponse> items = order.getItems().stream()
                .map(item -> new OrderItemResponse(
                        item.getId(),
                        item.getProduct() == null ? null : item.getProduct().getId(),
                        item.getProductName(),
                        item.getUnitPrice(),
                        item.getQuantity(),
                        item.getSubtotal()))
                .toList();

        return new OrderResponse(
                order.getId(), order.getOrderNumber(), order.getStatus(),
                order.getSubtotal(), order.getDeliveryCharge(), order.getTotalAmount(),
                address, items, order.getCreatedAt()
        );
    }
}
