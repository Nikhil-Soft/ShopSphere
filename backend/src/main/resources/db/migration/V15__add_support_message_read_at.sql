ALTER TABLE IF EXISTS support_ticket_messages
    ADD COLUMN IF NOT EXISTS read_at TIMESTAMP NULL;

CREATE INDEX IF NOT EXISTS idx_support_message_unread
    ON support_ticket_messages(ticket_id, sender_role, read_at);