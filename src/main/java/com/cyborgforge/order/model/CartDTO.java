package com.cyborgforge.order.model;

import lombok.Data;
import java.util.List;

@Data
public class CartDTO {
    private String userId;
    private List<CartItemDTO> items;
    // other fields from cart DTO if needed
}