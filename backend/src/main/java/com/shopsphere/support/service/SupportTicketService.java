package com.shopsphere.support.service;

import com.shopsphere.order.entity.Order;
import com.shopsphere.order.repository.OrderRepository;
import com.shopsphere.support.dto.CreateSupportTicketRequest;
import com.shopsphere.support.dto.SupportTicketResponse;
import com.shopsphere.support.dto.UpdateSupportTicketRequest;
import com.shopsphere.support.entity.SupportTicket;
import com.shopsphere.support.entity.SupportTicketStatus;
import com.shopsphere.support.repository.SupportTicketRepository;
import com.shopsphere.user.entity.User;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import com.shopsphere.support.entity.SupportTicketStatus;

@Service
@Transactional
public class SupportTicketService {

    private final SupportTicketRepository supportTicketRepository;
    private final OrderRepository orderRepository;

    public SupportTicketService(
            SupportTicketRepository supportTicketRepository,
            OrderRepository orderRepository) {
        this.supportTicketRepository = supportTicketRepository;
        this.orderRepository = orderRepository;
    }

    public SupportTicketResponse createTicket(
            CreateSupportTicketRequest request,
            User customer) {

        SupportTicket ticket = new SupportTicket();

        ticket.setCustomer(customer);
        ticket.setCategory(request.category());
        ticket.setSubject(request.subject().trim());
        ticket.setMessage(request.message().trim());
        ticket.setStatus(SupportTicketStatus.OPEN);

        if (request.orderId() != null) {
            Order order = orderRepository
                    .findByIdAndUser_Id(request.orderId(), customer.getId())
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.NOT_FOUND,
                            "Order not found for this customer"
                    ));

            ticket.setOrder(order);
        }

        return toResponse(supportTicketRepository.save(ticket));
    }

    @Transactional(readOnly = true)
    public List<SupportTicketResponse> getMyTickets(User customer) {

        return supportTicketRepository
                .findByCustomer_IdOrderByCreatedAtDesc(customer.getId())
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public SupportTicketResponse getMyTicket(
            Long ticketId,
            User customer) {

        SupportTicket ticket = supportTicketRepository
                .findByIdAndCustomer_Id(ticketId, customer.getId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Support ticket not found"
                ));

        return toResponse(ticket);
    }

//    @Transactional(readOnly = true)
//    public List<SupportTicketResponse> getAllTickets() {
//
//        return supportTicketRepository
//                .findAllByOrderByCreatedAtDesc()
//                .stream()
//                .map(this::toResponse)
//                .toList();
//    }

    public SupportTicketResponse updateTicket(
            Long ticketId,
            UpdateSupportTicketRequest request) {

        SupportTicket ticket = supportTicketRepository
                .findById(ticketId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Support ticket not found"
                ));

        ticket.setStatus(request.status());

        if (request.adminReply() != null) {
            ticket.setAdminReply(
                    request.adminReply().isBlank()
                            ? null
                            : request.adminReply().trim()
            );
        }

        return toResponse(ticket);
    }

    private SupportTicketResponse toResponse(SupportTicket ticket) {

        User customer = ticket.getCustomer();

        String firstName = customer.getFirstName() == null
                ? ""
                : customer.getFirstName().trim();

        String lastName = customer.getLastName() == null
                ? ""
                : customer.getLastName().trim();

        String customerName = (firstName + " " + lastName).trim();

        if (customerName.isBlank()) {
            customerName = customer.getEmail();
        }

        return new SupportTicketResponse(
                ticket.getId(),
                ticket.getOrder() != null
                        ? ticket.getOrder().getId()
                        : null,
                customerName,
                customer.getEmail(),
                ticket.getCategory(),
                ticket.getSubject(),
                ticket.getMessage(),
                ticket.getStatus(),
                ticket.getAdminReply(),
                ticket.getCreatedAt(),
                ticket.getUpdatedAt()
        );
    }

    @Transactional(readOnly = true)
    public Page<SupportTicketResponse> getAllTickets(Pageable pageable) {

        return supportTicketRepository
                .findAllByOrderByCreatedAtDesc(pageable)
                .map(this::toResponse);
    }

    @Transactional(readOnly = true)
    public SupportTicketResponse getTicketById(Long ticketId) {

        SupportTicket ticket = supportTicketRepository.findById(ticketId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Support ticket not found"
                ));

        return toResponse(ticket);
    }

    @Transactional(readOnly = true)
    public Page<SupportTicketResponse> getTicketsByStatus(
            SupportTicketStatus status,
            Pageable pageable) {

        return supportTicketRepository
                .findByStatusOrderByCreatedAtDesc(status, pageable)
                .map(this::toResponse);
    }
}
