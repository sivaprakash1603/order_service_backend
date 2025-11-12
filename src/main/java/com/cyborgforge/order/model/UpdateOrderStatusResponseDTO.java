package com.cyborgforge.order.model;
import lombok.Data;

import java.math.BigDecimal;

import jakarta.validation.constraints.NotNull;
/**
 * Response DTO for updating order status
 */
@Data
public class UpdateOrderStatusResponseDTO {
    @NotNull(message = "Order ID cannot be null")
    private String orderId;
    private String status;
    private BigDecimal totalAmount;
}
