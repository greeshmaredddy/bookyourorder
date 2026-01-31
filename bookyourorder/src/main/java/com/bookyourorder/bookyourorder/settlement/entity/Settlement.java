package com.bookyourorder.bookyourorder.settlement.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "settlements")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Settlement {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false, name = "restaurant_id")
    private Long restaurantId;
    
    // Settlement period
    @Column(nullable = false)
    private LocalDate settlementPeriodStart;
    
    @Column(nullable = false)
    private LocalDate settlementPeriodEnd;
    
    // ===== REVENUE =====
    @Column(nullable = false)
    private Double totalOrderAmount = 0.0; // What restaurant earned (food value)
    
    // ===== FEES COLLECTED FROM CUSTOMERS =====
    @Column(nullable = false)
    private Double platformFeeCollected = 0.0; // 5% of all orders
    
    @Column(nullable = false)
    private Double gatewayFeeCollected = 0.0; // 2% of all orders
    
    // ===== TAXES =====
    @Column(nullable = false)
    private Double restaurantGstAmount = 0.0; // Restaurant's GST on food (5%, 18%, etc.)
    
    @Column(nullable = false)
    private Double feesGstAmount = 0.0; // 18% GST on platform + gateway fees
    
    // ===== FINAL SETTLEMENT AMOUNTS =====
    @Column(nullable = false)
    private Double amountDueToRestaurant = 0.0; // What restaurant receives (totalOrderAmount)
    
    @Column(nullable = false)
    private Double totalGstOwedByRestaurant = 0.0; // What restaurant owes as tax
    
    // ===== SETTLEMENT STATUS =====
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private SettlementStatus status = SettlementStatus.PENDING;
    
    // ===== TIMESTAMPS =====
    @Column(nullable = false, updatable = false)
    private LocalDateTime generatedAt;
    
    @Column
    private LocalDateTime settledAt; // When payment was sent to restaurant
    
    @Column
    private LocalDateTime verifiedAt; // When restaurant confirmed receipt
    
    @Column
    private String notes; // Admin notes
    
    @PrePersist
    protected void onCreate() {
        generatedAt = LocalDateTime.now();
    }
}
