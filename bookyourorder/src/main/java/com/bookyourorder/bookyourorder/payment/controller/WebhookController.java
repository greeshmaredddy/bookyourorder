package com.bookyourorder.bookyourorder.payment.controller;

import com.bookyourorder.bookyourorder.order.entity.Order;
import com.bookyourorder.bookyourorder.order.entity.OrderStatus;
import com.bookyourorder.bookyourorder.order.repository.OrderRepository;
import com.bookyourorder.bookyourorder.payment.entity.Payment;
import com.bookyourorder.bookyourorder.payment.entity.PaymentStatus;
import com.bookyourorder.bookyourorder.payment.entity.WebhookLog;
import com.bookyourorder.bookyourorder.payment.repository.PaymentRepository;
import com.bookyourorder.bookyourorder.payment.repository.WebhookLogRepository;
import com.bookyourorder.bookyourorder.payment.config.RazorpayConfig;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.time.LocalDateTime;
import java.util.HexFormat;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/v1/payment/webhook")
@CrossOrigin(origins = "*")
public class WebhookController {
    
    @Autowired
    private PaymentRepository paymentRepository;
    
    @Autowired
    private OrderRepository orderRepository;
    
    @Autowired
    private WebhookLogRepository webhookLogRepository;
    
    @Autowired
    private RazorpayConfig razorpayConfig;
    
