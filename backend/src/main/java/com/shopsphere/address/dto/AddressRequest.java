package com.shopsphere.address.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record AddressRequest(

        @NotBlank
        @Size(max = 150)
        String fullName,

        @NotBlank
        @Pattern(regexp = "^[0-9+() -]{7,20}$")
        String phoneNumber,

        @NotBlank
        @Size(max = 255)
        String addressLine1,

        @Size(max = 255)
        String addressLine2,

        @NotBlank
        @Size(max = 100)
        String city,

        @NotBlank
        @Size(max = 100)
        String state,

        @NotBlank
        @Size(max = 100)
        String country,

        @NotBlank
        @Pattern(regexp = "^[A-Za-z0-9 -]{3,12}$")
        String postalCode,

        @Size(max = 30)
        String addressType,

        boolean defaultAddress

) {}
