package com.product.product.controller;

import com.product.product.dto.SellerDTO;
import com.product.product.dto.MessageResponse;
import com.product.product.models.Users;
import com.product.product.services.SellerService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/seller")
public class SellerController {

    @Autowired
    private SellerService sellerService;

    @GetMapping("/profile")
    @PreAuthorize("hasRole('SELLER') or hasRole('ADMIN')")
    public ResponseEntity<?> getSellerProfile(Authentication authentication) {
        Users user = (Users) authentication.getPrincipal();
        Optional<SellerDTO> seller = sellerService.getSellerByUser(user);
        
        if (seller.isPresent()) {
            return ResponseEntity.ok(seller.get());
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    @PutMapping("/profile")
    @PreAuthorize("hasRole('SELLER') or hasRole('ADMIN')")
    public ResponseEntity<?> updateSellerProfile(@Valid @RequestBody SellerDTO sellerDTO, 
                                                Authentication authentication) {
        Users user = (Users) authentication.getPrincipal();
        Optional<SellerDTO> existingSeller = sellerService.getSellerByUser(user);
        
        if (existingSeller.isPresent()) {
            SellerDTO updated = sellerService.updateSeller(existingSeller.get().getId(), sellerDTO);
            return ResponseEntity.ok(updated);
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping("/all")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<SellerDTO>> getAllSellers() {
        return ResponseEntity.ok(sellerService.getAllSellers());
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> getSellerById(@PathVariable Long id) {
        Optional<SellerDTO> seller = sellerService.getSellerById(id);
        if (seller.isPresent()) {
            return ResponseEntity.ok(seller.get());
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> updateSeller(@PathVariable Long id, @Valid @RequestBody SellerDTO sellerDTO) {
        try {
            SellerDTO updated = sellerService.updateSeller(id, sellerDTO);
            return ResponseEntity.ok(updated);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> deleteSeller(@PathVariable Long id) {
        if (sellerService.deleteSeller(id)) {
            return ResponseEntity.ok(new MessageResponse("Seller deleted successfully"));
        } else {
            return ResponseEntity.notFound().build();
        }
    }
}
