package com.shopsphere.coupon.controller;

import com.shopsphere.coupon.dto.CouponRequest;
import com.shopsphere.coupon.dto.CouponResponse;
import com.shopsphere.coupon.service.CouponService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/admin/coupons")
public class AdminCouponController {

    private final CouponService couponService;

    public AdminCouponController(CouponService couponService) {
        this.couponService = couponService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CouponResponse createCoupon(
            @Valid @RequestBody CouponRequest request) {

        return couponService.createCoupon(request);
    }

    @GetMapping
    public List<CouponResponse> getAllCoupons() {
        return couponService.getAllCoupons();
    }

    @GetMapping("/{id}")
    public CouponResponse getCouponById(
            @PathVariable Long id) {

        return couponService.getCouponById(id);
    }

    @PutMapping("/{id}")
    public CouponResponse updateCoupon(
            @PathVariable Long id,
            @Valid @RequestBody CouponRequest request) {

        return couponService.updateCoupon(id, request);
    }

    @PatchMapping("/{id}/status")
    public CouponResponse updateCouponStatus(
            @PathVariable Long id,
            @RequestParam boolean active) {

        return couponService.updateCouponStatus(id, active);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteCoupon(@PathVariable Long id) {
        couponService.deleteCoupon(id);
    }
}