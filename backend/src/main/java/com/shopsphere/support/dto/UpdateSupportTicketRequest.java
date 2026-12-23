
package com.shopsphere.support.dto;

import com.shopsphere.support.entity.SupportTicketStatus;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record UpdateSupportTicketRequest(

        @NotNull(message = "Ticket status is required")
        SupportTicketStatus status,

        @NotBlank(
                message = "Admin reply cannot contain only blank spaces"
        )
        @Size(
                max = 5000,
                message = "Admin reply must not exceed 5000 characters"
        )
        String adminReply

) {}
