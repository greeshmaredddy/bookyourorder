package com.bookyourorder.bookyourorder.payment.entity;

public enum PaymentStatus {
    PENDING,           // Payment initiated, awaiting user action
    COMPLETED,         // Payment successful
    FAILED,            // Payment failed
    CANCELLED,         // User cancelled payment
    REFUNDED,          // Payment refunded
    REFUND_PENDING     // Refund in progress
}
