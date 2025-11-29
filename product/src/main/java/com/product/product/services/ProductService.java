package com.product.product.services;

import com.product.product.dto.ProductDTO;
import com.product.product.models.Product;
import com.product.product.models.Seller;
import com.product.product.models.Users;
import com.product.product.repository.ProductRepository;
import com.product.product.repository.SellerRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import jakarta.annotation.PostConstruct;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.ArrayList;

@Service
public class ProductService {
    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private SellerRepository sellerRepository;

    public ProductDTO createProduct(ProductDTO productDTO) {
        Product product = toEntity(productDTO);
        return toDTO(productRepository.save(product));
    }

    public List<ProductDTO> getAllProducts() {
        System.out.println("=== PRODUCT SERVICE: GET ALL PRODUCTS ===");
        try {
            List<Product> products = productRepository.findAll();
            System.out.println("Retrieved " + products.size() + " products from repository");
            
            List<ProductDTO> dtos = new ArrayList<>();
            for (Product product : products) {
                ProductDTO dto = toDTO(product);
                dtos.add(dto);
            }
            
            System.out.println("Successfully converted " + dtos.size() + " products to DTOs");
            return dtos;
            
        } catch (Exception e) {
            System.err.println("=== PRODUCT SERVICE ERROR ===");
            System.err.println("Error in getAllProducts: " + e.getMessage());
            e.printStackTrace();
            throw e;
        }
    }

    public Optional<ProductDTO> getProductById(Long id) {
        return productRepository.findById(id).map(this::toDTO);
    }

    public ProductDTO updateProduct(Long id, ProductDTO productDTO) {
        return productRepository.findById(id)
                .map(product -> {
                    product.setName(productDTO.getName());
                    product.setDescription(productDTO.getDescription());
                    product.setPrice(productDTO.getPrice());
                    product.setStock(productDTO.getStock());
                    product.setImageUrl(productDTO.getImageUrl());
                    product.setCategory(productDTO.getCategory());
                    return toDTO(productRepository.save(product));
                })
                .orElse(null);
    }

    public boolean deleteProduct(Long id) {
        if (productRepository.existsById(id)) {
            productRepository.deleteById(id);
            return true;
        }
        return false;
    }

    @PostConstruct
    public void addSampleProductsIfEmpty() {
        System.out.println("=== PRODUCT SERVICE: CHECKING FOR SAMPLE PRODUCTS ===");
        
        if (productRepository.count() == 0) {
            System.out.println("No products found, creating sample ones...");
            
            Product p1 = new Product();
            p1.setName("Pro Gym Gloves");
            p1.setDescription("High-quality gloves for weightlifting and fitness training.");
            p1.setPrice(new BigDecimal("29.99"));
            p1.setStock(50);
            p1.setCategory("Fitness");
            p1.setImageUrl("https://images.unsplash.com/photo-1519864600265-abb23847ef2c?auto=format&fit=crop&w=400&q=80");
            p1.setFeatured(true);

            Product p2 = new Product();
            p2.setName("Resistance Bands Set");
            p2.setDescription("Set of 5 resistance bands for strength and flexibility workouts.");
            p2.setPrice(new BigDecimal("19.99"));
            p2.setStock(100);
            p2.setCategory("Fitness");
            p2.setImageUrl("https://images.unsplash.com/photo-1506744038136-46273834b3fb?auto=format&fit=crop&w=400&q=80");
            p2.setFeatured(false);

            Product p3 = new Product();
            p3.setName("Yoga Mat Pro");
            p3.setDescription("Non-slip, extra-thick yoga mat for all types of exercise.");
            p3.setPrice(new BigDecimal("39.99"));
            p3.setStock(30);
            p3.setCategory("Fitness");
            p3.setImageUrl("https://images.unsplash.com/photo-1519125323398-675f0ddb6308?auto=format&fit=crop&w=400&q=80");
            p3.setFeatured(true);

            productRepository.save(p1);
            productRepository.save(p2);
            productRepository.save(p3);
            
            System.out.println("Created 3 sample products");
        } else {
            System.out.println("Products already exist, skipping sample creation.");
        }
    }

    private ProductDTO toDTO(Product product) {
        ProductDTO dto = new ProductDTO();
        dto.setId(product.getId());
        dto.setName(product.getName());
        dto.setDescription(product.getDescription());
        dto.setPrice(product.getPrice());
        dto.setStock(product.getStock());
        dto.setImageUrl(product.getImageUrl());
        dto.setCategory(product.getCategory());
        dto.setWeight(product.getWeight());
        dto.setStatus(product.getStatus());
        dto.setFeatured(product.isFeatured());
        dto.setCreatedAt(product.getCreatedAt());
        dto.setUpdatedAt(product.getUpdatedAt());
        
        if (product.getSeller() != null) {
            dto.setSellerId(product.getSeller().getId());
            dto.setSellerName(product.getSeller().getCompanyName());
        }
        
        if (product.getWarehouse() != null) {
            dto.setWarehouseId(product.getWarehouse().getId());
        }
        
        // Set default values
        dto.setAverageRating(0.0);
        dto.setReviewCount(0);
        
        return dto;
    }

    private Product toEntity(ProductDTO dto) {
        Product product = new Product();
        product.setId(dto.getId());
        product.setName(dto.getName());
        product.setDescription(dto.getDescription());
        product.setPrice(dto.getPrice());
        product.setStock(dto.getStock());
        product.setImageUrl(dto.getImageUrl());
        product.setCategory(dto.getCategory());
        product.setWeight(dto.getWeight());
        
        if (dto.getStatus() != null) {
            product.setStatus(dto.getStatus());
        }
        product.setFeatured(dto.isFeatured());
        
        if (dto.getSellerId() != null) {
            sellerRepository.findById(dto.getSellerId()).ifPresent(product::setSeller);
        }
        
        return product;
    }

    public ProductDTO createProductForSeller(ProductDTO productDTO, Users user) {
        // Find or create seller profile
        Seller seller = sellerRepository.findByUser(user)
                .orElseGet(() -> {
                    Seller newSeller = new Seller();
                    newSeller.setUser(user);
                    newSeller.setCompanyName(user.getFirstName() + " " + user.getLastName() + " Store");
                    newSeller.setBusinessEmail(user.getEmail());
                    newSeller.setBusinessPhone(user.getPhone());
                    newSeller.setBusinessAddress("Address to be updated");
                    newSeller.setDescription("Seller profile created automatically");
                    newSeller.setVerificationStatus(Seller.VerificationStatus.PENDING);
                    return sellerRepository.save(newSeller);
                });
        
        Product product = toEntity(productDTO);
        product.setSeller(seller);
        
        Product savedProduct = productRepository.save(product);
        return toDTO(savedProduct);
    }

    public List<ProductDTO> getProductsBySeller(Users user) {
        Seller seller = sellerRepository.findByUser(user)
                .orElseThrow(() -> new RuntimeException("Seller profile not found for user"));
        
        return productRepository.findBySeller(seller).stream()
                .map(this::toDTO)
                .toList();
    }

    public Product getProductEntityById(Long id) {
        return productRepository.findById(id).orElseThrow(() -> new RuntimeException("Product not found"));
    }

    public List<ProductDTO> searchProducts(String query) {
        return productRepository.searchProducts(query).stream()
                .map(this::toDTO)
                .toList();
    }

    public List<ProductDTO> getProductsByCategory(Long categoryId) {
        // For now, return all products since we're using simple category field
        return getAllProducts();
    }

    public List<ProductDTO> getFeaturedProducts() {
        return productRepository.findByFeatured(true).stream()
                .map(this::toDTO)
                .toList();
    }
} 