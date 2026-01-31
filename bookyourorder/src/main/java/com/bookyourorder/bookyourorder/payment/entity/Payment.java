package com.bookyourorder.bookyourorder.payment.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Entity
@Table(name = "payments")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Payment {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    // ===== Order Link =====
    @Column(nullable = false)
    private Long orderId;
    
    @Column(nullable = false)
    private Long restaurantId;
    
    @Column(nullable = false)
    private Long userId;
    
    // ===== Payment Amount =====
    @Column(nullable = false)
    private Double orderSubtotal;        // Order subtotal (after discount)
    
    @Column(nullable = false)
    private Double platformFee;          // Platform charges (5%)
    
    @Column(nullable = false)
    private Double gatewayCost;          // Razorpay charges (2%)
    
    @Column(nullable = false)
    private Double totalAmount;          // What customer pays = subtotal + fees
    
    @Column(nullable = false)
    private Double restaurantAmount;     // What restaurant receives (= orderSubtotal)
    
    @Column
    private Double restaurantGST;        // GST paid by restaurant on order subtotal
    
    // ===== Payment Details =====
    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private PaymentMethod paymentMethod;
    
    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private PaymentStatus status = PaymentStatus.PENDING;
    
    // ===== Razorpay Integration =====
    @Column(nullable = false, unique = true)
    private String razorpayOrderId;      // Razorpay order ID
    
    @Column
    private String razorpayPaymentId;    // Razorpay payment ID (after payment)
    
    @Column
    private String razorpaySignature;    // Signature for verification
    
    // ===== Refund =====
    @Column
    private String refundId;             // Razorpay refund ID
    
    @Column
    private Double refundAmount;
    
    @Column
    private LocalDateTime refundedAt;
    
    @Column
    private String refundReason;
    
    // ===== Timestamps =====
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();
    
    @Column(nullable = false)
    private LocalDateTime updatedAt = LocalDateTime.now();
    
    @Column
    private LocalDateTime paidAt;        // When payment was completed
    
    // ===== Error Handling =====
    @Column
    private String failureReason;        // If payment failed
    
    @Column
    private Integer failureCode;         // Error code from gateway
}
