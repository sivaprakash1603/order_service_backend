package com.cyborgforge.order.model;

import jakarta.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Embeddable
public class Address {
    // Full name of the recipient or resident at the address
    private String fullName;

    // Mobile number associated with this address for contact
    private String mobileNumber;

    private String street;
    private String city;
    private String state;
    private String zipCode;
    private String country;
}
