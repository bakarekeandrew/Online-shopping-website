package com.product.product.services;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import jakarta.annotation.PostConstruct;
import org.springframework.transaction.annotation.Transactional;
import com.product.product.models.ProductCategory;
import com.product.product.models.Role;
import com.product.product.repository.ProductCategoryRepository;
import com.product.product.repository.RoleRepository;
import com.product.product.repository.BrandRepository;
import com.product.product.models.Brand;

@Service
public class DatabaseInitializationService {
    
    @Autowired
    private JdbcTemplate jdbcTemplate;
    
    @Autowired
    private ProductCategoryRepository productCategoryRepository;
    
    @Autowired
    private RoleRepository roleRepository;
    
    @Autowired
    private BrandRepository brandRepository;
    
    @PostConstruct
    @Transactional
    public void initializeDatabase() {
        System.out.println("=== DATABASE INITIALIZATION SERVICE ===");
        
        try {
            // Initialize default roles if they don't exist
            if (roleRepository.count() == 0) {
                System.out.println("No roles found, creating default ones...");
                createRole("BUYER");
                createRole("SELLER");
                createRole("ADMIN");
                System.out.println("Default roles created successfully!");
            }
            
            // Initialize default categories if they don't exist
            if (productCategoryRepository.count() == 0) {
                System.out.println("No categories found, creating default ones...");
                
                // Create categories with exact slugs that match the frontend
                createCategory("Electronics", "Electronic devices and gadgets", "electronics");
                createCategory("Clothes", "Clothes, shoes, and fashion accessories", "clothes");
                createCategory("Shoes", "All types of shoes and footwear", "shoes");
                createCategory("Beauty and Cosmetics", "Beauty products, cosmetics, and personal care", "beauty");
                createCategory("Consumer Products", "General consumer goods and household items", "consumer");
                createCategory("Manufacturing Products", "Industrial and manufacturing equipment", "manufacturing");
                
                System.out.println("Default categories created successfully!");
            } else {
                System.out.println("Categories already exist, checking for updates...");
                
                // Update existing categories to ensure correct slugs
                updateCategorySlugs();
            }
            
            // Initialize sample brands if they don't exist
            initializeBrands();

            // Check if category column has data
            int productsWithCategory = countProductsWithCategory();
            System.out.println("Products with category: " + productsWithCategory);
            
            // Additional debugging: Check table structure
            System.out.println("=== TABLE STRUCTURE DEBUG ===");
            checkTableStructure();
            
            // Check sample data
            System.out.println("=== SAMPLE DATA DEBUG ===");
            checkSampleData();
            
        } catch (Exception e) {
            System.err.println("Error during database initialization: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    private boolean checkColumnExists(String tableName, String columnName) {
        try {
            String sql = "SELECT COUNT(*) FROM information_schema.columns WHERE table_name = ? AND column_name = ?";
            Integer count = jdbcTemplate.queryForObject(sql, Integer.class, tableName, columnName);
            return count != null && count > 0;
        } catch (Exception e) {
            System.err.println("Error checking if column exists: " + e.getMessage());
            return false;
        }
    }
    
    private void addCategoryColumn() {
        try {
            String sql = "ALTER TABLE products ADD COLUMN IF NOT EXISTS category VARCHAR(100)";
            jdbcTemplate.execute(sql);
        } catch (Exception e) {
            System.err.println("Error adding category column: " + e.getMessage());
            throw e;
        }
    }

    private void createRole(String name) {
        if (!roleRepository.existsByName(name)) {
            Role role = new Role();
            role.setName(name);
            roleRepository.save(role);
        }
    }
    
    private void initializeBrands() {
        if (brandRepository.count() == 0) {
            // Create sample brands
            createBrand("Nike", "Just Do It - Leading sports footwear and apparel", "United States", 1964);
            createBrand("Adidas", "Impossible is Nothing - Sportswear and equipment", "Germany", 1949);
            createBrand("Apple", "Think Different - Technology and innovation", "United States", 1976);
            createBrand("Samsung", "Imagine the Possibilities - Electronics and technology", "South Korea", 1938);
            createBrand("Sony", "Make.Believe - Electronics and entertainment", "Japan", 1946);
            createBrand("Microsoft", "Empowering every person and organization - Technology", "United States", 1975);
            createBrand("Toyota", "Let's Go Places - Automotive manufacturing", "Japan", 1937);
            createBrand("BMW", "The Ultimate Driving Machine - Luxury automobiles", "Germany", 1916);
        }
    }
    
    private void createBrand(String name, String description, String country, int foundedYear) {
        if (!brandRepository.existsByName(name)) {
            Brand brand = new Brand();
            brand.setName(name);
            brand.setDescription(description);
            brand.setCountry(country);
            brand.setFoundedYear(foundedYear);
            brand.setVerificationStatus(Brand.VerificationStatus.VERIFIED);
            brand.setActive(true);
            brand.setFeatured(true);
            brandRepository.save(brand);
        }
    }
    
    private void createCategory(String name, String description, String slug) {
        ProductCategory category = new ProductCategory();
        category.setName(name);
        category.setDescription(description);
        category.setSlug(slug);
        productCategoryRepository.save(category);
    }

    private void updateCategorySlugs() {
        productCategoryRepository.findAll().forEach(category -> {
            String newSlug = category.getName().toLowerCase().replace(" ", "-");
            if (!category.getSlug().equals(newSlug)) {
                category.setSlug(newSlug);
                productCategoryRepository.save(category);
                System.out.println("Updated category slug: " + category.getName() + " -> " + newSlug);
            }
        });
    }
    
    private int countProductsWithCategory() {
        try {
            String sql = "SELECT COUNT(*) FROM products WHERE category IS NOT NULL AND category != ''";
            Integer count = jdbcTemplate.queryForObject(sql, Integer.class);
            return count != null ? count : 0;
        } catch (Exception e) {
            System.err.println("Error counting products with category: " + e.getMessage());
            return 0;
        }
    }
    
    private void checkTableStructure() {
        try {
            String sql = "SELECT column_name, data_type, is_nullable, column_default FROM information_schema.columns WHERE table_name = 'products' ORDER BY ordinal_position";
            jdbcTemplate.query(sql, (rs, rowNum) -> {
                String colName = rs.getString("column_name");
                String dataType = rs.getString("data_type");
                String isNullable = rs.getString("is_nullable");
                String defaultValue = rs.getString("column_default");
                System.out.println("Column: " + colName + " | Type: " + dataType + " | Nullable: " + isNullable + " | Default: " + defaultValue);
                return null;
            });
        } catch (Exception e) {
            System.err.println("Error checking table structure: " + e.getMessage());
        }
    }
    
    private void checkSampleData() {
        try {
            String sql = "SELECT id, name, category FROM products ORDER BY id DESC LIMIT 5";
            jdbcTemplate.query(sql, (rs, rowNum) -> {
                Long id = rs.getLong("id");
                String name = rs.getString("name");
                String category = rs.getString("category");
                System.out.println("Product ID: " + id + " | Name: " + name + " | Category: " + category + " | Category type: " + (category != null ? category.getClass().getSimpleName() : "null"));
                return null;
            });
        } catch (Exception e) {
            System.err.println("Error checking sample data: " + e.getMessage());
        }
    }
}
