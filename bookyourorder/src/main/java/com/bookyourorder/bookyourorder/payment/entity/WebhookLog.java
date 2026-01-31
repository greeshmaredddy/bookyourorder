package com.bookyourorder.bookyourorder.payment.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Entity
@Table(name = "webhook_logs")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class WebhookLog {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false, length = 100)
    private String event; // payment.authorized, payment.failed, etc.
    
    @Column(length = 50)
    private String razorpayOrderId;
    
    @Column(length = 50)
    private String razorpayPaymentId;
    
    @Column(columnDefinition = "LONGTEXT")
    private String payload; // Full webhook payload
    
    @Column(length = 255)
    private String signature;
    
    @Column(nullable = false)
    private Boolean verified = false; // Signature verified?
    
    @Column(nullable = false, length = 50)
    private String status; // PROCESSED, FAILED, PENDING
    
    @Column(columnDefinition = "TEXT")
    private String errorMessage; // If failed, why?
    
    @Column(nullable = false, updatable = false)
    private LocalDateTime receivedAt;
    
    @Column
    private LocalDateTime processedAt;
    
    @PrePersist
    protected void onCreate() {
        receivedAt = LocalDateTime.now();
    }
}
