package com.product.product.repository;

import com.product.product.models.ProductCategory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProductCategoryRepository extends JpaRepository<ProductCategory, Long> {
    Optional<ProductCategory> findBySlug(String slug);
    List<ProductCategory> findByParentIsNull();
    List<ProductCategory> findByParent(ProductCategory parent);
    List<ProductCategory> findByIsActive(boolean isActive);
} 