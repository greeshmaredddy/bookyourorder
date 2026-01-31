package com.bookyourorder.bookyourorder.settlement.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SettlementDTO {
    
    private Long id;
    private Long restaurantId;
    
    // Period
    private LocalDate settlementPeriodStart;
    private LocalDate settlementPeriodEnd;
    
    // Revenue
    private Double totalOrderAmount;
    
    // Fees collected
    private Double platformFeeCollected;
    private Double gatewayFeeCollected;
    
    // Taxes
    private Double restaurantGstAmount;
    private Double feesGstAmount;
    
    // Final amounts
    private Double amountDueToRestaurant;
    private Double totalGstOwedByRestaurant;
    
    // Status
    private String status;
    
    // Timestamps
    private LocalDateTime generatedAt;
    private LocalDateTime settledAt;
    private LocalDateTime verifiedAt;
}
