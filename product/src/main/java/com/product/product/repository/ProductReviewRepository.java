package com.product.product.repository;

import com.product.product.models.ProductReview;
import com.product.product.models.Product;
import com.product.product.models.Customer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProductReviewRepository extends JpaRepository<ProductReview, Long> {
    List<ProductReview> findByProductAndIsApprovedOrderByCreatedAtDesc(Product product, boolean isApproved);
    Optional<ProductReview> findByProductAndCustomer(Product product, Customer customer);
    
    @Query("SELECT AVG(r.rating) FROM ProductReview r WHERE r.product = ?1 AND r.isApproved = true")
    Double findAverageRatingByProduct(Product product);
    
    @Query("SELECT COUNT(r) FROM ProductReview r WHERE r.product = ?1 AND r.isApproved = true")
    Long countApprovedReviewsByProduct(Product product);
}
