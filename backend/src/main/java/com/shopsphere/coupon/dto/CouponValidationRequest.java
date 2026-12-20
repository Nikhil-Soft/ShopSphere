package com.shopsphere.coupon.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record CouponValidationRequest(

        @NotBlank(message = "Coupon code is required")
        @Size(max = 50)
        String code,

        @NotNull(message = "Subtotal is required")
        @DecimalMin(value = "0.01", message = "Subtotal must be greater than zero")
        @Digits(integer = 10, fraction = 2)
        BigDecimal subtotal

) {}