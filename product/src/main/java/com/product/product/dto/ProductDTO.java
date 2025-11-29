package com.product.product.dto;

import com.product.product.models.Product.ProductStatus;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

@Getter
@Setter
@NoArgsConstructor
public class ProductDTO {
    private Long id;

    @NotBlank
    private String name;

    @Size(max = 2000)
    private String description;

    @NotNull
    private BigDecimal price;

    @Min(0)
    private int stock;

    private String imageUrl;
    private String category; // Simplified category field
    private Double weight;
    private ProductStatus status;
    private boolean featured;
    
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    private Set<Long> categoryIds;
    private Set<String> categoryNames;
    
    // Seller information
    private Long sellerId;
    private String sellerName;
    
    // Warehouse information
    private Long warehouseId;
    private String warehouseName;
    
    // Images
    private List<String> imageUrls;
    
    // Reviews summary
    private Double averageRating;
    private Integer reviewCount;
    private BrandDTO brand;
    private List<ProductVariantDTO> variants;

    public Integer getReviewCount() { return reviewCount; }
    public void setReviewCount(Integer reviewCount) { this.reviewCount = reviewCount; }
    
    public BrandDTO getBrand() { return brand; }
    public void setBrand(BrandDTO brand) { this.brand = brand; }
    
    public List<ProductVariantDTO> getVariants() { return variants; }
    public void setVariants(List<ProductVariantDTO> variants) { this.variants = variants; }
    
    public String getWarehouseName() { return warehouseName; }
    public void setWarehouseName(String warehouseName) { this.warehouseName = warehouseName; }
} 