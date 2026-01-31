package com.bookyourorder.bookyourorder.settlement;

import com.bookyourorder.bookyourorder.payment.entity.Payment;
import com.bookyourorder.bookyourorder.payment.entity.PaymentMethod;
import com.bookyourorder.bookyourorder.payment.entity.PaymentStatus;
import com.bookyourorder.bookyourorder.payment.repository.PaymentRepository;
import com.bookyourorder.bookyourorder.settlement.dto.SettlementDTO;
import com.bookyourorder.bookyourorder.settlement.entity.Settlement;
import com.bookyourorder.bookyourorder.settlement.entity.SettlementStatus;
import com.bookyourorder.bookyourorder.settlement.repository.SettlementRepository;
import com.bookyourorder.bookyourorder.settlement.service.SettlementService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
@TestPropertySource(locations = "classpath:application-test.properties")
public class SettlementIntegrationTest {
    
    @Autowired
    private SettlementService settlementService;
    
    @Autowired
    private SettlementRepository settlementRepository;
    
    @Autowired
    private PaymentRepository paymentRepository;
    
    private Long restaurantId = 1L;
    private LocalDate startDate;
    private LocalDate endDate;
    
    @BeforeEach
    public void setUp() {
        startDate = LocalDate.now().withDayOfMonth(1);
        endDate = LocalDate.now();
        
        // Clean up existing test data
        settlementRepository.deleteAll();
        paymentRepository.deleteAll();
    }
    
    /**
     * Test settlement generation with completed payments
     * 
     * Scenario:
     * - Order 1: ₹550 (restaurant GST 5% = ₹27.50)
     * - Order 2: ₹1000 (restaurant GST 5% = ₹50)
     * 
     * Settlement should show:
     * - Total order amount: ₹1550
     * - Platform fee collected: ₹77.50 (5%)
     * - Gateway fee collected: ₹31.00 (2%)
     * - Restaurant GST: ₹77.50
     * - Fees GST: ₹19.53 (18% of ₹108.50)
     */
    @Test
    public void testSettlementGeneration() {
        // Create completed payments
        Payment payment1 = new Payment();
        payment1.setOrderId(1L);
        payment1.setUserId(1L);
        payment1.setRestaurantId(restaurantId);
        payment1.setRazorpayOrderId("order_1");
        payment1.setPaymentMethod(PaymentMethod.CARD);
        payment1.setStatus(PaymentStatus.COMPLETED);
        payment1.setOrderSubtotal(550.0);
        payment1.setRestaurantAmount(550.0);
        payment1.setPlatformFee(27.50);
        payment1.setGatewayCost(11.0);
        payment1.setRestaurantGST(27.50);
        payment1.setTotalAmount(622.93);
        payment1.setPaidAt(java.time.LocalDateTime.now());
        
        Payment payment2 = new Payment();
        payment2.setOrderId(2L);
        payment2.setUserId(2L);
        payment2.setRestaurantId(restaurantId);
        payment2.setRazorpayOrderId("order_2");
        payment2.setPaymentMethod(PaymentMethod.UPI);
        payment2.setStatus(PaymentStatus.COMPLETED);
        payment2.setOrderSubtotal(1000.0);
        payment2.setRestaurantAmount(1000.0);
        payment2.setPlatformFee(50.0);
        payment2.setGatewayCost(20.0);
        payment2.setRestaurantGST(50.0);
        payment2.setTotalAmount(1132.60);
        payment2.setPaidAt(java.time.LocalDateTime.now());
        
        paymentRepository.save(payment1);
        paymentRepository.save(payment2);
        
        // Generate settlement
        SettlementDTO settlement = settlementService.generateSettlement(restaurantId, startDate, endDate);
        
        // Verify settlement
        assertNotNull(settlement);
        assertEquals(restaurantId, settlement.getRestaurantId());
        assertEquals("PENDING", settlement.getStatus());
        
        // Verify amounts
        assertEquals(1550.0, settlement.getTotalOrderAmount(), 0.01);
        assertEquals(77.50, settlement.getPlatformFeeCollected(), 0.01);
        assertEquals(31.0, settlement.getGatewayFeeCollected(), 0.01);
        assertEquals(77.50, settlement.getRestaurantGstAmount(), 0.01);
        assertEquals(1550.0, settlement.getAmountDueToRestaurant(), 0.01);
        assertEquals(77.50, settlement.getTotalGstOwedByRestaurant(), 0.01);
    }
    
