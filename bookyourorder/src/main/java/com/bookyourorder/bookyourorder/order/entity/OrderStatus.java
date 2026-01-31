package com.bookyourorder.bookyourorder.order.entity;

public enum OrderStatus {
    ACCEPTED("Accepted"),
    CONFIRMED("Confirmed"),
    PREPARING("Preparing"),
    READY_TO_PICK("Ready to Pick"),
    DELIVERED("Delivered");

    private final String displayName;

    OrderStatus(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
