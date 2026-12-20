package com.shopsphere.coupon.controller;

import com.shopsphere.coupon.dto.CouponValidationRequest;
import com.shopsphere.coupon.dto.CouponValidationResponse;
import com.shopsphere.coupon.service.CouponService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/coupons")
public class CouponController {

    private final CouponService couponService;

    public CouponController(CouponService couponService) {
        this.couponService = couponService;
    }

    @PostMapping("/validate")
    @ResponseStatus(HttpStatus.OK)
    public CouponValidationResponse validateCoupon(
            @Valid @RequestBody CouponValidationRequest request) {

        return couponService.validateCoupon(
                request.code(),
                request.subtotal()
        );
    }
}