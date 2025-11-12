package com.cyborgforge.order.model;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class AddressDTO {
    // Full name of the person associated with the address
    @NotBlank(message = "Full name cannot be blank")
    private String fullName;

    // Mobile number for contact at the address
    @NotBlank(message = "Mobile number cannot be blank")
    private String mobileNumber;

    @NotBlank(message = "Street cannot be blank")
    private String street;

    @NotBlank(message = "City cannot be blank")
    private String city;

    @NotBlank(message = "State cannot be blank")
    private String state;

    @NotBlank(message = "Zip code cannot be blank")
    private String zipCode;

    @NotBlank(message = "Country cannot be blank")
    private String country;
}
