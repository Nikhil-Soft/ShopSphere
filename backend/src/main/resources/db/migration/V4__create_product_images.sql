
CREATE TABLE IF NOT EXISTS product_images (
                                              id BIGSERIAL PRIMARY KEY,
                                              product_id BIGINT NOT NULL,
                                              image_url VARCHAR(1000) NOT NULL,
    is_primary BOOLEAN NOT NULL DEFAULT FALSE,
    display_order INTEGER NOT NULL DEFAULT 0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_product_images_product
    FOREIGN KEY (product_id)
    REFERENCES products(id)
    ON DELETE CASCADE
    );

CREATE INDEX IF NOT EXISTS idx_product_images_product_id
    ON product_images(product_id);

-- Migrate existing product images without inserting duplicates.
INSERT INTO product_images (
    product_id,
    image_url,
    is_primary,
    display_order
)
SELECT
    p.id,
    p.image_url,
    TRUE,
    0
FROM products p
WHERE p.image_url IS NOT NULL
  AND TRIM(p.image_url) <> ''
  AND NOT EXISTS (
    SELECT 1
    FROM product_images pi
    WHERE pi.product_id = p.id
      AND pi.image_url = p.image_url
);