    /**
     * Test settlement workflow: PENDING → SETTLED → PAID
     */
    @Test
    public void testSettlementWorkflow() {
        // Create and save settlement
        Settlement settlement = new Settlement();
        settlement.setRestaurantId(restaurantId);
        settlement.setSettlementPeriodStart(startDate);
        settlement.setSettlementPeriodEnd(endDate);
        settlement.setTotalOrderAmount(1000.0);
        settlement.setPlatformFeeCollected(50.0);
        settlement.setGatewayFeeCollected(20.0);
        settlement.setRestaurantGstAmount(50.0);
        settlement.setFeesGstAmount(12.60);
        settlement.setAmountDueToRestaurant(1000.0);
        settlement.setTotalGstOwedByRestaurant(50.0);
        settlement.setStatus(SettlementStatus.PENDING);
        
        Settlement saved = settlementRepository.save(settlement);
        Long settlementId = saved.getId();
        
        // PENDING → SETTLED
        SettlementDTO settled = settlementService.markAsSettled(settlementId);
        assertEquals("SETTLED", settled.getStatus());
        assertNotNull(settled.getSettledAt());
        
        // SETTLED → PAID
        SettlementDTO paid = settlementService.markAsPaid(settlementId);
        assertEquals("PAID", paid.getStatus());
        assertNotNull(paid.getVerifiedAt());
    }
    
    /**
     * Test settlement dispute workflow
     */
    @Test
    public void testSettlementDispute() {
        // Create settlement
        Settlement settlement = new Settlement();
        settlement.setRestaurantId(restaurantId);
        settlement.setSettlementPeriodStart(startDate);
        settlement.setSettlementPeriodEnd(endDate);
        settlement.setTotalOrderAmount(1000.0);
        settlement.setStatus(SettlementStatus.PENDING);
        
        Settlement saved = settlementRepository.save(settlement);
        Long settlementId = saved.getId();
        
        // Dispute settlement
        String disputeReason = "Invoice mismatch - missing 2 orders";
        SettlementDTO disputed = settlementService.disputeSettlement(settlementId, disputeReason);
        
        assertEquals("DISPUTED", disputed.getStatus());
        // Dispute reason is recorded in settlement audit trail
    }
    
    /**
     * Test retrieving pending settlements
     */
    @Test
    public void testGetPendingSettlements() {
        // Create multiple settlements with different statuses
        Settlement pending1 = new Settlement();
        pending1.setRestaurantId(restaurantId);
        pending1.setSettlementPeriodStart(startDate);
        pending1.setSettlementPeriodEnd(endDate);
        pending1.setTotalOrderAmount(1000.0);
        pending1.setStatus(SettlementStatus.PENDING);
        
        Settlement pending2 = new Settlement();
        pending2.setRestaurantId(restaurantId + 1);
        pending2.setSettlementPeriodStart(startDate);
        pending2.setSettlementPeriodEnd(endDate);
        pending2.setTotalOrderAmount(2000.0);
        pending2.setStatus(SettlementStatus.PENDING);
        
        Settlement settled = new Settlement();
        settled.setRestaurantId(restaurantId + 2);
        settled.setSettlementPeriodStart(startDate);
        settled.setSettlementPeriodEnd(endDate);
        settled.setTotalOrderAmount(3000.0);
        settled.setStatus(SettlementStatus.SETTLED);
        
        settlementRepository.save(pending1);
        settlementRepository.save(pending2);
        settlementRepository.save(settled);
        
        // Get pending
        List<SettlementDTO> pending = settlementService.getPendingSettlements();
        
        assertEquals(2, pending.size());
        assertTrue(pending.stream().allMatch(s -> s.getStatus().equals("PENDING")));
    }
    
