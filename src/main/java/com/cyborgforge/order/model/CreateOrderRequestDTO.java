package com.cyborgforge.order.model;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

// For this version, we assume the order is created from the user's current cart.
// The request will primarily contain the shipping address.
@Data
public class CreateOrderRequestDTO {
    @NotNull(message = "Shipping address cannot be null")
    @Valid
    private AddressDTO shippingAddress;
    // Optionally, could include billingAddress if different
    // private AddressDTO billingAddress;
}