
package com.shopsphere.support.dto;

import com.shopsphere.support.entity.SupportTicketCategory;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record CreateSupportTicketRequest(

        @Positive(message = "Order ID must be greater than zero")
        Long orderId,

        @NotNull(message = "Please select a support category")
        SupportTicketCategory category,

        @NotBlank(message = "Subject is required")
        @Size(
                max = 150,
                message = "Subject must not exceed 150 characters"
        )
        String subject,

        @NotBlank(message = "Message is required")
        @Size(
                max = 5000,
                message = "Message must not exceed 5000 characters"
        )
        String message

) {}
