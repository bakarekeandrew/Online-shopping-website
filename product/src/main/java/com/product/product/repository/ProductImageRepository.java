package com.product.product.repository;

import com.product.product.models.ProductImage;
import com.product.product.models.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProductImageRepository extends JpaRepository<ProductImage, Long> {
    List<ProductImage> findByProductOrderByDisplayOrder(Product product);
    Optional<ProductImage> findByProductAndIsPrimary(Product product, boolean isPrimary);
}
