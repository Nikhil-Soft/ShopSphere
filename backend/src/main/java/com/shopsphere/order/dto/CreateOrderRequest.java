package com.shopsphere.order.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

public record CreateOrderRequest(

        @NotBlank
        String shippingFirstName,

        String shippingLastName,

        @NotBlank
        String shippingPhone,

        @NotBlank
        String shippingAddressLine1,

        String shippingAddressLine2,

        @NotBlank
        String shippingCity,

        @NotBlank
        String shippingState,

        @NotBlank
        String shippingPostalCode,

        @NotBlank
        String shippingCountry,

        @NotEmpty(message = "Order must contain at least one item")
        @Size(max = 50, message = "Maximum 50 different items per order")
        List<@Valid @NotNull OrderItemRequest> items,

        @Size(max = 50)
        String couponCode
) {}
