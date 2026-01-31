package com.bookyourorder.bookyourorder.order.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "order_items")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class OrderItem {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    // ===== Order Reference =====
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id", nullable = false)
    private Order order;
    
    @Column(nullable = false, name = "order_id", insertable = false, updatable = false)
    private Long orderId;
    
    // ===== Item Reference =====
    @Column(nullable = false, name = "menu_item_id")
    private Long menuItemId;
    
    @Column(nullable = false, length = 100)
    private String menuItemName; // Stored for history purposes
    
    // ===== Quantity & Price =====
    @Column(nullable = false)
    private Integer quantity;
    
    @Column(nullable = false)
    private Double unitPrice; // Price at time of order
    
    @Column(nullable = false)
    private Double subtotal; // unitPrice * quantity
    
    // ===== Discount =====
    @Column(nullable = false)
    private Double discountPercentage = 0.0; // Percentage discount (0-100)
    
    @Column(nullable = false)
    private Double discountAmount = 0.0; // Calculated: subtotal * (discountPercentage / 100)
    
    @Column(nullable = false)
    private Double total; // subtotal - discountAmount
    
    // ===== Item Notes =====
    @Column(columnDefinition = "TEXT")
    private String specialInstructions; // Special requests for this item
}
