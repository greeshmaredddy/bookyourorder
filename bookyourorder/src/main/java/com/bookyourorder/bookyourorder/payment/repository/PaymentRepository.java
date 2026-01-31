package com.bookyourorder.bookyourorder.payment.repository;

import com.bookyourorder.bookyourorder.payment.entity.Payment;
import com.bookyourorder.bookyourorder.payment.entity.PaymentStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface PaymentRepository extends JpaRepository<Payment, Long> {
    
    // Find payment by order ID
    Optional<Payment> findByOrderId(Long orderId);
    
    // Find payment by Razorpay order ID
    Optional<Payment> findByRazorpayOrderId(String razorpayOrderId);
    
    // Find payment by Razorpay payment ID
    Optional<Payment> findByRazorpayPaymentId(String razorpayPaymentId);
    
    // Find all payments for a user
    List<Payment> findByUserId(Long userId);
    
    // Find all payments for a restaurant
    List<Payment> findByRestaurantId(Long restaurantId);
    
    // Find payments by status
    List<Payment> findByStatus(PaymentStatus status);
    
    // Find payments for restaurant by status
    List<Payment> findByRestaurantIdAndStatus(Long restaurantId, PaymentStatus status);
    
    // Find completed payments for restaurant in date range (for settlement)
    @Query("SELECT p FROM Payment p WHERE p.restaurantId = :restaurantId " +
           "AND p.status = :status " +
           "AND CAST(p.paidAt AS DATE) >= :startDate " +
           "AND CAST(p.paidAt AS DATE) <= :endDate " +
           "ORDER BY p.paidAt DESC")
    List<Payment> findByRestaurantIdAndStatusAndDateRange(
        @Param("restaurantId") Long restaurantId,
        @Param("status") PaymentStatus status,
        @Param("startDate") LocalDate startDate,
        @Param("endDate") LocalDate endDate
    );
}
