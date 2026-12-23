
package com.shopsphere.support.repository;

import com.shopsphere.support.entity.SupportTicket;
import com.shopsphere.support.entity.SupportTicketStatus;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SupportTicketRepository
        extends JpaRepository<SupportTicket, Long> {

    // Customer: Get all their support tickets
    List<SupportTicket> findByCustomer_IdOrderByCreatedAtDesc(
            Long customerId
    );

    // Customer: Get a specific ticket belonging to them
    Optional<SupportTicket> findByIdAndCustomer_Id(
            Long ticketId,
            Long customerId
    );

    // Admin: Get all support tickets with pagination
    Page<SupportTicket> findAllByOrderByCreatedAtDesc(
            Pageable pageable
    );

    // Admin: Filter tickets by status with pagination
    Page<SupportTicket> findByStatusOrderByCreatedAtDesc(
            SupportTicketStatus status,
            Pageable pageable
    );
}
