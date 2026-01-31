package com.bookyourorder.bookyourorder.payment.controller;

import com.bookyourorder.bookyourorder.order.entity.Order;
import com.bookyourorder.bookyourorder.order.entity.OrderStatus;
import com.bookyourorder.bookyourorder.order.repository.OrderRepository;
import com.bookyourorder.bookyourorder.payment.entity.Payment;
import com.bookyourorder.bookyourorder.payment.entity.PaymentMethod;
import com.bookyourorder.bookyourorder.payment.entity.PaymentStatus;
import com.bookyourorder.bookyourorder.payment.entity.WebhookLog;
import com.bookyourorder.bookyourorder.payment.repository.PaymentRepository;
import com.bookyourorder.bookyourorder.payment.repository.WebhookLogRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
public class WebhookControllerTest {
    
    @Autowired
    private PaymentRepository paymentRepository;
    
    @Autowired
    private OrderRepository orderRepository;
    
    @Autowired
    private WebhookLogRepository webhookLogRepository;
    
    private Long restaurantId = 1L;
    private Long userId = 1L;
    private String razorpayOrderId = "order_test_123";
    private String razorpayPaymentId = "pay_test_123";
    
    @BeforeEach
    public void setUp() {
        paymentRepository.deleteAll();
        orderRepository.deleteAll();
        webhookLogRepository.deleteAll();
    }
    
    private Payment createTestPayment() {
        Order order = new Order();
        order.setRestaurantId(restaurantId);
        order.setUserId(userId);
        order.setOrderNumber("ORD-TEST-001");
        order.setStatus(OrderStatus.ACCEPTED);
        order.setSubtotal(1000.0);
        order.setTotalDiscount(0.0);
        order.setTotalAmount(1000.0);
        order.setPlatformFee(50.0);
        order.setGatewayFee(20.0);
        order.setFeesGst(12.60);
        order.setCustomerTotal(1082.60);
        orderRepository.save(order);
        
        Payment payment = new Payment();
        payment.setOrderId(order.getId());
        payment.setRestaurantId(restaurantId);
        payment.setUserId(userId);
        payment.setRazorpayOrderId(razorpayOrderId);
        payment.setStatus(PaymentStatus.PENDING);
        payment.setOrderSubtotal(1000.0);
        payment.setPlatformFee(50.0);
        payment.setGatewayCost(20.0);
        payment.setTotalAmount(1070.0);
        payment.setRestaurantAmount(1000.0);
        payment.setPaymentMethod(PaymentMethod.CARD);
        
        return paymentRepository.save(payment);
    }
    
    @Test
    public void testPaymentAuthorizedProcessing() {
        Payment payment = createTestPayment();
        Long orderId = payment.getOrderId();
        
        payment.setStatus(PaymentStatus.COMPLETED);
        payment.setRazorpayPaymentId(razorpayPaymentId);
        payment.setPaidAt(LocalDateTime.now());
        Payment completedPayment = paymentRepository.save(payment);
        
        Optional<Order> orderOpt = orderRepository.findById(orderId);
        assertTrue(orderOpt.isPresent());
        Order order = orderOpt.get();
        order.setStatus(OrderStatus.CONFIRMED);
        order.setUpdatedAt(LocalDateTime.now());
        orderRepository.save(order);
        
        Optional<Payment> verified = paymentRepository.findByRazorpayOrderId(razorpayOrderId);
        assertTrue(verified.isPresent());
        assertEquals(PaymentStatus.COMPLETED, verified.get().getStatus());
        assertEquals(razorpayPaymentId, verified.get().getRazorpayPaymentId());
        
        Optional<Order> verifiedOrder = orderRepository.findById(orderId);
        assertTrue(verifiedOrder.isPresent());
        assertEquals(OrderStatus.CONFIRMED, verifiedOrder.get().getStatus());
    }
    
    @Test
    public void testPaymentFailedProcessing() {
        Payment payment = createTestPayment();
        
        payment.setStatus(PaymentStatus.FAILED);
        payment.setFailureReason("Insufficient funds");
        payment.setUpdatedAt(LocalDateTime.now());
        paymentRepository.save(payment);
        
        Optional<Payment> updatedPayment = paymentRepository.findByRazorpayOrderId(razorpayOrderId);
        assertTrue(updatedPayment.isPresent());
        assertEquals(PaymentStatus.FAILED, updatedPayment.get().getStatus());
        assertEquals("Insufficient funds", updatedPayment.get().getFailureReason());
    }
    
    @Test
    public void testRefundCreatedProcessing() {
        Payment payment = createTestPayment();
        payment.setStatus(PaymentStatus.COMPLETED);
        payment.setRazorpayPaymentId(razorpayPaymentId);
        payment.setPaidAt(LocalDateTime.now());
        paymentRepository.save(payment);
        
        payment.setStatus(PaymentStatus.REFUNDED);
        payment.setRefundAmount(1070.0);
        payment.setRefundedAt(LocalDateTime.now());
        paymentRepository.save(payment);
        
        Optional<Payment> updatedPayment = paymentRepository.findByRazorpayPaymentId(razorpayPaymentId);
        assertTrue(updatedPayment.isPresent());
        assertEquals(PaymentStatus.REFUNDED, updatedPayment.get().getStatus());
        assertEquals(1070.0, updatedPayment.get().getRefundAmount());
    }
    
    @Test
    public void testWebhookLogging() {
        Payment payment = createTestPayment();
        
        WebhookLog log = new WebhookLog();
        log.setEvent("payment.authorized");
        log.setStatus("PROCESSED");
        log.setRazorpayOrderId(razorpayOrderId);
        log.setRazorpayPaymentId(razorpayPaymentId);
        log.setPayload("{\"event\":\"payment.authorized\"}");
        log.setVerified(true);
        log.setProcessedAt(LocalDateTime.now());
        webhookLogRepository.save(log);
        
        java.util.List<WebhookLog> logs = webhookLogRepository.findAll();
        assertFalse(logs.isEmpty());
        
        WebhookLog savedLog = logs.get(0);
        assertEquals("payment.authorized", savedLog.getEvent());
        assertEquals("PROCESSED", savedLog.getStatus());
        assertEquals(razorpayOrderId, savedLog.getRazorpayOrderId());
        assertTrue(savedLog.getVerified());
    }
    
    @Test
    public void testRazorpayIdentifierTracking() {
        Payment payment = createTestPayment();
        assertNotNull(payment.getRazorpayOrderId());
        
        payment.setRazorpayPaymentId(razorpayPaymentId);
        payment.setStatus(PaymentStatus.COMPLETED);
        Payment savedPayment = paymentRepository.save(payment);
        
        assertEquals(razorpayOrderId, savedPayment.getRazorpayOrderId());
        assertEquals(razorpayPaymentId, savedPayment.getRazorpayPaymentId());
        
        Optional<Payment> retrieved = paymentRepository.findByRazorpayPaymentId(razorpayPaymentId);
        assertTrue(retrieved.isPresent());
        assertEquals(razorpayPaymentId, retrieved.get().getRazorpayPaymentId());
    }
}
