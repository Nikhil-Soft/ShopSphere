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

        // Shipment tracking information
        String courierName,
        String trackingNumber,
        LocalDateTime shippedAt,
        LocalDateTime deliveredAt,
        LocalDateTime estimatedDeliveryAt,
        List<ShipmentHistoryResponse> shipmentHistory,
        List<OrderItemResponse> items,
        LocalDateTime createdAt
) {}