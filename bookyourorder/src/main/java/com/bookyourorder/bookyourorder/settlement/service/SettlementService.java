package com.bookyourorder.bookyourorder.settlement.service;

import com.bookyourorder.bookyourorder.payment.entity.Payment;
import com.bookyourorder.bookyourorder.payment.entity.PaymentStatus;
import com.bookyourorder.bookyourorder.payment.repository.PaymentRepository;
import com.bookyourorder.bookyourorder.settlement.dto.SettlementDTO;
import com.bookyourorder.bookyourorder.settlement.entity.Settlement;
import com.bookyourorder.bookyourorder.settlement.entity.SettlementStatus;
import com.bookyourorder.bookyourorder.settlement.repository.SettlementRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class SettlementService {
    
    @Autowired
    private SettlementRepository settlementRepository;
    
    @Autowired
    private PaymentRepository paymentRepository;
    
    /**
     * Generate settlement report for a restaurant for a specific period
     * 
     * Calculates:
     * - Total order amount (food value)
     * - Platform fees collected
     * - Gateway fees collected
     * - Restaurant GST
     * - GST on fees
     */
    @Transactional
    public SettlementDTO generateSettlement(Long restaurantId, LocalDate startDate, LocalDate endDate) {
        
        // Validate inputs
        if (restaurantId == null || restaurantId <= 0) {
            throw new IllegalArgumentException("Invalid restaurant ID");
        }
        
        if (startDate.isAfter(endDate)) {
            throw new IllegalArgumentException("Start date cannot be after end date");
        }
        
        // Fetch all completed payments for this restaurant in period
        List<Payment> payments = paymentRepository.findByRestaurantIdAndStatusAndDateRange(
            restaurantId,
            PaymentStatus.COMPLETED,
            startDate,
            endDate
        );
        
        // Calculate totals (even if no payments, create settlement with 0 amounts)
        Double totalOrderAmount = 0.0;
        Double platformFeeCollected = 0.0;
        Double gatewayFeeCollected = 0.0;
        Double restaurantGstAmount = 0.0;
        Double feesGstAmount = 0.0;
        
        for (Payment payment : payments) {
            totalOrderAmount += payment.getOrderSubtotal();
            platformFeeCollected += payment.getPlatformFee();
            gatewayFeeCollected += payment.getGatewayCost();
            restaurantGstAmount += payment.getRestaurantGST();
            
            // Fees GST = 18% of (platform fee + gateway fee)
            Double feesTotal = payment.getPlatformFee() + payment.getGatewayCost();
            feesGstAmount += feesTotal * 0.18;
        }
        
        // Create settlement
        Settlement settlement = new Settlement();
        settlement.setRestaurantId(restaurantId);
        settlement.setSettlementPeriodStart(startDate);
        settlement.setSettlementPeriodEnd(endDate);
        
        // Set amounts
        settlement.setTotalOrderAmount(totalOrderAmount);
        settlement.setPlatformFeeCollected(platformFeeCollected);
        settlement.setGatewayFeeCollected(gatewayFeeCollected);
        settlement.setRestaurantGstAmount(restaurantGstAmount);
        settlement.setFeesGstAmount(feesGstAmount);
        
        // Final settlement amounts
        settlement.setAmountDueToRestaurant(totalOrderAmount);
        settlement.setTotalGstOwedByRestaurant(restaurantGstAmount);
        
        settlement.setStatus(SettlementStatus.PENDING);
        settlement.setGeneratedAt(LocalDateTime.now());
        
        Settlement saved = settlementRepository.save(settlement);
        return convertToDTO(saved);
    }
    
    /**
     * Get settlement details by ID
     */
    @Transactional(readOnly = true)
    public SettlementDTO getSettlement(Long settlementId) {
        Settlement settlement = settlementRepository.findById(settlementId)
            .orElseThrow(() -> new IllegalArgumentException("Settlement not found with ID: " + settlementId));
        
        return convertToDTO(settlement);
    }
    
    /**
     * Get all settlements for a restaurant
     */
    @Transactional(readOnly = true)
    public List<SettlementDTO> getSettlementsByRestaurant(Long restaurantId) {
        List<Settlement> settlements = settlementRepository.findByRestaurantId(restaurantId);
        return settlements.stream().map(this::convertToDTO).collect(Collectors.toList());
    }
    
    /**
     * Get settlements for restaurant in date range
     */
    @Transactional(readOnly = true)
    public List<SettlementDTO> getSettlementsByRestaurantAndDateRange(
        Long restaurantId, LocalDate startDate, LocalDate endDate) {
        
        List<Settlement> settlements = settlementRepository.findByRestaurantIdAndDateRange(
            restaurantId, startDate, endDate
        );
        return settlements.stream().map(this::convertToDTO).collect(Collectors.toList());
    }
    
    /**
     * Get pending settlements (awaiting restaurant action)
     */
    @Transactional(readOnly = true)
    public List<SettlementDTO> getPendingSettlements() {
        List<Settlement> settlements = settlementRepository.findByStatus(SettlementStatus.PENDING);
        return settlements.stream().map(this::convertToDTO).collect(Collectors.toList());
    }
    
    /**
     * Mark settlement as settled (payment sent to restaurant)
     */
    @Transactional
    public SettlementDTO markAsSettled(Long settlementId) {
        Settlement settlement = settlementRepository.findById(settlementId)
            .orElseThrow(() -> new IllegalArgumentException("Settlement not found"));
        
        settlement.setStatus(SettlementStatus.SETTLED);
        settlement.setSettledAt(LocalDateTime.now());
        
        Settlement updated = settlementRepository.save(settlement);
        return convertToDTO(updated);
    }
    
    /**
     * Mark settlement as paid (restaurant paid GST)
     */
    @Transactional
    public SettlementDTO markAsPaid(Long settlementId) {
        Settlement settlement = settlementRepository.findById(settlementId)
            .orElseThrow(() -> new IllegalArgumentException("Settlement not found"));
        
        settlement.setStatus(SettlementStatus.PAID);
        settlement.setVerifiedAt(LocalDateTime.now());
        
        Settlement updated = settlementRepository.save(settlement);
        return convertToDTO(updated);
    }
    
    /**
     * Dispute settlement
     */
    @Transactional
    public SettlementDTO disputeSettlement(Long settlementId, String reason) {
        Settlement settlement = settlementRepository.findById(settlementId)
            .orElseThrow(() -> new IllegalArgumentException("Settlement not found"));
        
        settlement.setStatus(SettlementStatus.DISPUTED);
        settlement.setNotes("DISPUTED: " + reason);
        
        Settlement updated = settlementRepository.save(settlement);
        return convertToDTO(updated);
    }
    
    /**
     * Convert Settlement entity to DTO
     */
    private SettlementDTO convertToDTO(Settlement settlement) {
        SettlementDTO dto = new SettlementDTO();
        dto.setId(settlement.getId());
        dto.setRestaurantId(settlement.getRestaurantId());
        dto.setSettlementPeriodStart(settlement.getSettlementPeriodStart());
        dto.setSettlementPeriodEnd(settlement.getSettlementPeriodEnd());
        dto.setTotalOrderAmount(settlement.getTotalOrderAmount());
        dto.setPlatformFeeCollected(settlement.getPlatformFeeCollected());
        dto.setGatewayFeeCollected(settlement.getGatewayFeeCollected());
        dto.setRestaurantGstAmount(settlement.getRestaurantGstAmount());
        dto.setFeesGstAmount(settlement.getFeesGstAmount());
        dto.setAmountDueToRestaurant(settlement.getAmountDueToRestaurant());
        dto.setTotalGstOwedByRestaurant(settlement.getTotalGstOwedByRestaurant());
        dto.setStatus(settlement.getStatus().toString());
        dto.setGeneratedAt(settlement.getGeneratedAt());
        dto.setSettledAt(settlement.getSettledAt());
        dto.setVerifiedAt(settlement.getVerifiedAt());
        return dto;
    }
}
