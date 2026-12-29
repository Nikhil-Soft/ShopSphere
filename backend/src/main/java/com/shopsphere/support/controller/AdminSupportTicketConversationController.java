package com.shopsphere.support.controller;

import com.shopsphere.support.dto.CreateSupportTicketMessageRequest;
import com.shopsphere.support.dto.SupportTicketMessageResponse;
import com.shopsphere.support.service.SupportTicketConversationService;
import com.shopsphere.user.entity.User;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/v1/admin/support/tickets/{ticketId}/messages")
public class AdminSupportTicketConversationController {
    private final SupportTicketConversationService conversationService;

    public AdminSupportTicketConversationController(SupportTicketConversationService conversationService) {
        this.conversationService = conversationService;
    }

    @GetMapping
    public List<SupportTicketMessageResponse> getMessages(@PathVariable Long ticketId) {
        return conversationService.getAdminMessages(ticketId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public SupportTicketMessageResponse addMessage(@PathVariable Long ticketId,
            @Valid @RequestBody CreateSupportTicketMessageRequest request,
            @AuthenticationPrincipal User admin) {
        if (admin == null) throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Authentication required");
        return conversationService.addAdminMessage(ticketId, request, admin);
    }
}
