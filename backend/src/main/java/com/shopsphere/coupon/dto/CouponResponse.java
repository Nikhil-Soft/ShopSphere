package com.shopsphere.coupon.dto;

import com.shopsphere.coupon.entity.DiscountType;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record CouponResponse(
        Long id,
        String code,
        DiscountType discountType,
        BigDecimal discountValue,
        BigDecimal minimumOrderAmount,
        BigDecimal maximumDiscountAmount,
        Integer usageLimit,
        Integer usageCount,
        LocalDateTime startDate,
        LocalDateTime expiryDate,
        Boolean active,
        LocalDateTime createdAt
) {}