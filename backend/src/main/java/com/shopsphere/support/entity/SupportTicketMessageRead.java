package com.shopsphere.support.entity;

import com.shopsphere.user.entity.User;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(
    name = "support_ticket_message_reads",
    uniqueConstraints = @UniqueConstraint(
        name = "uk_support_message_reader",
        columnNames = {"message_id", "user_id"}
    ),
    indexes = {
        @Index(name = "idx_support_message_read_user", columnList = "user_id, read_at")
    }
)
public class SupportTicketMessageRead {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "message_id", nullable = false)
    private SupportTicketMessage message;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User reader;

    @Column(name = "read_at", nullable = false, updatable = false)
    private LocalDateTime readAt;

    @PrePersist
    public void onCreate() {
        if (readAt == null) readAt = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public SupportTicketMessage getMessage() { return message; }
    public void setMessage(SupportTicketMessage message) { this.message = message; }
    public User getReader() { return reader; }
    public void setReader(User reader) { this.reader = reader; }
    public LocalDateTime getReadAt() { return readAt; }
}
