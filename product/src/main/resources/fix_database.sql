-- Comprehensive Database Fix Script
-- Run this in your PostgreSQL database to fix the missing category column

-- 1. Check current table structure
SELECT table_name, column_name, data_type, is_nullable 
FROM information_schema.columns 
WHERE table_name = 'products' 
ORDER BY ordinal_position;

-- 2. Add category column if it doesn't exist
DO $$
BEGIN
    IF NOT EXISTS (
        SELECT 1 
        FROM information_schema.columns 
        WHERE table_name = 'products' 
        AND column_name = 'category'
    ) THEN
        ALTER TABLE products ADD COLUMN category VARCHAR(100);
        RAISE NOTICE 'Added category column to products table';
    ELSE
        RAISE NOTICE 'Category column already exists in products table';
    END IF;
END $$;

-- 3. Check if categories table exists and has data
SELECT COUNT(*) as category_count FROM categories;

-- 4. If no categories exist, create them
INSERT INTO categories (name, description, slug, is_active, created_at, updated_at)
SELECT 'Electronics', 'Electronic devices and gadgets', 'electronics', true, NOW(), NOW()
WHERE NOT EXISTS (SELECT 1 FROM categories WHERE slug = 'electronics');

INSERT INTO categories (name, description, slug, is_active, created_at, updated_at)
SELECT 'Clothing & Apparel', 'Clothes, shoes, and fashion accessories', 'clothing', true, NOW(), NOW()
WHERE NOT EXISTS (SELECT 1 FROM categories WHERE slug = 'clothing');

INSERT INTO categories (name, description, slug, is_active, created_at, updated_at)
SELECT 'Shoes & Footwear', 'All types of shoes and footwear', 'shoes', true, NOW(), NOW()
WHERE NOT EXISTS (SELECT 1 FROM categories WHERE slug = 'shoes');

INSERT INTO categories (name, description, slug, is_active, created_at, updated_at)
SELECT 'Beauty & Cosmetics', 'Beauty products, cosmetics, and personal care', 'beauty', true, NOW(), NOW()
WHERE NOT EXISTS (SELECT 1 FROM categories WHERE slug = 'beauty');

INSERT INTO categories (name, description, slug, is_active, created_at, updated_at)
SELECT 'Consumer Products', 'General consumer goods and household items', 'consumer', true, NOW(), NOW()
WHERE NOT EXISTS (SELECT 1 FROM categories WHERE slug = 'consumer');

INSERT INTO categories (name, description, slug, is_active, created_at, updated_at)
SELECT 'Manufacturing Products', 'Industrial and manufacturing equipment', 'manufacturing', true, NOW(), NOW()
WHERE NOT EXISTS (SELECT 1 FROM categories WHERE slug = 'manufacturing');

-- 5. Update existing products with default category if they don't have one
UPDATE products 
SET category = 'consumer' 
WHERE category IS NULL OR category = '';

-- 6. Verify the changes
SELECT 'Final verification:' as info;
SELECT 'Products table structure:' as info;
SELECT column_name, data_type, is_nullable 
FROM information_schema.columns 
WHERE table_name = 'products' 
ORDER BY ordinal_position;

SELECT 'Categories count:' as info;
SELECT COUNT(*) as category_count FROM categories;

SELECT 'Products with categories:' as info;
SELECT COUNT(*) as products_with_category FROM products WHERE category IS NOT NULL AND category != '';

SELECT 'Sample products:' as info;
SELECT id, name, category FROM products LIMIT 5;