    /**
     * Handle Razorpay webhook events
     * POST /v1/payment/webhook
     * 
     * Razorpay sends:
     * - payment.authorized (customer paid successfully)
     * - payment.failed (payment failed)
     * - payment.captured (payment captured)
     * - refund.created (refund issued)
     */
    @PostMapping
    public ResponseEntity<?> handleRazorpayWebhook(
        @RequestBody String payload,
        @RequestHeader(value = "X-Razorpay-Signature", required = false) String signature) {
        
        WebhookLog log = new WebhookLog();
        log.setPayload(payload);
        log.setSignature(signature);
        
        try {
            // 1. VERIFY SIGNATURE (Security check)
            boolean isVerified = verifyWebhookSignature(payload, signature);
            log.setVerified(isVerified);
            
            if (!isVerified) {
                log.setStatus("FAILED");
                log.setErrorMessage("Signature verification failed - potential fraud");
                webhookLogRepository.save(log);
                
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Invalid signature"));
            }
            
            // 2. PARSE WEBHOOK DATA
            JSONObject jsonPayload = new JSONObject(payload);
            String event = jsonPayload.getString("event");
            log.setEvent(event);
            
            JSONObject paymentData = jsonPayload.getJSONObject("payload")
                .getJSONObject("payment");
            
            String razorpayOrderId = paymentData.getString("order_id");
            log.setRazorpayOrderId(razorpayOrderId);
            
            if (paymentData.has("id")) {
                log.setRazorpayPaymentId(paymentData.getString("id"));
            }
            
            // 3. HANDLE DIFFERENT EVENTS
            switch (event) {
                case "payment.authorized":
                    handlePaymentAuthorized(paymentData);
                    break;
                    
                case "payment.failed":
                    handlePaymentFailed(paymentData);
                    break;
                    
                case "payment.captured":
                    handlePaymentCaptured(paymentData);
                    break;
                    
                case "refund.created":
                    handleRefundCreated(paymentData);
                    break;
                    
                default:
                    log.setStatus("PENDING");
                    log.setErrorMessage("Unknown event type: " + event);
            }
            
            log.setStatus("PROCESSED");
            log.setProcessedAt(LocalDateTime.now());
            webhookLogRepository.save(log);
            
            // 4. RETURN SUCCESS
            return ResponseEntity.ok(Map.of(
                "status", "success",
                "message", "Webhook processed successfully"
            ));
            
        } catch (Exception e) {
            log.setStatus("FAILED");
            log.setErrorMessage(e.getMessage());
            webhookLogRepository.save(log);
            
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("error", e.getMessage()));
        }
    }
    
    /**
     * Handle payment.authorized event
     * Customer successfully completed payment
     */
    private void handlePaymentAuthorized(JSONObject paymentData) {
        String razorpayPaymentId = paymentData.getString("id");
        String razorpayOrderId = paymentData.getString("order_id");
        
        System.out.println("✓ Payment Authorized: " + razorpayPaymentId);
        
        // Find payment in our database
        Optional<Payment> paymentOpt = paymentRepository.findByRazorpayOrderId(razorpayOrderId);
        
        if (paymentOpt.isPresent()) {
            Payment payment = paymentOpt.get();
            
            // Update payment
            payment.setRazorpayPaymentId(razorpayPaymentId);
            payment.setStatus(PaymentStatus.COMPLETED);
            payment.setPaidAt(LocalDateTime.now());
            payment.setUpdatedAt(LocalDateTime.now());
            paymentRepository.save(payment);
            
            System.out.println("✓ Payment status updated to COMPLETED");
            
            // Update order status to CONFIRMED
            Optional<Order> orderOpt = orderRepository.findById(payment.getOrderId());
            if (orderOpt.isPresent()) {
                Order order = orderOpt.get();
                order.setStatus(OrderStatus.CONFIRMED);
                order.setUpdatedAt(LocalDateTime.now());
                orderRepository.save(order);
                
                System.out.println("✓ Order status updated to CONFIRMED");
            }
            
            // TODO: Send confirmation email to customer
            System.out.println("✓ Would send confirmation email here");
        }
    }
    
    /**
     * Handle payment.failed event
     * Customer's payment was declined
     */
    private void handlePaymentFailed(JSONObject paymentData) {
        String razorpayOrderId = paymentData.getString("order_id");
        String reason = paymentData.optString("description", "Payment declined");
        
        System.out.println("✗ Payment Failed: " + razorpayOrderId + " - " + reason);
        
        Optional<Payment> paymentOpt = paymentRepository.findByRazorpayOrderId(razorpayOrderId);
        
        if (paymentOpt.isPresent()) {
            Payment payment = paymentOpt.get();
            
            // Update payment
            payment.setStatus(PaymentStatus.FAILED);
            payment.setFailureReason(reason);
            payment.setUpdatedAt(LocalDateTime.now());
            paymentRepository.save(payment);
            
            System.out.println("✗ Payment status updated to FAILED");
            
            // TODO: Send failure notification email
            System.out.println("✗ Would send failure email here");
        }
    }
    
    /**
     * Handle payment.captured event
     * Razorpay confirmed payment capture
     */
    private void handlePaymentCaptured(JSONObject paymentData) {
        String razorpayPaymentId = paymentData.getString("id");
        Integer amount = paymentData.getInt("amount");
        
        System.out.println("✓ Payment Captured: " + razorpayPaymentId + " for ₹" + (amount/100.0));
        
        // Already handled by authorized event, but confirms capture
    }
    
    /**
     * Handle refund.created event
     * Customer requested or initiated a refund
     */
    private void handleRefundCreated(JSONObject refundData) {
        String razorpayPaymentId = refundData.getString("payment_id");
        Integer amount = refundData.getInt("amount");
        
        System.out.println("💰 Refund Created: ₹" + (amount/100.0) + " for payment " + razorpayPaymentId);
        
        Optional<Payment> paymentOpt = paymentRepository.findByRazorpayPaymentId(razorpayPaymentId);
        
        if (paymentOpt.isPresent()) {
            Payment payment = paymentOpt.get();
            
            // Update payment with refund info
            payment.setStatus(PaymentStatus.REFUNDED);
            payment.setRefundAmount((double) amount / 100);
            payment.setUpdatedAt(LocalDateTime.now());
            paymentRepository.save(payment);
            
            System.out.println("💰 Payment marked as REFUNDED");
            
            // TODO: Send refund confirmation email
        }
    }
    
    /**
     * Verify Razorpay webhook signature
     * Ensures the webhook came from Razorpay and not an attacker
     */
    private boolean verifyWebhookSignature(String payload, String signature) {
        try {
            if (signature == null || signature.isEmpty()) {
                return false;
            }
            
            String secret = razorpayConfig.razorpayKeySecret;
            if (secret == null || secret.isEmpty()) {
                System.out.println("⚠️ Razorpay key secret not configured");
                return false;
            }
            
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(secret.getBytes(), "HmacSHA256"));
            
            byte[] hmacBytes = mac.doFinal(payload.getBytes());
            String calculatedSignature = HexFormat.of().formatHex(hmacBytes);
            
            boolean verified = calculatedSignature.equals(signature);
            
            if (verified) {
                System.out.println("✓ Webhook signature verified");
            } else {
                System.out.println("✗ Webhook signature mismatch");
            }
            
            return verified;
        } catch (Exception e) {
            System.out.println("✗ Error verifying signature: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Get webhook logs (for admin debugging)
     * GET /v1/payment/webhook/logs?event=payment.authorized&limit=10
     */
    @GetMapping("/logs")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> getWebhookLogs(
        @RequestParam(required = false) String event,
        @RequestParam(defaultValue = "10") Integer limit) {
        
        if (event != null && !event.isEmpty()) {
            var logs = webhookLogRepository.findByEvent(event);
            return ResponseEntity.ok(Map.of(
                "event", event,
                "count", logs.size(),
                "logs", logs.stream().limit(limit).toList()
            ));
        }
        
        var logs = webhookLogRepository.findAll();
        return ResponseEntity.ok(Map.of(
            "total", logs.size(),
            "logs", logs.stream().limit(limit).toList()
        ));
    }
}
