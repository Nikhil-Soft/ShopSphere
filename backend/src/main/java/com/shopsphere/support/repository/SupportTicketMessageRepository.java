package com.shopsphere.support.repository;

import com.shopsphere.support.entity.SupportTicketMessage;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SupportTicketMessageRepository extends JpaRepository<SupportTicketMessage, Long> {
    List<SupportTicketMessage> findByTicket_IdOrderByCreatedAtAsc(Long ticketId);
}
