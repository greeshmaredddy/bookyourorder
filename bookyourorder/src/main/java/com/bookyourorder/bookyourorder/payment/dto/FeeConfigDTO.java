package com.bookyourorder.bookyourorder.payment.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class FeeConfigDTO {
    private Double platformFeePercentage;    // 5%
    private Double gatewayFeePercentage;     // 2%
    private Double feesGstPercentage;        // 18% GST on (platform + gateway fees)
    private Double restaurantGstPercentage;  // Varies per restaurant (5%, 18%, etc.)
    private String currency;                 // INR, USD, etc
    private String description;              // Fee breakdown explanation
}
