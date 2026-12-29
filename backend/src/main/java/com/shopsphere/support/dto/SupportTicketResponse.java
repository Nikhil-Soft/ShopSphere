package com.shopsphere.support.dto;

import com.shopsphere.support.entity.SupportTicketCategory;
import com.shopsphere.support.entity.SupportTicketStatus;

import java.time.LocalDateTime;

public record SupportTicketResponse(
        Long id,
        Long orderId,
        String customerName,
        String customerEmail,
        SupportTicketCategory category,
        String subject,
        String message,
        SupportTicketStatus status,
        String adminReply,
        LocalDateTime createdAt,
        LocalDateTime updatedAt,
        Long unreadCount
) {}
