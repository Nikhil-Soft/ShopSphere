CREATE TABLE coupons (
                         id BIGSERIAL PRIMARY KEY,

                         code VARCHAR(50) NOT NULL,
                         discount_type VARCHAR(20) NOT NULL,
                         discount_value NUMERIC(12, 2) NOT NULL,

                         minimum_order_amount NUMERIC(12, 2) NOT NULL DEFAULT 0,
                         maximum_discount_amount NUMERIC(12, 2),

                         usage_limit INTEGER,
                         usage_count INTEGER NOT NULL DEFAULT 0,

                         start_date TIMESTAMP,
                         expiry_date TIMESTAMP,

                         active BOOLEAN NOT NULL DEFAULT TRUE,
                         created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

                         CONSTRAINT uk_coupon_code UNIQUE (code),

                         CONSTRAINT chk_coupon_discount_type
                             CHECK (discount_type IN ('PERCENTAGE', 'FIXED')),

                         CONSTRAINT chk_coupon_discount_value
                             CHECK (discount_value > 0),

                         CONSTRAINT chk_coupon_minimum_order
                             CHECK (minimum_order_amount >= 0),

                         CONSTRAINT chk_coupon_usage
                             CHECK (
                                 (usage_limit IS NULL OR usage_limit >= 0)
                                     AND usage_count >= 0
                                 )
);

CREATE INDEX idx_coupons_active
    ON coupons(active);