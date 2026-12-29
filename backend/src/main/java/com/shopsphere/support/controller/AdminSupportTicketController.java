package com.shopsphere.support.controller;

import com.shopsphere.support.dto.SupportTicketResponse;
import com.shopsphere.support.dto.UpdateSupportTicketRequest;
import com.shopsphere.support.entity.SupportTicketStatus;
import com.shopsphere.support.service.SupportTicketService;
import com.shopsphere.user.entity.User;

import jakarta.validation.Valid;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/v1/admin/support/tickets")
public class AdminSupportTicketController {

    private final SupportTicketService supportTicketService;

    public AdminSupportTicketController(
            SupportTicketService supportTicketService) {
        this.supportTicketService = supportTicketService;
    }

    @GetMapping
    public Page<SupportTicketResponse> getAllTickets(
            @RequestParam(required = false) SupportTicketStatus status,
            @PageableDefault(
                    size = 10,
                    sort = "createdAt",
                    direction = Sort.Direction.DESC
            ) Pageable pageable,
            @AuthenticationPrincipal User admin) {

        if (admin == null) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Authentication required"
            );
        }

        if (status != null) {
            return supportTicketService.getTicketsByStatus(
                    status, pageable, admin
            );
        }

        return supportTicketService.getAllTickets(pageable, admin);
    }

    @GetMapping("/{id}")
    public SupportTicketResponse getTicket(
            @PathVariable Long id) {

        return supportTicketService.getTicketById(id);
    }

    @PatchMapping("/{id}/status")
    public SupportTicketResponse updateTicket(
            @PathVariable Long id,
            @Valid @RequestBody UpdateSupportTicketRequest request) {

        return supportTicketService.updateTicket(id, request);
    }
}
