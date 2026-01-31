package com.bookyourorder.bookyourorder.payment.controller;

import com.bookyourorder.bookyourorder.payment.dto.FeeConfigDTO;
import com.bookyourorder.bookyourorder.payment.dto.InitiatePaymentRequest;
import com.bookyourorder.bookyourorder.payment.dto.PaymentResponseDTO;
import com.bookyourorder.bookyourorder.payment.dto.VerifyPaymentRequest;
import com.bookyourorder.bookyourorder.payment.service.FeeConfigService;
import com.bookyourorder.bookyourorder.payment.service.PaymentService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/v1/payment")
@CrossOrigin(origins = "*")
public class PaymentController {
    
    @Autowired
    private PaymentService paymentService;
    
    @Autowired
    private FeeConfigService feeConfigService;
    
    /**
     * Get fee configuration for specific restaurant (Public - no auth needed)
     * GET /v1/payment/config?restaurantId=123
     * Frontend uses this to calculate fees before payment
     * 
     * Returns: platformFeePercentage + gatewayFeePercentage + restaurantGstPercentage
     */
    @GetMapping("/config")
    public ResponseEntity<Map<String, Object>> getFeeConfiguration(@RequestParam Long restaurantId) {
        try {
            FeeConfigDTO config = feeConfigService.getFeeConfiguration(restaurantId);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("data", config);
            
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Failed to fetch fee configuration: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }
    
    /**
     * Initiate payment for an order
     * POST /v1/payment/initiate
     * Creates Razorpay order and Payment record
     */
    @PostMapping("/initiate")
    @PreAuthorize("hasAnyRole('CUSTOMER', 'ADMIN')")
    public ResponseEntity<Map<String, Object>> initiatePayment(@Valid @RequestBody InitiatePaymentRequest request) {
        try {
            // IDOR Prevention: Validate order ownership for non-admin users
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            boolean isAdmin = auth.getAuthorities().stream()
                    .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
            
            if (!isAdmin) {
                // auth.getName() returns userId from JWT token (set in JwtAuthenticationFilter)
                Long authenticatedUserId = Long.parseLong(auth.getName());
                
                // Validate that the order belongs to the authenticated user
                paymentService.validateOrderOwnership(request.getOrderId(), authenticatedUserId);
            }
            
            PaymentResponseDTO paymentResponse = paymentService.initiatePayment(request);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Payment initiated successfully");
            response.put("data", paymentResponse);
            
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (IllegalArgumentException e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Failed to initiate payment: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }
    
    /**
     * Verify payment after customer completes Razorpay checkout
     * POST /v1/payment/verify
     * Signature verification + Order confirmation
     */
    @PostMapping("/verify")
    @PreAuthorize("hasAnyRole('CUSTOMER', 'ADMIN')")
    public ResponseEntity<Map<String, Object>> verifyPayment(@Valid @RequestBody VerifyPaymentRequest request) {
        try {
            PaymentResponseDTO paymentResponse = paymentService.verifyPayment(request);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Payment verified successfully");
            response.put("data", paymentResponse);
            
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Payment verification failed: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }
    
    /**
     * Get payment details
     * GET /v1/payment/{paymentId}
     * IDOR Protected: Customer can only view their own payments
     */
    @GetMapping("/{paymentId}")
    @PreAuthorize("hasAnyRole('CUSTOMER', 'ADMIN')")
    public ResponseEntity<Map<String, Object>> getPaymentDetails(@PathVariable Long paymentId) {
        try {
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            boolean isAdmin = auth.getAuthorities().stream()
                    .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
            
            PaymentResponseDTO payment;
            
            if (isAdmin) {
                // Admin can view any payment
                payment = paymentService.getPaymentDetails(paymentId);
            } else {
                // IDOR Prevention: Customer can only view their own payments
                // auth.getName() returns userId from JWT token (set in JwtAuthenticationFilter)
                Long authenticatedUserId = Long.parseLong(auth.getName());
                
                payment = paymentService.getPaymentDetailsForUser(paymentId, authenticatedUserId);
            }
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("data", payment);
            
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(response);
        }
    }
    
    /**
     * Handle payment failure webhook (optional)
     * POST /v1/payment/failure
     */
    @PostMapping("/failure")
    public ResponseEntity<Map<String, Object>> handlePaymentFailure(
            @RequestParam String razorpayOrderId,
            @RequestParam(required = false) String failureReason,
            @RequestParam(required = false) Integer failureCode) {
        try {
            paymentService.handlePaymentFailure(razorpayOrderId, failureReason, failureCode);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Payment failure recorded");
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Failed to handle payment failure: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }
}
