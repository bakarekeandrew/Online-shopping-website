-- Reset Categories Table with Correct Slugs
-- This script will clear existing categories and recreate them with the correct slugs

-- Clear existing categories
DELETE FROM product_categories;

-- Reset the sequence (if using PostgreSQL)
-- ALTER SEQUENCE product_categories_id_seq RESTART WITH 1;

-- Insert the correct categories that match the frontend
INSERT INTO product_categories (name, description, slug, active, created_at, updated_at) VALUES
('Electronics', 'Electronic devices and gadgets', 'electronics', true, NOW(), NOW()),
('Clothes', 'Clothes, shoes, and fashion accessories', 'clothes', true, NOW(), NOW()),
('Shoes', 'All types of shoes and footwear', 'shoes', true, NOW(), NOW()),
('Beauty and Cosmetics', 'Beauty products, cosmetics, and personal care', 'beauty', true, NOW(), NOW()),
('Consumer Products', 'General consumer goods and household items', 'consumer', true, NOW(), NOW()),
('Manufacturing Products', 'Industrial and manufacturing equipment', 'manufacturing', true, NOW(), NOW());

-- Verify the categories were created
SELECT id, name, slug, active FROM product_categories ORDER BY id;
