
CREATE TABLE addresses (
                           id BIGSERIAL PRIMARY KEY,

                           user_id BIGINT NOT NULL,

                           full_name VARCHAR(150) NOT NULL,
                           phone_number VARCHAR(20) NOT NULL,

                           address_line1 VARCHAR(255) NOT NULL,
                           address_line2 VARCHAR(255),

                           city VARCHAR(100) NOT NULL,
                           state VARCHAR(100) NOT NULL,
                           country VARCHAR(100) NOT NULL,

                           postal_code VARCHAR(12) NOT NULL,
                           address_type VARCHAR(30),

                           is_default BOOLEAN NOT NULL DEFAULT FALSE,

                           created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                           updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

                           CONSTRAINT fk_addresses_user
                               FOREIGN KEY (user_id)
                                   REFERENCES users(id)
                                   ON DELETE CASCADE
);

CREATE INDEX idx_addresses_user_id
    ON addresses(user_id);

CREATE INDEX idx_addresses_user_default
    ON addresses(user_id, is_default);
