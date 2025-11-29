package com.product.product.repository;

import com.product.product.models.Seller;
import com.product.product.models.Users;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface SellerRepository extends JpaRepository<Seller, Long> {
    Optional<Seller> findByUser(Users user);
    Optional<Seller> findByBusinessEmail(String businessEmail);
}
