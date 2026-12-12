-- Add product image URL
ALTER TABLE products
ADD COLUMN image_url VARCHAR(1000);

-- Add product brand
ALTER TABLE products
ADD COLUMN brand VARCHAR(150);

-- Add indexes for faster product searches
CREATE INDEX idx_products_category_id
ON products(category_id);

CREATE INDEX idx_products_active
ON products(active);

CREATE INDEX idx_categories_parent_id
ON categories(parent_id);

-- Prevent negative product prices
ALTER TABLE products
ADD CONSTRAINT chk_product_price
CHECK (price >= 0);

-- Add unique category names
CREATE UNIQUE INDEX idx_categories_name
ON categories(LOWER(name))
WHERE parent_id IS NULL;