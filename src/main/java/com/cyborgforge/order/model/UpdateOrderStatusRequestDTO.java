package com.cyborgforge.order.model;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class UpdateOrderStatusRequestDTO {
    @NotNull(message = "Status cannot be null")
    private String status;
}
