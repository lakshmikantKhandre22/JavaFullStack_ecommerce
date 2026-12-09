package com.ecommerce_backend.service;

import com.ecommerce_backend.dto.AddressResponse;
import com.ecommerce_backend.dto.BestSellingProductResponse;
import com.ecommerce_backend.dto.DashboardResponse;
import com.ecommerce_backend.dto.OrderItemResponse;
import com.ecommerce_backend.dto.OrderResponse;
import com.ecommerce_backend.dto.SalesAnalyticsResponse;
import com.ecommerce_backend.entity.Order;
import com.ecommerce_backend.entity.OrderItem;
import com.ecommerce_backend.enums.AddressType;
import com.ecommerce_backend.enums.OrderStatus;
import com.ecommerce_backend.repository.OrderRepository;
import com.ecommerce_backend.repository.ProductRepository;
import com.ecommerce_backend.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class DashboardService {

    private final UserRepository userRepository;
    private final ProductRepository productRepository;
    private final OrderRepository orderRepository;

    public DashboardService(UserRepository userRepository,
                            ProductRepository productRepository,
                            OrderRepository orderRepository) {
        this.userRepository = userRepository;
        this.productRepository = productRepository;
        this.orderRepository = orderRepository;
    }

    @Transactional(readOnly = true)
    public DashboardResponse getDashboard() {
        List<Order> allOrders = orderRepository.findAll();
        List<Order> paidOrders = allOrders.stream()
                .filter(order -> order.getStatus() != OrderStatus.CANCELLED)
                .toList();

        BigDecimal totalRevenue = paidOrders.stream()
                .map(Order::getTotalAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        List<OrderResponse> recentOrders = allOrders.stream()
                .sorted(Comparator.comparing(Order::getCreatedAt).reversed())
                .limit(5)
                .map(this::toOrderResponse)
                .toList();

        Map<Long, BestSellingProductResponse> bestSellingMap = new LinkedHashMap<>();

        for (Order order : paidOrders) {
            for (OrderItem item : order.getItems()) {
                if (item.getProduct() == null) continue;

                Long productId = item.getProduct().getId();
                String productName = item.getProductName();
                BestSellingProductResponse existing = bestSellingMap.get(productId);

                long quantity = (existing == null ? 0 : existing.quantitySold()) + item.getQuantity();
                BigDecimal revenue = (existing == null ? BigDecimal.ZERO : existing.revenue())
                        .add(item.getSubtotal());

                bestSellingMap.put(productId,
                        new BestSellingProductResponse(productId, productName, quantity, revenue));
            }
        }

        List<BestSellingProductResponse> bestSellingProducts = bestSellingMap.values().stream()
                .sorted(Comparator.comparing(BestSellingProductResponse::quantitySold).reversed())
                .limit(5)
                .toList();

        Map<LocalDate, SalesAnalyticsResponse> salesMap = new LinkedHashMap<>();
        for (Order order : paidOrders) {
            LocalDate date = order.getCreatedAt().toLocalDate();
            SalesAnalyticsResponse existing = salesMap.get(date);

            long count = (existing == null ? 0 : existing.orderCount()) + 1;
            BigDecimal revenue = (existing == null ? BigDecimal.ZERO : existing.revenue())
                    .add(order.getTotalAmount());

            salesMap.put(date, new SalesAnalyticsResponse(date, count, revenue));
        }

        List<SalesAnalyticsResponse> salesAnalytics = new ArrayList<>(salesMap.values());
        salesAnalytics.sort(Comparator.comparing(SalesAnalyticsResponse::date));

        return new DashboardResponse(
                userRepository.count(),
                productRepository.count(),
                allOrders.size(),
                totalRevenue,
                recentOrders,
                bestSellingProducts,
                salesAnalytics
        );
    }

    private OrderResponse toOrderResponse(Order order) {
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
                AddressType.SHIPPING,
                false
        );

        List<OrderItemResponse> items = order.getItems().stream()
                .map(item -> new OrderItemResponse(
                        item.getId(),
                        item.getProduct() == null ? null : item.getProduct().getId(),
                        item.getProductName(),
                        item.getUnitPrice(),
                        item.getQuantity(),
                        item.getSubtotal()
                ))
                .toList();

        return new OrderResponse(
                order.getId(),
                order.getOrderNumber(),
                order.getStatus(),
                order.getSubtotal(),
                order.getDeliveryCharge(),
                order.getTotalAmount(),
                address,
                items,
                order.getCreatedAt()
        );
    }
}
