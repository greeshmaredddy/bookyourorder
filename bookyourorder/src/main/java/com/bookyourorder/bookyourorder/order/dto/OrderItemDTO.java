package com.bookyourorder.bookyourorder.order.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class OrderItemDTO {
    
    private Long id;
    private Long menuItemId;
    private String menuItemName;
    private Integer quantity;
    private Double unitPrice;
    private Double subtotal;
    private Double discountPercentage;
    private Double discountAmount;
    private Double total;
    private String specialInstructions;
}
