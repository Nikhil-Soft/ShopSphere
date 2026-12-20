package com.shopsphere.order.dto;

import com.shopsphere.order.entity.OrderStatus;
import com.shopsphere.order.entity.PaymentMethod;
import com.shopsphere.order.entity.PaymentStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record OrderResponse(
        Long orderId,
        OrderStatus status,
        PaymentMethod paymentMethod,
        PaymentStatus paymentStatus,
        BigDecimal subtotalAmount,
        BigDecimal discountAmount,
        String couponCode,
        BigDecimal totalAmount,
        String shippingFirstName,
        String shippingLastName,
        String shippingPhone,
        String shippingAddressLine1,
        String shippingAddressLine2,
        String shippingCity,
        String shippingState,
        String shippingPostalCode,
        String shippingCountry,
        List<OrderItemResponse> items,
        LocalDateTime createdAt
) {}