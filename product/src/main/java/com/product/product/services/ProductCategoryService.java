package com.product.product.services;

import com.product.product.models.ProductCategory;
import com.product.product.repository.ProductCategoryRepository;
import com.product.product.dto.ProductCategoryDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import jakarta.annotation.PostConstruct;

import java.util.List;
import java.util.Optional;

@Service
public class ProductCategoryService {
    @Autowired
    private ProductCategoryRepository categoryRepository;

    public ProductCategoryDTO createCategory(ProductCategoryDTO dto) {
        ProductCategory category = toEntity(dto);
        return toDTO(categoryRepository.save(category));
    }

    public List<ProductCategoryDTO> getAllCategories() {
        System.out.println("=== PRODUCT CATEGORY SERVICE: GET ALL CATEGORIES ===");
        try {
            List<ProductCategory> categories = categoryRepository.findAll();
            System.out.println("Raw categories from repository: " + categories.size());
            categories.forEach(cat -> System.out.println("Category: " + cat.getName() + " (slug: " + cat.getSlug() + ")"));
            
            List<ProductCategoryDTO> dtos = categories.stream().map(this::toDTO).toList();
            System.out.println("DTOs created: " + dtos.size());
            dtos.forEach(dto -> System.out.println("DTO: " + dto.getName() + " (slug: " + dto.getSlug() + ")"));
            
            return dtos;
        } catch (Exception e) {
            System.err.println("Error in getAllCategories: " + e.getMessage());
            e.printStackTrace();
            throw e;
        }
    }

    public Optional<ProductCategoryDTO> getCategoryById(Long id) {
        return categoryRepository.findById(id).map(this::toDTO);
    }

    public ProductCategoryDTO updateCategory(Long id, ProductCategoryDTO dto) {
        return categoryRepository.findById(id)
                .map(category -> {
                    category.setName(dto.getName());
                    category.setDescription(dto.getDescription());
                    return toDTO(categoryRepository.save(category));
                })
                .orElse(null);
    }

    public boolean deleteCategory(Long id) {
        if (categoryRepository.existsById(id)) {
            categoryRepository.deleteById(id);
            return true;
        }
        return false;
    }

    @PostConstruct
    public void initializeDefaultCategories() {
        System.out.println("=== INITIALIZING DEFAULT CATEGORIES ===");
        System.out.println("Current category count: " + categoryRepository.count());
        
        if (categoryRepository.count() == 0) {
            System.out.println("No categories found, creating default ones...");
            
            // Create main categories
            createDefaultCategory("Electronics", "Electronic devices and gadgets", "electronics");
            createDefaultCategory("Clothes", "Clothes, shoes, and fashion accessories", "clothes");
            createDefaultCategory("Shoes", "All types of shoes and footwear", "shoes");
            createDefaultCategory("Beauty and Cosmetics", "Beauty products, cosmetics, and personal care", "beauty");
            createDefaultCategory("Consumer Products", "General consumer goods and household items", "consumer");
            createDefaultCategory("Manufacturing Products", "Industrial and manufacturing equipment", "manufacturing");

            System.out.println("Main categories created. Total count: " + categoryRepository.count());
            
            // Create subcategories for Electronics
            ProductCategory electronics = categoryRepository.findBySlug("electronics").orElse(null);
            if (electronics != null) {
                System.out.println("Creating subcategories for Electronics...");
                createSubcategory("Smartphones", "Mobile phones and accessories", "smartphones", electronics);
                createSubcategory("Laptops & Computers", "Computers, laptops, and computer accessories", "computers", electronics);
                createSubcategory("Audio & Video", "Headphones, speakers, cameras, and audio/video equipment", "audio-video", electronics);
                createSubcategory("Home Appliances", "Kitchen appliances, home electronics", "appliances", electronics);
            }

            // Create subcategories for Clothes
            ProductCategory clothes = categoryRepository.findBySlug("clothes").orElse(null);
            if (clothes != null) {
                System.out.println("Creating subcategories for Clothes...");
                createSubcategory("Men's Clothing", "Clothing for men", "mens-clothing", clothes);
                createSubcategory("Women's Clothing", "Clothing for women", "womens-clothing", clothes);
                createSubcategory("Kids' Clothing", "Clothing for children", "kids-clothing", clothes);
                createSubcategory("Accessories", "Fashion accessories", "accessories", clothes);
            }

            // Create subcategories for Shoes
            ProductCategory shoes = categoryRepository.findBySlug("shoes").orElse(null);
            if (shoes != null) {
                System.out.println("Creating subcategories for Shoes...");
                createSubcategory("Sports Shoes", "Athletic and sports footwear", "sports-shoes", shoes);
                createSubcategory("Casual Shoes", "Everyday casual footwear", "casual-shoes", shoes);
                createSubcategory("Formal Shoes", "Business and formal footwear", "formal-shoes", shoes);
                createSubcategory("Boots", "All types of boots", "boots", shoes);
            }
            
            System.out.println("All categories initialized. Final count: " + categoryRepository.count());
        } else {
            System.out.println("Categories already exist, skipping initialization.");
        }
    }

    private void createDefaultCategory(String name, String description, String slug) {
        System.out.println("Creating category: " + name + " with slug: " + slug);
        ProductCategory category = new ProductCategory();
        category.setName(name);
        category.setDescription(description);
        category.setSlug(slug);
        category.setActive(true);
        ProductCategory saved = categoryRepository.save(category);
        System.out.println("Category saved with ID: " + saved.getId());
    }

    private void createSubcategory(String name, String description, String slug, ProductCategory parent) {
        ProductCategory subcategory = new ProductCategory();
        subcategory.setName(name);
        subcategory.setDescription(description);
        subcategory.setSlug(slug);
        subcategory.setParent(parent);
        subcategory.setActive(true);
        categoryRepository.save(subcategory);
    }

    // Manual mapping methods
    private ProductCategoryDTO toDTO(ProductCategory category) {
        ProductCategoryDTO dto = new ProductCategoryDTO();
        dto.setId(category.getId());
        dto.setName(category.getName());
        dto.setDescription(category.getDescription());
        dto.setSlug(category.getSlug());
        return dto;
    }

    private ProductCategory toEntity(ProductCategoryDTO dto) {
        ProductCategory category = new ProductCategory();
        category.setId(dto.getId());
        category.setName(dto.getName());
        category.setDescription(dto.getDescription());
        return category;
    }
} 