package com.shopsphere.coupon.service;

import com.shopsphere.coupon.dto.CouponValidationResponse;
import com.shopsphere.coupon.entity.Coupon;
import com.shopsphere.coupon.entity.DiscountType;
import com.shopsphere.coupon.repository.CouponRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.Locale;

import com.shopsphere.coupon.dto.CouponRequest;
import com.shopsphere.coupon.dto.CouponResponse;

import java.util.List;

@Service
public class CouponService {

    private final CouponRepository couponRepository;

    public CouponService(CouponRepository couponRepository) {
        this.couponRepository = couponRepository;
    }

    @Transactional(readOnly = true)
    public CouponValidationResponse validateCoupon(
            String code,
            BigDecimal subtotal) {

        if (subtotal == null || subtotal.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                    "Order subtotal must be greater than zero"
            );
        }

        String normalizedCode = code.trim().toUpperCase(Locale.ROOT);

        Coupon coupon = couponRepository
                .findByCodeIgnoreCase(normalizedCode)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Invalid coupon code"
                        )
                );

        validateCouponEligibility(coupon, subtotal);

        BigDecimal discount = calculateDiscount(coupon, subtotal);

        BigDecimal finalAmount = subtotal.subtract(discount)
                .setScale(2, RoundingMode.HALF_UP);

        return new CouponValidationResponse(
                coupon.getCode(),
                coupon.getDiscountType(),
                subtotal.setScale(2, RoundingMode.HALF_UP),
                discount,
                finalAmount,
                "Coupon applied successfully"
        );
    }

    private void validateCouponEligibility(
            Coupon coupon,
            BigDecimal subtotal) {

        LocalDateTime now = LocalDateTime.now();

        if (!Boolean.TRUE.equals(coupon.getActive())) {
            throw new IllegalArgumentException(
                    "This coupon is currently inactive"
            );
        }

        if (coupon.getStartDate() != null
                && now.isBefore(coupon.getStartDate())) {

            throw new IllegalArgumentException(
                    "This coupon is not active yet"
            );
        }

        if (coupon.getExpiryDate() != null
                && now.isAfter(coupon.getExpiryDate())) {

            throw new IllegalArgumentException(
                    "This coupon has expired"
            );
        }

        if (coupon.getUsageLimit() != null
                && coupon.getUsageCount() >= coupon.getUsageLimit()) {

            throw new IllegalArgumentException(
                    "This coupon has reached its usage limit"
            );
        }

        if (subtotal.compareTo(coupon.getMinimumOrderAmount()) < 0) {
            throw new IllegalArgumentException(
                    "Minimum order amount for this coupon is ₹"
                            + coupon.getMinimumOrderAmount()
            );
        }

        if (coupon.getDiscountType() == DiscountType.PERCENTAGE
                && coupon.getDiscountValue().compareTo(
                new BigDecimal("100")) > 0) {

            throw new IllegalArgumentException(
                    "Invalid percentage discount configuration"
            );
        }
    }

    private BigDecimal calculateDiscount(
            Coupon coupon,
            BigDecimal subtotal) {

        BigDecimal discount;

        if (coupon.getDiscountType() == DiscountType.PERCENTAGE) {

            discount = subtotal
                    .multiply(coupon.getDiscountValue())
                    .divide(
                            new BigDecimal("100"),
                            2,
                            RoundingMode.HALF_UP
                    );

            if (coupon.getMaximumDiscountAmount() != null
                    && discount.compareTo(
                    coupon.getMaximumDiscountAmount()) > 0) {

                discount = coupon.getMaximumDiscountAmount();
            }

        } else {

            discount = coupon.getDiscountValue();
        }

        // Discount cannot exceed the order subtotal.
        if (discount.compareTo(subtotal) > 0) {
            discount = subtotal;
        }

        return discount.setScale(2, RoundingMode.HALF_UP);
    }

    @Transactional
    public CouponResponse createCoupon(CouponRequest request) {

        String code = normalizeCode(request.code());

        if (couponRepository.existsByCodeIgnoreCase(code)) {
            throw new IllegalArgumentException(
                    "Coupon code already exists"
            );
        }

        validateCouponConfiguration(request);

        Coupon coupon = new Coupon();
        updateCouponFields(coupon, request, code);

        return mapToResponse(couponRepository.save(coupon));
    }

    @Transactional(readOnly = true)
    public List<CouponResponse> getAllCoupons() {

        return couponRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public CouponResponse getCouponById(Long id) {

        Coupon coupon = couponRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException("Coupon not found")
                );

        return mapToResponse(coupon);
    }

    @Transactional
    public CouponResponse updateCoupon(
            Long id,
            CouponRequest request) {

        Coupon coupon = couponRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException("Coupon not found")
                );

        String code = normalizeCode(request.code());

        couponRepository.findByCodeIgnoreCase(code)
                .filter(existing -> !existing.getId().equals(id))
                .ifPresent(existing -> {
                    throw new IllegalArgumentException(
                            "Coupon code already exists"
                    );
                });

        validateCouponConfiguration(request);

        updateCouponFields(coupon, request, code);

        return mapToResponse(couponRepository.save(coupon));
    }

    @Transactional
    public CouponResponse updateCouponStatus(
            Long id,
            boolean active) {

        Coupon coupon = couponRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException("Coupon not found")
                );

        coupon.setActive(active);

        return mapToResponse(couponRepository.save(coupon));
    }

    /*
     * Soft delete:
     * Keep the coupon record for historical reporting.
     * A deleted coupon cannot be used again.
     */
    @Transactional
    public void deleteCoupon(Long id) {

        Coupon coupon = couponRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException("Coupon not found")
                );

        coupon.setActive(false);

        couponRepository.save(coupon);
    }

    private String normalizeCode(String code) {

        if (code == null || code.isBlank()) {
            throw new IllegalArgumentException(
                    "Coupon code is required"
            );
        }

        return code.trim().toUpperCase(Locale.ROOT);
    }

    private void validateCouponConfiguration(CouponRequest request) {

        if (request.discountType() == DiscountType.PERCENTAGE
                && request.discountValue().compareTo(
                new BigDecimal("100")) > 0) {

            throw new IllegalArgumentException(
                    "Percentage discount cannot exceed 100"
            );
        }

        if (request.discountType() == DiscountType.FIXED
                && request.maximumDiscountAmount() != null) {

            throw new IllegalArgumentException(
                    "Maximum discount amount is only applicable to percentage coupons"
            );
        }

        if (request.expiryDate() != null
                && request.startDate() != null
                && !request.expiryDate().isAfter(request.startDate())) {

            throw new IllegalArgumentException(
                    "Expiry date must be after start date"
            );
        }

        if (request.usageLimit() != null && request.usageLimit() < 1) {
            throw new IllegalArgumentException(
                    "Usage limit must be at least 1"
            );
        }
    }

    private void updateCouponFields(
            Coupon coupon,
            CouponRequest request,
            String code) {

        coupon.setCode(code);
        coupon.setDiscountType(request.discountType());
        coupon.setDiscountValue(request.discountValue());
        coupon.setMinimumOrderAmount(request.minimumOrderAmount());
        coupon.setMaximumDiscountAmount(
                request.maximumDiscountAmount()
        );
        coupon.setUsageLimit(request.usageLimit());
        coupon.setStartDate(request.startDate());
        coupon.setExpiryDate(request.expiryDate());

        if (request.active() != null) {
            coupon.setActive(request.active());
        }
    }

    private CouponResponse mapToResponse(Coupon coupon) {

        return new CouponResponse(
                coupon.getId(),
                coupon.getCode(),
                coupon.getDiscountType(),
                coupon.getDiscountValue(),
                coupon.getMinimumOrderAmount(),
                coupon.getMaximumDiscountAmount(),
                coupon.getUsageLimit(),
                coupon.getUsageCount(),
                coupon.getStartDate(),
                coupon.getExpiryDate(),
                coupon.getActive(),
                coupon.getCreatedAt()
        );
    }

    @Transactional
    public CouponValidationResponse applyCouponForOrder(
            String code,
            BigDecimal subtotal) {

        if (code == null || code.isBlank()) {
            throw new IllegalArgumentException(
                    "Coupon code is required"
            );
        }

        String normalizedCode = code.trim().toUpperCase(Locale.ROOT);

        Coupon coupon = couponRepository
                .findByCodeForUpdate(normalizedCode)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Invalid coupon code"
                        )
                );

        validateCouponEligibility(coupon, subtotal);

        BigDecimal discount = calculateDiscount(coupon, subtotal);

        BigDecimal finalAmount = subtotal.subtract(discount)
                .setScale(2, RoundingMode.HALF_UP);

        // Increment usage inside the current order transaction.
        coupon.setUsageCount(coupon.getUsageCount() + 1);

        couponRepository.save(coupon);

        return new CouponValidationResponse(
                coupon.getCode(),
                coupon.getDiscountType(),
                subtotal.setScale(2, RoundingMode.HALF_UP),
                discount,
                finalAmount,
                "Coupon applied successfully"
        );
    }

    @Transactional
    public void releaseCouponUsage(String code) {

        if (code == null || code.isBlank()) {
            return;
        }

        String normalizedCode = code.trim().toUpperCase(Locale.ROOT);

        Coupon coupon = couponRepository
                .findByCodeForUpdate(normalizedCode)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Coupon not found: " + normalizedCode
                        )
                );

        int currentUsage = coupon.getUsageCount() == null
                ? 0
                : coupon.getUsageCount();

        if (currentUsage > 0) {
            coupon.setUsageCount(currentUsage - 1);
            couponRepository.save(coupon);
        }
    }

}