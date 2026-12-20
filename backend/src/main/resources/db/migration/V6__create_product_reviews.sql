CREATE TABLE product_reviews (
                                 id BIGSERIAL PRIMARY KEY,

                                 product_id BIGINT NOT NULL,
                                 user_id BIGINT NOT NULL,

                                 rating INTEGER NOT NULL,
                                 comment TEXT,

                                 created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                                 updated_at TIMESTAMP,

                                 CONSTRAINT fk_product_review_product
                                     FOREIGN KEY (product_id)
                                         REFERENCES products(id)
                                         ON DELETE CASCADE,

                                 CONSTRAINT fk_product_review_user
                                     FOREIGN KEY (user_id)
                                         REFERENCES users(id)
                                         ON DELETE CASCADE,

                                 CONSTRAINT uk_product_review_user
                                     UNIQUE (product_id, user_id),

                                 CONSTRAINT chk_product_review_rating
                                     CHECK (rating BETWEEN 1 AND 5)
);

CREATE INDEX idx_product_reviews_product_id
    ON product_reviews(product_id);

CREATE INDEX idx_product_reviews_user_id
    ON product_reviews(user_id);