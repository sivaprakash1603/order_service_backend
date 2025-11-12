package com.cyborgforge.order.model;

public enum OrderStatus {
    PENDING_PAYMENT,
    AWAITING_PAYMENT_CONFIRMATION,
    PAYMENT_FAILED,
    PROCESSING,
    SHIPPED,
    DELIVERED,
    CANCELED_BY_USER,
    CANCELED_BY_SYSTEM,
    REFUNDED
}
