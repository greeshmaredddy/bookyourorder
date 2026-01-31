package com.bookyourorder.bookyourorder.payment.service;

import com.bookyourorder.bookyourorder.order.entity.Order;
import com.bookyourorder.bookyourorder.order.entity.OrderStatus;
import com.bookyourorder.bookyourorder.order.repository.OrderRepository;
import com.bookyourorder.bookyourorder.payment.config.RazorpayConfig;
import com.bookyourorder.bookyourorder.payment.dto.InitiatePaymentRequest;
import com.bookyourorder.bookyourorder.payment.dto.PaymentResponseDTO;
import com.bookyourorder.bookyourorder.payment.dto.VerifyPaymentRequest;
import com.bookyourorder.bookyourorder.payment.entity.Payment;
import com.bookyourorder.bookyourorder.payment.entity.PaymentMethod;
import com.bookyourorder.bookyourorder.payment.entity.PaymentStatus;
import com.bookyourorder.bookyourorder.payment.repository.PaymentRepository;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.time.LocalDateTime;
import java.util.HexFormat;

@Service
public class PaymentService {
    
    @Autowired
    private PaymentRepository paymentRepository;
    
    @Autowired
    private OrderRepository orderRepository;
    
    @Autowired
    private RazorpayConfig razorpayConfig;
    
    /**
     * Initiate payment - Create Razorpay order and Payment record
     * 
     * Flow:
     * 1. Order Subtotal (after discount) = ₹450
     * 2. Platform Fee (5%) = ₹22.50
     * 3. Gateway Cost (2%) = ₹9.00
     * 4. Customer Pays = ₹481.50
     * 5. Restaurant Receives = ₹450 (pays GST separately)
     */
    @Transactional
    public PaymentResponseDTO initiatePayment(InitiatePaymentRequest request) {
        // Validate order exists and is in correct status
        Order order = orderRepository.findById(request.getOrderId())
            .orElseThrow(() -> new IllegalArgumentException("Order not found"));
        
        if (order.getStatus() != OrderStatus.ACCEPTED && order.getStatus() != OrderStatus.CONFIRMED) {
            throw new IllegalArgumentException("Payment can only be initiated for ACCEPTED or CONFIRMED orders");
        }
        
        // BACKEND VALIDATION: Verify amount matches calculated customer total from order
        if (!request.getAmount().equals(order.getCustomerTotal())) {
            throw new IllegalArgumentException(
                String.format("Payment amount mismatch! Expected: ₹%.2f (Order: ₹%.2f + Platform Fee: ₹%.2f + Gateway Fee: ₹%.2f + Fees GST: ₹%.2f), Got: ₹%.2f", 
                    order.getCustomerTotal(), order.getTotalAmount(), order.getPlatformFee(), order.getGatewayFee(), order.getFeesGst(), request.getAmount())
            );
        }
        
        // Create Razorpay Order via API
        String razorpayOrderId = createRazorpayOrder(order.getCustomerTotal());
        
        // Create Payment record (use fees from order)
        Payment payment = new Payment();
        payment.setOrderId(request.getOrderId());
        payment.setRestaurantId(request.getRestaurantId());
        payment.setUserId(request.getUserId());
        payment.setOrderSubtotal(order.getTotalAmount());
        payment.setPlatformFee(order.getPlatformFee());
        payment.setGatewayCost(order.getGatewayFee());
        payment.setTotalAmount(order.getCustomerTotal());           // What customer pays
        payment.setRestaurantAmount(order.getTotalAmount());        // What restaurant receives
        payment.setRestaurantGST(order.getRestaurantGst());         // What restaurant pays as GST
        payment.setPaymentMethod(request.getPaymentMethod());
        payment.setStatus(PaymentStatus.PENDING);
        payment.setRazorpayOrderId(razorpayOrderId);
        payment.setCreatedAt(LocalDateTime.now());
        payment.setUpdatedAt(LocalDateTime.now());
        
        Payment savedPayment = paymentRepository.save(payment);
        
        // Prepare response
        PaymentResponseDTO response = new PaymentResponseDTO();
        response.setPaymentId(savedPayment.getId());
        response.setOrderId(request.getOrderId());
        response.setRazorpayOrderId(razorpayOrderId);
        response.setAmount(order.getCustomerTotal());
        response.setStatus(PaymentStatus.PENDING.toString());
        response.setPaymentMethod(request.getPaymentMethod().toString());
        response.setCheckoutUrl(""); // Frontend will use Razorpay JS with this ID
        
        return response;
    }
    
    /**
     * Verify payment after customer completes Razorpay checkout
     */
    @Transactional
    public PaymentResponseDTO verifyPayment(VerifyPaymentRequest request) {
        // Find payment by Razorpay Order ID
        Payment payment = paymentRepository.findByRazorpayOrderId(request.getRazorpayOrderId())
            .orElseThrow(() -> new IllegalArgumentException("Payment record not found"));
        
        // Verify signature (security check)
        if (!verifyRazorpaySignature(
            request.getRazorpayOrderId(),
            request.getRazorpayPaymentId(),
            request.getRazorpaySignature()
        )) {
            payment.setStatus(PaymentStatus.FAILED);
            payment.setFailureReason("Invalid signature - potential fraud");
            paymentRepository.save(payment);
            throw new IllegalArgumentException("Payment verification failed - Invalid signature");
        }
        
        // Update payment with success details
        payment.setRazorpayPaymentId(request.getRazorpayPaymentId());
        payment.setRazorpaySignature(request.getRazorpaySignature());
        payment.setStatus(PaymentStatus.COMPLETED);
        payment.setPaidAt(LocalDateTime.now());
        payment.setUpdatedAt(LocalDateTime.now());
        
        Payment savedPayment = paymentRepository.save(payment);
        
        // Update order status to CONFIRMED
        Order order = orderRepository.findById(payment.getOrderId())
            .orElseThrow(() -> new IllegalArgumentException("Order not found"));
        
        order.setStatus(OrderStatus.CONFIRMED);
        order.setUpdatedAt(LocalDateTime.now());
        orderRepository.save(order);
        
        // Prepare response
        PaymentResponseDTO response = new PaymentResponseDTO();
        response.setPaymentId(savedPayment.getId());
        response.setOrderId(payment.getOrderId());
        response.setRazorpayOrderId(request.getRazorpayOrderId());
        response.setAmount(payment.getTotalAmount());
        response.setStatus(PaymentStatus.COMPLETED.toString());
        response.setPaymentMethod(payment.getPaymentMethod().toString());
        
        return response;
    }
    
