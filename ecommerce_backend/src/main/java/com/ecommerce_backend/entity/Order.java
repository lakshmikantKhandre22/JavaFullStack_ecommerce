package com.ecommerce_backend.entity;

import com.ecommerce_backend.enums.OrderStatus;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "orders")
public class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "order_number", nullable = false, unique = true, length = 40)
    private String orderNumber;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "payment_id", nullable = false, unique = true)
    private Payment payment;

    @Column(name = "subtotal", nullable = false, precision = 19, scale = 2)
    private BigDecimal subtotal;

    @Column(name = "delivery_charge", nullable = false, precision = 19, scale = 2)
    private BigDecimal deliveryCharge;

    @Column(name = "total_amount", nullable = false, precision = 19, scale = 2)
    private BigDecimal totalAmount;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private OrderStatus status = OrderStatus.CONFIRMED;

    @Column(name = "delivery_full_name", nullable = false, length = 100)
    private String deliveryFullName;

    @Column(name = "delivery_phone", nullable = false, length = 20)
    private String deliveryPhone;

    @Column(name = "delivery_address_line1", nullable = false, length = 255)
    private String deliveryAddressLine1;

    @Column(name = "delivery_address_line2", length = 255)
    private String deliveryAddressLine2;

    @Column(name = "delivery_city", nullable = false, length = 100)
    private String deliveryCity;

    @Column(name = "delivery_state", nullable = false, length = 100)
    private String deliveryState;

    @Column(name = "delivery_postal_code", nullable = false, length = 20)
    private String deliveryPostalCode;

    @Column(name = "delivery_country", nullable = false, length = 100)
    private String deliveryCountry;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<OrderItem> items = new ArrayList<>();

    public Order() {
    }

    public void setOrderDetails(String orderNumber, User user, Payment payment,
                                BigDecimal subtotal, BigDecimal deliveryCharge,
                                BigDecimal totalAmount, Address address) {
        this.orderNumber = orderNumber;
        this.user = user;
        this.payment = payment;
        this.subtotal = subtotal;
        this.deliveryCharge = deliveryCharge;
        this.totalAmount = totalAmount;
        this.deliveryFullName = address.getFullName();
        this.deliveryPhone = address.getPhone();
        this.deliveryAddressLine1 = address.getAddressLine1();
        this.deliveryAddressLine2 = address.getAddressLine2();
        this.deliveryCity = address.getCity();
        this.deliveryState = address.getState();
        this.deliveryPostalCode = address.getPostalCode();
        this.deliveryCountry = address.getCountry();
    }

    public Long getId() { return id; }
    public String getOrderNumber() { return orderNumber; }
    public User getUser() { return user; }
    public Payment getPayment() { return payment; }
    public BigDecimal getSubtotal() { return subtotal; }
    public BigDecimal getDeliveryCharge() { return deliveryCharge; }
    public BigDecimal getTotalAmount() { return totalAmount; }
    public OrderStatus getStatus() { return status; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public String getDeliveryFullName() { return deliveryFullName; }
    public String getDeliveryPhone() { return deliveryPhone; }
    public String getDeliveryAddressLine1() { return deliveryAddressLine1; }
    public String getDeliveryAddressLine2() { return deliveryAddressLine2; }
    public String getDeliveryCity() { return deliveryCity; }
    public String getDeliveryState() { return deliveryState; }
    public String getDeliveryPostalCode() { return deliveryPostalCode; }
    public String getDeliveryCountry() { return deliveryCountry; }
    public List<OrderItem> getItems() { return items; }

    public void setStatus(OrderStatus status) { this.status = status; }

}
