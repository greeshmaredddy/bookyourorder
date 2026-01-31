package com.bookyourorder.bookyourorder.settlement.repository;

import com.bookyourorder.bookyourorder.settlement.entity.Settlement;
import com.bookyourorder.bookyourorder.settlement.entity.SettlementStatus;
import com.bookyourorder.bookyourorder.settlement.repository.SettlementRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
public class SettlementRepositoryTest {
    
    @Autowired
    private SettlementRepository settlementRepository;
    
    private Long restaurantId = 1L;
    
    @BeforeEach
    public void setUp() {
        settlementRepository.deleteAll();
    }
    
    private Settlement createTestSettlement() {
        Settlement settlement = new Settlement();
        settlement.setRestaurantId(restaurantId);
        settlement.setStatus(SettlementStatus.PENDING);
        settlement.setSettlementPeriodStart(LocalDate.now().minusDays(30));
        settlement.setSettlementPeriodEnd(LocalDate.now());
        settlement.setTotalOrderAmount(50000.0);
        settlement.setPlatformFeeCollected(2500.0);
        settlement.setGatewayFeeCollected(1000.0);
        settlement.setRestaurantGstAmount(9000.0);
        settlement.setFeesGstAmount(630.0);
        settlement.setAmountDueToRestaurant(50000.0);
        settlement.setTotalGstOwedByRestaurant(9630.0);
        return settlementRepository.save(settlement);
    }
    
    @Test
    public void testCreateSettlement() {
        Settlement settlement = createTestSettlement();
        
        assertNotNull(settlement.getId());
        assertEquals(restaurantId, settlement.getRestaurantId());
        assertEquals(SettlementStatus.PENDING, settlement.getStatus());
    }
    
    @Test
    public void testSettlementStatusProgression() {
        Settlement settlement = createTestSettlement();
        assertEquals(SettlementStatus.PENDING, settlement.getStatus());
        
        settlement.setStatus(SettlementStatus.SETTLED);
        settlement.setSettledAt(LocalDateTime.now());
        settlementRepository.save(settlement);
        assertEquals(SettlementStatus.SETTLED, settlement.getStatus());
        assertNotNull(settlement.getSettledAt());
        
        settlement.setStatus(SettlementStatus.PAID);
        settlementRepository.save(settlement);
        assertEquals(SettlementStatus.PAID, settlement.getStatus());
    }
    
    @Test
    public void testSettlementAmountCalculation() {
        Settlement settlement = createTestSettlement();
        
        assertEquals(50000.0, settlement.getAmountDueToRestaurant());
        assertEquals(9630.0, settlement.getTotalGstOwedByRestaurant());
    }
    
    @Test
    public void testSettlementDisputedStatus() {
        Settlement settlement = createTestSettlement();
        
        settlement.setStatus(SettlementStatus.DISPUTED);
        settlement.setNotes("Amount mismatch reported");
        settlementRepository.save(settlement);
        
        Optional<Settlement> retrieved = settlementRepository.findById(settlement.getId());
        assertTrue(retrieved.isPresent());
        assertEquals(SettlementStatus.DISPUTED, retrieved.get().getStatus());
        assertEquals("Amount mismatch reported", retrieved.get().getNotes());
    }
    
    @Test
    public void testGetSettlementsByRestaurant() {
        Settlement settlement1 = createTestSettlement();
        Settlement settlement2 = createTestSettlement();
        
        List<Settlement> settlements = settlementRepository.findByRestaurantId(restaurantId);
        assertEquals(2, settlements.size());
    }
    
    @Test
    public void testGetSettlementsByStatus() {
        Settlement settlement1 = createTestSettlement();
        settlement1.setStatus(SettlementStatus.PENDING);
        settlementRepository.save(settlement1);
        
        Settlement settlement2 = createTestSettlement();
        settlement2.setStatus(SettlementStatus.SETTLED);
        settlementRepository.save(settlement2);
        
        List<Settlement> pendingSettlements = settlementRepository.findByStatus(SettlementStatus.PENDING);
        assertEquals(1, pendingSettlements.size());
        
        List<Settlement> settledSettlements = settlementRepository.findByStatus(SettlementStatus.SETTLED);
        assertEquals(1, settledSettlements.size());
    }
    
    @Test
    public void testSettlementPeriodDates() {
        Settlement settlement = createTestSettlement();
        
        LocalDate startDate = settlement.getSettlementPeriodStart();
        LocalDate endDate = settlement.getSettlementPeriodEnd();
        
        assertNotNull(startDate);
        assertNotNull(endDate);
        assertTrue(startDate.isBefore(endDate));
    }
    
    @Test
    public void testSettlementFeeBreakdown() {
        Settlement settlement = new Settlement();
        settlement.setRestaurantId(restaurantId);
        settlement.setStatus(SettlementStatus.PENDING);
        settlement.setSettlementPeriodStart(LocalDate.now().minusDays(7));
        settlement.setSettlementPeriodEnd(LocalDate.now());
        
        settlement.setTotalOrderAmount(100000.0);
        settlement.setPlatformFeeCollected(5000.0);
        settlement.setGatewayFeeCollected(2000.0);
        settlement.setRestaurantGstAmount(18000.0);
        settlement.setFeesGstAmount(1260.0);
        settlement.setAmountDueToRestaurant(100000.0);
        settlement.setTotalGstOwedByRestaurant(19260.0);
        
        Settlement saved = settlementRepository.save(settlement);
        
        assertEquals(5000.0, saved.getPlatformFeeCollected());
        assertEquals(2000.0, saved.getGatewayFeeCollected());
        assertEquals(18000.0, saved.getRestaurantGstAmount());
    }
    
