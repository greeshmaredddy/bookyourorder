package com.bookyourorder.bookyourorder.order.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "orders")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Order {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    // ===== Order References =====
    @Column(nullable = false, name = "restaurant_id")
    private Long restaurantId;
    
    @Column(nullable = false, name = "user_id")
    private Long userId;
    
    // ===== Order Details =====
    @Column(nullable = false, unique = true, length = 50)
    private String orderNumber;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private OrderStatus status = OrderStatus.ACCEPTED;
    
    // ===== Price Calculation =====
    @Column(nullable = false)
    private Double subtotal = 0.0; // Sum of (item_price * quantity)
    
    @Column(nullable = false)
    private Double totalDiscount = 0.0; // Sum of discounts applied
    
    @Column(nullable = false)
    private Double totalAmount = 0.0; // subtotal - totalDiscount
    
    // ===== Fee Calculation (Calculated at order creation) =====
    @Column(nullable = false)
    private Double platformFee = 0.0; // 5% of order amount
    
    @Column(nullable = false)
    private Double gatewayFee = 0.0; // 2% of order amount
    
    @Column(nullable = false)
    private Double feesGst = 0.0; // 18% GST on (platformFee + gatewayFee)
    
    @Column(nullable = false)
    private Double restaurantGst = 0.0; // Restaurant's GST percentage on order amount
    
    @Column(nullable = false)
    private Double customerTotal = 0.0; // totalAmount + platformFee + gatewayFee + feesGst (what customer pays)
    
    // ===== Waiter Notes =====
    @Column(columnDefinition = "TEXT")
    private String waiterNotes; // For extras/recommendations/special requests
    
    @Column(columnDefinition = "TEXT")
    private String adminNotes; // For admin comments
    
    // ===== Timestamps =====
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();
    
    @Column(nullable = false)
    private LocalDateTime updatedAt = LocalDateTime.now();
    
    @Column
    private LocalDateTime completedAt;
    
    // ===== Order Items =====
    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<OrderItem> items;
    
    // ===== Audit Info =====
    @Column(name = "updated_by_admin_id")
    private Long updatedByAdminId; // ID of admin who last updated status
    
    @Column
    private LocalDateTime lastStatusUpdateTime;
}
