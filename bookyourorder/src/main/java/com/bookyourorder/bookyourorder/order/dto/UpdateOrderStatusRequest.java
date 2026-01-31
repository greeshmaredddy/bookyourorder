package com.bookyourorder.bookyourorder.order.dto;

import com.bookyourorder.bookyourorder.order.entity.OrderStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UpdateOrderStatusRequest {
    
    private OrderStatus status; // New status to update
    private String adminNotes; // Optional notes from admin
    private Long adminId; // ID of admin making the update
}
