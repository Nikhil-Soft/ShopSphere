package com.shopsphere.support.repository;

import com.shopsphere.support.entity.SupportMessageSenderRole;
import com.shopsphere.support.entity.SupportTicketMessage;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface SupportTicketMessageRepository
        extends JpaRepository<SupportTicketMessage, Long> {

    List<SupportTicketMessage> findByTicket_IdOrderByCreatedAtAsc(Long ticketId);

    @Query("""
        select m from SupportTicketMessage m
        where m.ticket.id = :ticketId
          and m.senderRole = :senderRole
          and not exists (
              select r.id from SupportTicketMessageRead r
              where r.message = m and r.reader.id = :readerId
          )
        order by m.createdAt asc, m.id asc
        """)
    List<SupportTicketMessage> findUnreadForReader(
            @Param("ticketId") Long ticketId,
            @Param("senderRole") SupportMessageSenderRole senderRole,
            @Param("readerId") Long readerId
    );

    // Count unread messages for one ticket and one reader.
    @Query("""
        select count(m) from SupportTicketMessage m
        where m.ticket.id = :ticketId
          and m.senderRole = :senderRole
          and not exists (
              select r.id from SupportTicketMessageRead r
              where r.message = m and r.reader.id = :readerId
          )
        """)
    long countUnreadForReader(
            @Param("ticketId") Long ticketId,
            @Param("senderRole") SupportMessageSenderRole senderRole,
            @Param("readerId") Long readerId
    );

    @Query("""
        select count(m) from SupportTicketMessage m
        where m.ticket.customer.id = :customerId
          and m.senderRole = com.shopsphere.support.entity.SupportMessageSenderRole.ADMIN
          and not exists (
              select r.id from SupportTicketMessageRead r
              where r.message = m and r.reader.id = :customerId
          )
        """)
    long countUnreadAdminMessagesForCustomer(
            @Param("customerId") Long customerId
    );

    @Query("""
        select count(m) from SupportTicketMessage m
        where m.senderRole = com.shopsphere.support.entity.SupportMessageSenderRole.CUSTOMER
          and not exists (
              select r.id from SupportTicketMessageRead r
              where r.message = m and r.reader.id = :adminId
          )
        """)
    long countUnreadCustomerMessagesForAdmin(
            @Param("adminId") Long adminId
    );
}