    @Test
    public void testSettlementWithDispute() {
        Settlement settlement = createTestSettlement();
        settlement.setStatus(SettlementStatus.DISPUTED);
        settlement.setNotes("Order amount mismatch");
        settlementRepository.save(settlement);
        
        Optional<Settlement> retrieved = settlementRepository.findById(settlement.getId());
        assertTrue(retrieved.isPresent());
        assertEquals(SettlementStatus.DISPUTED, retrieved.get().getStatus());
        assertEquals("Order amount mismatch", retrieved.get().getNotes());
    }
    
    @Test
    public void testSettlementTimestamps() {
        Settlement settlement = createTestSettlement();
        
        assertNotNull(settlement.getGeneratedAt());
        assertNull(settlement.getSettledAt());
        
        settlement.setStatus(SettlementStatus.SETTLED);
        settlement.setSettledAt(LocalDateTime.now());
        settlementRepository.save(settlement);
        
        Optional<Settlement> retrieved = settlementRepository.findById(settlement.getId());
        assertTrue(retrieved.isPresent());
        assertNotNull(retrieved.get().getSettledAt());
    }
    
    @Test
    public void testMultipleSettlementsPerRestaurant() {
        Settlement settlement1 = createTestSettlement();
        settlement1.setSettlementPeriodStart(LocalDate.now().minusDays(60));
        settlement1.setSettlementPeriodEnd(LocalDate.now().minusDays(30));
        settlementRepository.save(settlement1);
        
        Settlement settlement2 = createTestSettlement();
        settlement2.setSettlementPeriodStart(LocalDate.now().minusDays(30));
        settlement2.setSettlementPeriodEnd(LocalDate.now());
        settlementRepository.save(settlement2);
        
        List<Settlement> settlements = settlementRepository.findByRestaurantId(restaurantId);
        assertEquals(2, settlements.size());
    }
    
    @Test
    public void testSettlementWithZeroAmount() {
        Settlement settlement = new Settlement();
        settlement.setRestaurantId(restaurantId);
        settlement.setStatus(SettlementStatus.PENDING);
        settlement.setSettlementPeriodStart(LocalDate.now().minusDays(1));
        settlement.setSettlementPeriodEnd(LocalDate.now());
        settlement.setTotalOrderAmount(0.0);
        settlement.setAmountDueToRestaurant(0.0);
        settlementRepository.save(settlement);
        
        Optional<Settlement> retrieved = settlementRepository.findById(settlement.getId());
        assertTrue(retrieved.isPresent());
        assertEquals(0.0, retrieved.get().getTotalOrderAmount());
    }
    
    @Test
    public void testSettlementVerification() {
        Settlement settlement = createTestSettlement();
        settlement.setStatus(SettlementStatus.SETTLED);
        settlement.setSettledAt(LocalDateTime.now());
        settlementRepository.save(settlement);
        
        // Verify settlement
        settlement.setVerifiedAt(LocalDateTime.now());
        settlementRepository.save(settlement);
        
        Optional<Settlement> retrieved = settlementRepository.findById(settlement.getId());
        assertTrue(retrieved.isPresent());
        assertNotNull(retrieved.get().getVerifiedAt());
    }
    
    @Test
    public void testSettlementFilters() {
        Settlement settlement = createTestSettlement();
        settlement.setStatus(SettlementStatus.SETTLED);
        settlementRepository.save(settlement);
        
        List<Settlement> allSettlements = settlementRepository.findAll();
        assertFalse(allSettlements.isEmpty());
        
        List<Settlement> restaurantSettlements = settlementRepository.findByRestaurantId(restaurantId);
        assertTrue(restaurantSettlements.stream().anyMatch(s -> s.getId().equals(settlement.getId())));
    }
    
    @Test
    public void testSettlementCancellation() {
        Settlement settlement = createTestSettlement();
        settlement.setStatus(SettlementStatus.CANCELLED);
        settlement.setNotes("Cancelled due to dispute resolution");
        settlementRepository.save(settlement);
        
        Optional<Settlement> retrieved = settlementRepository.findById(settlement.getId());
        assertTrue(retrieved.isPresent());
        assertEquals(SettlementStatus.CANCELLED, retrieved.get().getStatus());
    }
    
    @Test
    public void testSettlementGstCalculations() {
        Settlement settlement = new Settlement();
        settlement.setRestaurantId(restaurantId);
        settlement.setStatus(SettlementStatus.PENDING);
        settlement.setSettlementPeriodStart(LocalDate.now().minusDays(7));
        settlement.setSettlementPeriodEnd(LocalDate.now());
        
        // Calculate GST: 5% restaurant GST on ₹100,000 = ₹5,000
        // Platform fee 5% = ₹5,000, Gateway fee 2% = ₹2,000
        // 18% GST on fees = (₹5,000 + ₹2,000) * 18% = ₹1,260
        settlement.setTotalOrderAmount(100000.0);
        settlement.setRestaurantGstAmount(5000.0);
        settlement.setPlatformFeeCollected(5000.0);
        settlement.setGatewayFeeCollected(2000.0);
        settlement.setFeesGstAmount(1260.0);
        settlement.setAmountDueToRestaurant(100000.0);
        settlement.setTotalGstOwedByRestaurant(6260.0);
        
        Settlement saved = settlementRepository.save(settlement);
        assertEquals(1260.0, saved.getFeesGstAmount());
    }
}
