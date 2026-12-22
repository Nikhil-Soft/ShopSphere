package com.shopsphere.notification.dto;

import java.time.LocalDateTime;

public record NotificationResponse(
        Long id,
        Long orderId,
        String title,
        String message,
        String notificationType,
        boolean read,
        LocalDateTime readAt,
        LocalDateTime createdAt
) {
}