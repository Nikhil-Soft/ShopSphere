package com.shopsphere.support.repository;

import com.shopsphere.support.entity.SupportTicketMessageRead;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SupportTicketMessageReadRepository
        extends JpaRepository<SupportTicketMessageRead, Long> {

    boolean existsByMessage_IdAndReader_Id(Long messageId, Long readerId);
}
