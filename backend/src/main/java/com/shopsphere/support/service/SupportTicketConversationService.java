package com.shopsphere.support.service;

import com.shopsphere.support.dto.CreateSupportTicketMessageRequest;
import com.shopsphere.support.dto.SupportTicketMessageResponse;
import com.shopsphere.support.entity.SupportMessageSenderRole;
import com.shopsphere.support.entity.SupportTicket;
import com.shopsphere.support.entity.SupportTicketMessage;
import com.shopsphere.support.entity.SupportTicketStatus;
import com.shopsphere.support.repository.SupportTicketMessageRepository;
import com.shopsphere.support.repository.SupportTicketRepository;
import com.shopsphere.user.entity.User;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

@Service
@Transactional
public class SupportTicketConversationService {
    private final SupportTicketRepository ticketRepository;
    private final SupportTicketMessageRepository messageRepository;
    private final SimpMessagingTemplate messagingTemplate;

    public SupportTicketConversationService(SupportTicketRepository ticketRepository,
                                            SupportTicketMessageRepository messageRepository,
                                            SimpMessagingTemplate messagingTemplate) {
        this.ticketRepository = ticketRepository;
        this.messageRepository = messageRepository;
        this.messagingTemplate = messagingTemplate;
    }

    @Transactional(readOnly = true)
    public List<SupportTicketMessageResponse> getCustomerMessages(Long ticketId, User customer) {
        SupportTicket ticket = ticketRepository.findByIdAndCustomer_Id(ticketId, customer.getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Support ticket not found"));
        return getMessages(ticket.getId());
    }

    @Transactional(readOnly = true)
    public List<SupportTicketMessageResponse> getAdminMessages(Long ticketId) {
        requireTicket(ticketId);
        return getMessages(ticketId);
    }

    public SupportTicketMessageResponse addCustomerMessage(Long ticketId,
            CreateSupportTicketMessageRequest request, User customer) {
        SupportTicket ticket = ticketRepository.findByIdAndCustomer_Id(ticketId, customer.getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Support ticket not found"));
        return addMessage(ticket, request, customer, SupportMessageSenderRole.CUSTOMER);
    }

    public SupportTicketMessageResponse addAdminMessage(Long ticketId,
            CreateSupportTicketMessageRequest request, User admin) {
        SupportTicket ticket = requireTicket(ticketId);
        return addMessage(ticket, request, admin, SupportMessageSenderRole.ADMIN);
    }

//    private SupportTicketMessageResponse addMessage(SupportTicket ticket,
//            CreateSupportTicketMessageRequest request, User sender, SupportMessageSenderRole role) {
//        if (ticket.getStatus() == SupportTicketStatus.CLOSED) {
//            throw new ResponseStatusException(HttpStatus.CONFLICT, "Closed tickets cannot receive new messages");
//        }
//        SupportTicketMessage message = new SupportTicketMessage();
//        message.setTicket(ticket);
//        message.setSender(sender);
//        message.setSenderRole(role);
//        message.setMessage(request.message().trim());
//        return toResponse(messageRepository.save(message));
//    }

    private SupportTicketMessageResponse addMessage(
            SupportTicket ticket,
            CreateSupportTicketMessageRequest request,
            User sender,
            SupportMessageSenderRole role) {

        if (ticket.getStatus() == SupportTicketStatus.CLOSED) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Closed tickets cannot receive new messages"
            );
        }

        SupportTicketMessage message = new SupportTicketMessage();

        message.setTicket(ticket);
        message.setSender(sender);
        message.setSenderRole(role);
        message.setMessage(request.message().trim());

        SupportTicketMessage savedMessage =
                messageRepository.save(message);

        SupportTicketMessageResponse response =
                toResponse(savedMessage);

        Long ticketId = ticket.getId();

        // Publish only after the database transaction commits.
        TransactionSynchronizationManager.registerSynchronization(
                new TransactionSynchronization() {
                    @Override
                    public void afterCommit() {
                        messagingTemplate.convertAndSend(
                                "/topic/support/tickets/" + ticketId,
                                response
                        );
                    }
                }
        );

        return response;
    }

    private SupportTicket requireTicket(Long ticketId) {
        return ticketRepository.findById(ticketId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Support ticket not found"));
    }

    private List<SupportTicketMessageResponse> getMessages(Long ticketId) {
        return messageRepository.findByTicket_IdOrderByCreatedAtAsc(ticketId)
                .stream().map(this::toResponse).toList();
    }

    private SupportTicketMessageResponse toResponse(SupportTicketMessage message) {
        User sender = message.getSender();
        String name = ((sender.getFirstName() == null ? "" : sender.getFirstName().trim()) + " "
                + (sender.getLastName() == null ? "" : sender.getLastName().trim())).trim();
        if (name.isBlank()) name = sender.getEmail();
        return new SupportTicketMessageResponse(message.getId(), message.getTicket().getId(),
                sender.getId(), name, sender.getEmail(), message.getSenderRole(),
                message.getMessage(), message.getCreatedAt());
    }
}
