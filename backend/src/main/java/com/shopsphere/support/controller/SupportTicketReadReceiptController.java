package com.shopsphere.support.controller;

import com.shopsphere.support.dto.SupportUnreadCountResponse;
import com.shopsphere.support.service.SupportTicketReadReceiptService;
import com.shopsphere.user.entity.User;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/v1/support/tickets")
public class SupportTicketReadReceiptController {

    private final SupportTicketReadReceiptService readReceiptService;

    public SupportTicketReadReceiptController(SupportTicketReadReceiptService readReceiptService) {
        this.readReceiptService = readReceiptService;
    }

    @GetMapping("/unread-count")
    public SupportUnreadCountResponse getUnreadCount(@AuthenticationPrincipal User customer) {
        validateCustomer(customer);
        return new SupportUnreadCountResponse(readReceiptService.getCustomerUnreadCount(customer));
    }

    @PatchMapping("/{ticketId}/messages/read")
    public MarkReadResponse markMessagesRead(
            @PathVariable Long ticketId,
            @AuthenticationPrincipal User customer) {
        validateCustomer(customer);
        return new MarkReadResponse(readReceiptService.markCustomerMessagesAsRead(ticketId, customer));
    }

    private void validateCustomer(User customer) {
        if (customer == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Authentication required");
        }
    }

    public record MarkReadResponse(int markedRead) {}
}
