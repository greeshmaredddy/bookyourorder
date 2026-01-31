package com.bookyourorder.bookyourorder.settlement.entity;

public enum SettlementStatus {
    PENDING,      // Generated, awaiting restaurant action
    SETTLED,      // Restaurant received the amount
    PAID,         // Restaurant paid the GST
    DISPUTED,     // Issue with settlement
    CANCELLED     // Settlement cancelled
}
