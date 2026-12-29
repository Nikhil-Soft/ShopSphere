package com.shopsphere.support.controller;

import com.shopsphere.support.dto.SupportUnreadCountResponse;
import com.shopsphere.support.service.SupportTicketReadReceiptService;
import com.shopsphere.user.entity.User;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/v1/admin/support/tickets")
public class AdminSupportTicketReadReceiptController {

    private final SupportTicketReadReceiptService readReceiptService;

    public AdminSupportTicketReadReceiptController(SupportTicketReadReceiptService readReceiptService) {
        this.readReceiptService = readReceiptService;
    }

    @GetMapping("/unread-count")
    public SupportUnreadCountResponse getUnreadCount(@AuthenticationPrincipal User admin) {
        validateAdmin(admin);
        return new SupportUnreadCountResponse(readReceiptService.getAdminUnreadCount(admin));
    }

    @PatchMapping("/{ticketId}/messages/read")
    public MarkReadResponse markMessagesRead(
            @PathVariable Long ticketId,
            @AuthenticationPrincipal User admin) {
        validateAdmin(admin);
        return new MarkReadResponse(readReceiptService.markAdminMessagesAsRead(ticketId, admin));
    }

    private void validateAdmin(User admin) {
        if (admin == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Authentication required");
        }
    }

    public record MarkReadResponse(int markedRead) {}
}