    /**
     * Test getting settlements by restaurant
     */
    @Test
    public void testGetSettlementsByRestaurant() {
        // Create settlements for multiple restaurants
        for (int i = 0; i < 3; i++) {
            Settlement settlement = new Settlement();
            settlement.setRestaurantId(restaurantId);
            settlement.setSettlementPeriodStart(startDate.plusMonths(i));
            settlement.setSettlementPeriodEnd(endDate.plusMonths(i));
            settlement.setTotalOrderAmount(1000.0 * (i + 1));
            settlementRepository.save(settlement);
        }
        
        List<SettlementDTO> settlements = settlementService.getSettlementsByRestaurant(restaurantId);
        
        assertEquals(3, settlements.size());
        assertTrue(settlements.stream().allMatch(s -> s.getRestaurantId().equals(restaurantId)));
    }
    
    /**
     * Test getting settlements by date range
     */
    @Test
    public void testGetSettlementsByDateRange() {
        // Create settlements in different date ranges
        Settlement settlement1 = new Settlement();
        settlement1.setRestaurantId(restaurantId);
        settlement1.setSettlementPeriodStart(startDate);
        settlement1.setSettlementPeriodEnd(startDate.plusDays(7));
        settlement1.setTotalOrderAmount(1000.0);
        
        Settlement settlement2 = new Settlement();
        settlement2.setRestaurantId(restaurantId);
        settlement2.setSettlementPeriodStart(startDate.plusDays(30));
        settlement2.setSettlementPeriodEnd(startDate.plusDays(37));
        settlement2.setTotalOrderAmount(2000.0);
        
        settlementRepository.save(settlement1);
        settlementRepository.save(settlement2);
        
        // Query date range (should get settlement1)
        List<SettlementDTO> settlements = settlementService.getSettlementsByRestaurantAndDateRange(
            restaurantId, 
            startDate, 
            startDate.plusDays(10)
        );
        
        assertEquals(1, settlements.size());
        assertEquals(1000.0, settlements.get(0).getTotalOrderAmount());
    }
    
    /**
     * Test settlement fee calculations are correct
     */
    @Test
    public void testSettlementFeeCalculations() {
        // Create payment with known values
        Payment payment = new Payment();
        payment.setOrderId(1L);
        payment.setUserId(1L);
        payment.setRestaurantId(restaurantId);
        payment.setRazorpayOrderId("test_order");
        payment.setPaymentMethod(PaymentMethod.WALLET);
        payment.setStatus(PaymentStatus.COMPLETED);
        payment.setOrderSubtotal(500.0);
        payment.setRestaurantAmount(500.0);
        payment.setPlatformFee(25.0);  // 5%
        payment.setGatewayCost(10.0);  // 2%
        payment.setRestaurantGST(25.0); // 5%
        payment.setTotalAmount(566.30);
        payment.setPaidAt(java.time.LocalDateTime.now());
        
        paymentRepository.save(payment);
        
        // Generate settlement
        SettlementDTO settlement = settlementService.generateSettlement(restaurantId, startDate, endDate);
        
        // Verify fee breakdown
        assertEquals(500.0, settlement.getTotalOrderAmount());           // Food value
        assertEquals(25.0, settlement.getPlatformFeeCollected());        // 5% of 500
        assertEquals(10.0, settlement.getGatewayFeeCollected());         // 2% of 500
        assertEquals(25.0, settlement.getRestaurantGstAmount());         // 5% of 500
        // Fees GST should be calculated
        double expectedFeesGst = (payment.getPlatformFee() + payment.getGatewayCost()) * 0.18;
        assertEquals(expectedFeesGst, settlement.getFeesGstAmount(), 0.01);
    }
    
    /**
     * Test settlement for restaurant with no payments
     */
    @Test
    public void testSettlementWithNoPayments() {
        SettlementDTO settlement = settlementService.generateSettlement(restaurantId, startDate, endDate);
        
        assertNotNull(settlement);
        assertEquals(0.0, settlement.getTotalOrderAmount());
        assertEquals(0.0, settlement.getPlatformFeeCollected());
        assertEquals(0.0, settlement.getGatewayFeeCollected());
        assertEquals("PENDING", settlement.getStatus());
    }
}
