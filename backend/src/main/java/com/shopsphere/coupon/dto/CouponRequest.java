package com.shopsphere.coupon.dto;

import com.shopsphere.coupon.entity.DiscountType;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record CouponRequest(

        @NotBlank(message = "Coupon code is required")
        @Size(max = 50)
        String code,

        @NotNull(message = "Discount type is required")
        DiscountType discountType,

        @NotNull(message = "Discount value is required")
        @DecimalMin(value = "0.01")
        @Digits(integer = 10, fraction = 2)
        BigDecimal discountValue,

        @NotNull(message = "Minimum order amount is required")
        @DecimalMin(value = "0.00")
        @Digits(integer = 10, fraction = 2)
        BigDecimal minimumOrderAmount,

        @DecimalMin(value = "0.01")
        @Digits(integer = 10, fraction = 2)
        BigDecimal maximumDiscountAmount,

        @Min(1)
        Integer usageLimit,

        LocalDateTime startDate,

        LocalDateTime expiryDate,

        Boolean active

) {}