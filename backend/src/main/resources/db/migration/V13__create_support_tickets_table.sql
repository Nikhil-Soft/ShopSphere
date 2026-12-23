CREATE TABLE support_tickets (
                                 id BIGSERIAL PRIMARY KEY,
                                 customer_id BIGINT NOT NULL,
                                 order_id BIGINT,
                                 category VARCHAR(30) NOT NULL,
                                 subject VARCHAR(150) NOT NULL,
                                 message VARCHAR(5000) NOT NULL,
                                 status VARCHAR(30) NOT NULL DEFAULT 'OPEN',
                                 admin_reply VARCHAR(5000),
                                 created_at TIMESTAMP NOT NULL,
                                 updated_at TIMESTAMP NOT NULL,

                                 CONSTRAINT fk_support_ticket_customer
                                     FOREIGN KEY (customer_id) REFERENCES users(id),

                                 CONSTRAINT fk_support_ticket_order
                                     FOREIGN KEY (order_id) REFERENCES customer_orders(id)
);

CREATE INDEX idx_support_ticket_customer_created
    ON support_tickets(customer_id, created_at);

CREATE INDEX idx_support_ticket_status
    ON support_tickets(status);