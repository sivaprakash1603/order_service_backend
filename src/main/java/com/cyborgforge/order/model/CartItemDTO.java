package com.cyborgforge.order.model;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class CartItemDTO {
    private String productId;
    private String productName;
    private Integer quantity;
    private BigDecimal priceAtAddition;
}
