package com.shopsphere.coupon.dto;

import com.shopsphere.coupon.entity.DiscountType;

import java.math.BigDecimal;

public record CouponValidationResponse(

        String code,
        DiscountType discountType,
        BigDecimal subtotal,
        BigDecimal discountAmount,
        BigDecimal totalAfterDiscount,
        String message

) {}