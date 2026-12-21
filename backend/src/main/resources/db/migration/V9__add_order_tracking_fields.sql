ALTER TABLE customer_orders
    ADD COLUMN courier_name VARCHAR(100),
    ADD COLUMN tracking_number VARCHAR(100),
    ADD COLUMN shipped_at TIMESTAMP,
    ADD COLUMN delivered_at TIMESTAMP,
    ADD COLUMN estimated_delivery_at TIMESTAMP;