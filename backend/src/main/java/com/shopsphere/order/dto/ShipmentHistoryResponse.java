package com.shopsphere.order.dto;

import com.shopsphere.order.entity.OrderStatus;
import java.time.LocalDateTime;

public record ShipmentHistoryResponse(
        Long id,
        OrderStatus status,
        String description,
        LocalDateTime createdAt
) {}