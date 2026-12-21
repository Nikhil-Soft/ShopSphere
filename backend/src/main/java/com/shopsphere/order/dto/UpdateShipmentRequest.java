package com.shopsphere.order.dto;

import com.shopsphere.order.entity.OrderStatus;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

public record UpdateShipmentRequest(

        @NotBlank(message = "Courier name is required")
        String courierName,

        @NotBlank(message = "Tracking number is required")
        String trackingNumber,

        @NotNull(message = "Estimated delivery date is required")
        @FutureOrPresent(message = "Estimated delivery date cannot be in the past")
        LocalDateTime estimatedDeliveryAt,

        @NotNull(message = "Order status is required")
        OrderStatus status

) {}