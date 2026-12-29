package com.shopsphere.support.service;

import com.shopsphere.support.entity.SupportMessageSenderRole;
import com.shopsphere.support.entity.SupportTicket;
import com.shopsphere.support.entity.SupportTicketMessage;
import com.shopsphere.support.entity.SupportTicketMessageRead;
import com.shopsphere.support.repository.SupportTicketMessageReadRepository;
import com.shopsphere.support.repository.SupportTicketMessageRepository;
import com.shopsphere.support.repository.SupportTicketRepository;
import com.shopsphere.user.entity.User;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@Transactional
public class SupportTicketReadReceiptService {

    private final SupportTicketRepository ticketRepository;
    private final SupportTicketMessageRepository messageRepository;
    private final SupportTicketMessageReadRepository readRepository;

    public SupportTicketReadReceiptService(
            SupportTicketRepository ticketRepository,
            SupportTicketMessageRepository messageRepository,
            SupportTicketMessageReadRepository readRepository) {
        this.ticketRepository = ticketRepository;
        this.messageRepository = messageRepository;
        this.readRepository = readRepository;
    }

    @Transactional(readOnly = true)
    public long getCustomerUnreadCount(User customer) {
        return messageRepository.countUnreadAdminMessagesForCustomer(
                customer.getId()
        );
    }

    @Transactional(readOnly = true)
    public long getAdminUnreadCount(User admin) {
        return messageRepository.countUnreadCustomerMessagesForAdmin(
                admin.getId()
        );
    }

    // Customer unread count for a specific ticket.
    @Transactional(readOnly = true)
    public long getCustomerTicketUnreadCount(Long ticketId, User customer) {

        ticketRepository.findByIdAndCustomer_Id(ticketId, customer.getId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Support ticket not found"
                ));

        return messageRepository.countUnreadForReader(
                ticketId,
                SupportMessageSenderRole.ADMIN,
                customer.getId()
        );
    }

    // Admin unread count for a specific ticket.
    @Transactional(readOnly = true)
    public long getAdminTicketUnreadCount(Long ticketId, User admin) {

        if (!ticketRepository.existsById(ticketId)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Support ticket not found"
            );
        }

        return messageRepository.countUnreadForReader(
                ticketId,
                SupportMessageSenderRole.CUSTOMER,
                admin.getId()
        );
    }

    public int markCustomerMessagesAsRead(Long ticketId, User customer) {

        ticketRepository.findByIdAndCustomer_Id(ticketId, customer.getId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Support ticket not found"
                ));

        return markIncomingMessagesRead(
                ticketId,
                SupportMessageSenderRole.ADMIN,
                customer
        );
    }

    public int markAdminMessagesAsRead(Long ticketId, User admin) {

        if (!ticketRepository.existsById(ticketId)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Support ticket not found"
            );
        }

        return markIncomingMessagesRead(
                ticketId,
                SupportMessageSenderRole.CUSTOMER,
                admin
        );
    }

    private int markIncomingMessagesRead(
            Long ticketId,
            SupportMessageSenderRole senderRole,
            User reader) {

        List<SupportTicketMessage> unreadMessages =
                messageRepository.findUnreadForReader(
                        ticketId,
                        senderRole,
                        reader.getId()
                );

        for (SupportTicketMessage message : unreadMessages) {
            SupportTicketMessageRead receipt =
                    new SupportTicketMessageRead();

            receipt.setMessage(message);
            receipt.setReader(reader);

            readRepository.save(receipt);
        }

        return unreadMessages.size();
    }
}
