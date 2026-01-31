package com.bookyourorder.bookyourorder.order.dto;

import com.bookyourorder.bookyourorder.order.entity.OrderStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class OrderDTO {
    
    private Long id;
    private String orderNumber;
    private Long restaurantId;
    private Long userId;
    private OrderStatus status;
    private Double subtotal;
    private Double totalDiscount;
    private Double totalAmount;
    
    // Fee breakdown
    private Double platformFee;      // 5% of order amount
    private Double gatewayFee;       // 2% of order amount
    private Double feesGst;          // 18% GST on (platformFee + gatewayFee)
    private Double restaurantGst;    // Restaurant's GST percentage
    private Double customerTotal;    // What customer pays (totalAmount + platformFee + gatewayFee + feesGst)
    
    private String waiterNotes;
    private String adminNotes;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private LocalDateTime completedAt;
    private LocalDateTime lastStatusUpdateTime;
    private List<OrderItemDTO> items;
}
