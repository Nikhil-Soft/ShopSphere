
CREATE TABLE customer_orders (
                                 id BIGSERIAL PRIMARY KEY,
                                 user_id BIGINT NOT NULL REFERENCES users(id),
                                 total_amount NUMERIC(12, 2) NOT NULL,
                                 status VARCHAR(30) NOT NULL DEFAULT 'PENDING',

                                 shipping_first_name VARCHAR(100) NOT NULL,
                                 shipping_last_name VARCHAR(100),
                                 shipping_phone VARCHAR(20) NOT NULL,
                                 shipping_address_line1 VARCHAR(255) NOT NULL,
                                 shipping_address_line2 VARCHAR(255),
                                 shipping_city VARCHAR(100) NOT NULL,
                                 shipping_state VARCHAR(100) NOT NULL,
                                 shipping_postal_code VARCHAR(20) NOT NULL,
                                 shipping_country VARCHAR(100) NOT NULL,

                                 created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                                 updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

                                 CONSTRAINT chk_order_total CHECK (total_amount >= 0)
);

CREATE TABLE order_items (
                             id BIGSERIAL PRIMARY KEY,
                             order_id BIGINT NOT NULL REFERENCES customer_orders(id) ON DELETE CASCADE,
                             product_id BIGINT NOT NULL REFERENCES products(id),
                             product_name VARCHAR(255) NOT NULL,
                             product_sku VARCHAR(100) NOT NULL,
                             unit_price NUMERIC(12, 2) NOT NULL,
                             quantity INTEGER NOT NULL,
                             line_total NUMERIC(12, 2) NOT NULL,

                             CONSTRAINT chk_order_item_price CHECK (unit_price >= 0),
                             CONSTRAINT chk_order_item_quantity CHECK (quantity > 0),
                             CONSTRAINT chk_order_item_total CHECK (line_total >= 0)
);

CREATE INDEX idx_customer_orders_user_id
    ON customer_orders(user_id);

CREATE INDEX idx_customer_orders_status
    ON customer_orders(status);

CREATE INDEX idx_customer_orders_created_at
    ON customer_orders(created_at);

CREATE INDEX idx_order_items_order_id
    ON order_items(order_id);
