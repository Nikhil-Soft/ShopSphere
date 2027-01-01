package com.shopsphere.address.dto;

import java.time.LocalDateTime;

public record AddressResponse(
        Long id,
        String fullName,
        String phoneNumber,
        String addressLine1,
        String addressLine2,
        String city,
        String state,
        String country,
        String postalCode,
        String addressType,
        boolean defaultAddress,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {}
