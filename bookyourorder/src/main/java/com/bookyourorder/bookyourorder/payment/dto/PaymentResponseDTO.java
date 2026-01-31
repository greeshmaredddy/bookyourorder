package com.bookyourorder.bookyourorder.payment.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PaymentResponseDTO {
    private Long paymentId;
    private Long orderId;
    private String razorpayOrderId;
    private Double amount;
    private String status;
    private String paymentMethod;
    private String checkoutUrl;  // URL for frontend to redirect
}
