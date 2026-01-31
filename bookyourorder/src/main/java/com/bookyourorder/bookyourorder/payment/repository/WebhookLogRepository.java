package com.bookyourorder.bookyourorder.payment.repository;

import com.bookyourorder.bookyourorder.payment.entity.WebhookLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface WebhookLogRepository extends JpaRepository<WebhookLog, Long> {
    
    // Find by Razorpay Order ID
    Optional<WebhookLog> findByRazorpayOrderId(String razorpayOrderId);
    
    // Find by Razorpay Payment ID
    Optional<WebhookLog> findByRazorpayPaymentId(String razorpayPaymentId);
    
    // Find by event type
    List<WebhookLog> findByEvent(String event);
    
    // Find by status
    List<WebhookLog> findByStatus(String status);
    
    // Find failed webhooks
    List<WebhookLog> findByStatusAndVerifiedFalse(String status);
    
    // Find webhooks received in time range
    List<WebhookLog> findByReceivedAtBetween(LocalDateTime start, LocalDateTime end);
}
