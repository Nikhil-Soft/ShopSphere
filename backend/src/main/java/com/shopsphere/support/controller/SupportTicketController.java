
package com.shopsphere.support.controller;

import com.shopsphere.support.dto.CreateSupportTicketRequest;
import com.shopsphere.support.dto.SupportTicketResponse;
import com.shopsphere.support.service.SupportTicketService;
import com.shopsphere.user.entity.User;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api/v1/support/tickets")
public class SupportTicketController {

    private final SupportTicketService supportTicketService;

    public SupportTicketController(
            SupportTicketService supportTicketService) {
        this.supportTicketService = supportTicketService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public SupportTicketResponse createTicket(
            @Valid @RequestBody CreateSupportTicketRequest request,
            @AuthenticationPrincipal User customer) {

        validateCustomer(customer);

        return supportTicketService.createTicket(request, customer);
    }

    @GetMapping
    public List<SupportTicketResponse> getMyTickets(
            @AuthenticationPrincipal User customer) {

        validateCustomer(customer);

        return supportTicketService.getMyTickets(customer);
    }

    @GetMapping("/{id}")
    public SupportTicketResponse getMyTicket(
            @PathVariable Long id,
            @AuthenticationPrincipal User customer) {

        validateCustomer(customer);

        return supportTicketService.getMyTicket(id, customer);
    }

    private void validateCustomer(User customer) {
        if (customer == null) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Authentication required"
            );
        }
    }
}