    /**
     * Handle payment failure
     */
    @Transactional
    public void handlePaymentFailure(String razorpayOrderId, String failureReason, Integer failureCode) {
        Payment payment = paymentRepository.findByRazorpayOrderId(razorpayOrderId)
            .orElseThrow(() -> new IllegalArgumentException("Payment record not found"));
        
        payment.setStatus(PaymentStatus.FAILED);
        payment.setFailureReason(failureReason);
        payment.setFailureCode(failureCode);
        payment.setUpdatedAt(LocalDateTime.now());
        
        paymentRepository.save(payment);
    }
    
    /**
     * Refund payment (for cancelled orders)
     */
    @Transactional
    public void refundPayment(Long orderId, String refundReason) {
        Payment payment = paymentRepository.findByOrderId(orderId)
            .orElseThrow(() -> new IllegalArgumentException("Payment not found for this order"));
        
        if (payment.getStatus() != PaymentStatus.COMPLETED) {
            throw new IllegalArgumentException("Only completed payments can be refunded");
        }
        
        // TODO: Call Razorpay Refund API
        // For now, just update status
        
        payment.setStatus(PaymentStatus.REFUND_PENDING);
        payment.setRefundAmount(payment.getTotalAmount());
        payment.setRefundReason(refundReason);
        payment.setUpdatedAt(LocalDateTime.now());
        
        paymentRepository.save(payment);
    }
    
    /**
     * Get payment details
     */
    public PaymentResponseDTO getPaymentDetails(Long paymentId) {
        Payment payment = paymentRepository.findById(paymentId)
            .orElseThrow(() -> new IllegalArgumentException("Payment not found"));
        
        PaymentResponseDTO response = new PaymentResponseDTO();
        response.setPaymentId(payment.getId());
        response.setOrderId(payment.getOrderId());
        response.setRazorpayOrderId(payment.getRazorpayOrderId());
        response.setAmount(payment.getTotalAmount());
        response.setStatus(payment.getStatus().toString());
        response.setPaymentMethod(payment.getPaymentMethod().toString());
        
        return response;
    }
    
    /**
     * Get payment details with ownership validation (for IDOR prevention)
     * @param paymentId The payment ID
     * @param userId The authenticated user's ID
     * @return PaymentResponseDTO if user owns the payment
     * @throws IllegalArgumentException if payment not found or user doesn't own it
     */
    public PaymentResponseDTO getPaymentDetailsForUser(Long paymentId, Long userId) {
        Payment payment = paymentRepository.findById(paymentId)
            .orElseThrow(() -> new IllegalArgumentException("Payment not found"));
        
        // IDOR Check: Verify user owns this payment
        if (!payment.getUserId().equals(userId)) {
            throw new IllegalArgumentException("Access denied: You can only view your own payments");
        }
        
        PaymentResponseDTO response = new PaymentResponseDTO();
        response.setPaymentId(payment.getId());
        response.setOrderId(payment.getOrderId());
        response.setRazorpayOrderId(payment.getRazorpayOrderId());
        response.setAmount(payment.getTotalAmount());
        response.setStatus(payment.getStatus().toString());
        response.setPaymentMethod(payment.getPaymentMethod().toString());
        
        return response;
    }
    
    /**
     * Validate that the order belongs to the specified user (for IDOR prevention)
     */
    public void validateOrderOwnership(Long orderId, Long userId) {
        Order order = orderRepository.findById(orderId)
            .orElseThrow(() -> new IllegalArgumentException("Order not found"));
        
        if (!order.getUserId().equals(userId)) {
            throw new IllegalArgumentException("Access denied: You can only initiate payment for your own orders");
        }
    }
    
    // ===== RAZORPAY INTEGRATION METHODS =====
    
    /**
     * Create Razorpay order
     * NOTE: This is a placeholder. Replace with actual Razorpay API call
     */
    private String createRazorpayOrder(Double amount) {
        // In production, integrate with Razorpay Orders API
        // For now, generate a mock order ID
        String razorpayOrderId = "order_" + System.currentTimeMillis();
        return razorpayOrderId;
    }
    
    /**
     * Verify Razorpay signature
     */
    private boolean verifyRazorpaySignature(String orderId, String paymentId, String signature) {
        try {
            String data = orderId + "|" + paymentId;
            
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(razorpayConfig.razorpayKeySecret.getBytes(), "HmacSHA256"));
            
            byte[] hmacBytes = mac.doFinal(data.getBytes());
            String calculatedSignature = HexFormat.of().formatHex(hmacBytes);
            
            return calculatedSignature.equals(signature);
        } catch (Exception e) {
            return false;
        }
    }
}
