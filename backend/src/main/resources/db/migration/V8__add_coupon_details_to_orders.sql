ALTER TABLE customer_orders
    ADD COLUMN subtotal_amount NUMERIC(12, 2);

ALTER TABLE customer_orders
    ADD COLUMN discount_amount NUMERIC(12, 2)
        NOT NULL DEFAULT 0;

ALTER TABLE customer_orders
    ADD COLUMN coupon_code VARCHAR(50);

-- Preserve existing orders.
UPDATE customer_orders
SET subtotal_amount = total_amount
WHERE subtotal_amount IS NULL;

ALTER TABLE customer_orders
    ALTER COLUMN subtotal_amount SET NOT NULL;