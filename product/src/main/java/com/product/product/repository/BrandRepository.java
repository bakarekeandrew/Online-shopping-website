package com.product.product.repository;

import com.product.product.models.Brand;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BrandRepository extends JpaRepository<Brand, Long> {
    
    Optional<Brand> findByName(String name);
    
    List<Brand> findByIsActiveTrue();
    
    List<Brand> findByIsFeaturedTrue();
    
    List<Brand> findByVerificationStatus(Brand.VerificationStatus status);
    
    @Query("SELECT b FROM Brand b WHERE b.name LIKE %:searchTerm% OR b.description LIKE %:searchTerm%")
    List<Brand> searchBrands(@Param("searchTerm") String searchTerm);
    
    boolean existsByName(String name);
}
