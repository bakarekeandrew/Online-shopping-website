package com.product.product.repository;

import com.product.product.models.Product;
import com.product.product.models.Seller;
import com.product.product.models.ProductCategory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {
    List<Product> findBySeller(Seller seller);
    List<Product> findByCategoriesContaining(ProductCategory category);
    List<Product> findByNameContainingIgnoreCase(String name);
    List<Product> findByStatus(Product.ProductStatus status);
    List<Product> findByFeatured(boolean featured);
    
    @Query("SELECT p FROM Product p WHERE p.name LIKE %:search% OR p.description LIKE %:search% OR p.category LIKE %:search%")
    List<Product> searchProducts(@Param("search") String search);
}
