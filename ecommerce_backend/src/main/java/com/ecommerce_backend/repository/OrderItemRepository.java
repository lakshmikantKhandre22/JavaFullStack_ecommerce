package com.ecommerce_backend.repository;

import com.ecommerce_backend.entity.OrderItem;
import com.ecommerce_backend.enums.OrderStatus;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {
    boolean existsByOrderUserIdAndProductIdAndOrderStatus(
            Long userId, Long productId, OrderStatus status);
}
