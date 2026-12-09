package com.ecommerce_backend.repository;

import com.ecommerce_backend.entity.Order;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface OrderRepository extends JpaRepository<Order, Long> {
    List<Order> findByUserIdOrderByCreatedAtDesc(Long userId);
    Optional<Order> findByIdAndUserId(Long orderId, Long userId);
    Optional<Order> findByOrderNumber(String orderNumber);
    Optional<Order> findByPaymentId(Long paymentId);
}
