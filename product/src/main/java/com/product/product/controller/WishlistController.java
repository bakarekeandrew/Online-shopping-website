package com.product.product.controller;

import com.product.product.dto.ProductDTO;
import com.product.product.models.Wishlist;
import com.product.product.repository.WishlistRepository;
import com.product.product.services.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/wishlist")
@CrossOrigin(origins = "*")
public class WishlistController {

    @Autowired
    private WishlistRepository wishlistRepository;

    @Autowired
    private ProductService productService;

    @GetMapping("/user/{userId}")
    @PreAuthorize("hasRole('BUYER') or hasRole('ADMIN')")
    public ResponseEntity<List<ProductDTO>> getUserWishlist(@PathVariable Long userId) {
        List<Wishlist> wishlistItems = wishlistRepository.findUserWishlistOrderedByDate(userId);
        List<ProductDTO> products = wishlistItems.stream()
                .map(item -> productService.getProductById(item.getProduct().getId()))
                .filter(java.util.Optional::isPresent)
                .map(java.util.Optional::get)
                .collect(Collectors.toList());
        return ResponseEntity.ok(products);
    }

    @PostMapping("/add")
    @PreAuthorize("hasRole('BUYER') or hasRole('ADMIN')")
    public ResponseEntity<Void> addToWishlist(@RequestBody Wishlist wishlist) {
        if (wishlistRepository.existsByUserIdAndProductId(wishlist.getUser().getId(), wishlist.getProduct().getId())) {
            return ResponseEntity.badRequest().build();
        }
        wishlistRepository.save(wishlist);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/remove")
    @PreAuthorize("hasRole('BUYER') or hasRole('ADMIN')")
    public ResponseEntity<Void> removeFromWishlist(@RequestParam Long userId, @RequestParam Long productId) {
        wishlistRepository.deleteByUserIdAndProductId(userId, productId);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/check")
    @PreAuthorize("hasRole('BUYER') or hasRole('ADMIN')")
    public ResponseEntity<Boolean> checkInWishlist(@RequestParam Long userId, @RequestParam Long productId) {
        boolean exists = wishlistRepository.existsByUserIdAndProductId(userId, productId);
        return ResponseEntity.ok(exists);
    }
}
