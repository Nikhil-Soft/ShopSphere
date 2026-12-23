package com.shopsphere.support.controller;

import com.shopsphere.support.dto.SupportTicketResponse;
import com.shopsphere.support.dto.UpdateSupportTicketRequest;
import com.shopsphere.support.service.SupportTicketService;

import jakarta.validation.Valid;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.data.domain.Sort;

import org.springframework.web.bind.annotation.*;
import com.shopsphere.support.entity.SupportTicketStatus;

@RestController
@RequestMapping("/api/v1/admin/support/tickets")
public class AdminSupportTicketController {

    private final SupportTicketService supportTicketService;

    public AdminSupportTicketController(
            SupportTicketService supportTicketService) {
        this.supportTicketService = supportTicketService;
    }

    // Admin: Get all tickets with pagination
//    @GetMapping
//    public Page<SupportTicketResponse> getAllTickets(
//            @PageableDefault(
//                    size = 10,
//                    sort = "createdAt",
//                    direction = Sort.Direction.DESC
//            ) Pageable pageable) {
//
//        return supportTicketService.getAllTickets(pageable);
//    }


    @GetMapping
    public Page<SupportTicketResponse> getAllTickets(
            @RequestParam(required = false) SupportTicketStatus status,
            @PageableDefault(
                    size = 10,
                    sort = "createdAt",
                    direction = Sort.Direction.DESC
            ) Pageable pageable) {

        if (status != null) {
            return supportTicketService.getTicketsByStatus(status, pageable);
        }

        return supportTicketService.getAllTickets(pageable);
    }


    // Admin: Get ticket by ID
    @GetMapping("/{id}")
    public SupportTicketResponse getTicket(
            @PathVariable Long id) {

        return supportTicketService.getTicketById(id);
    }

    // Admin: Update ticket status and reply
    @PatchMapping("/{id}/status")
    public SupportTicketResponse updateTicket(
            @PathVariable Long id,
            @Valid @RequestBody UpdateSupportTicketRequest request) {

        return supportTicketService.updateTicket(id, request);
    }
}
