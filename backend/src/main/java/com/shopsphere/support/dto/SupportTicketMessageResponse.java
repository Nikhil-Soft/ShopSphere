package com.shopsphere.support.dto;

import com.shopsphere.support.entity.SupportMessageSenderRole;
import java.time.LocalDateTime;

public record SupportTicketMessageResponse(
        Long id,
        Long ticketId,
        Long senderId,
        String senderName,
        String senderEmail,
        SupportMessageSenderRole senderRole,
        String message,
        LocalDateTime createdAt
) {}
