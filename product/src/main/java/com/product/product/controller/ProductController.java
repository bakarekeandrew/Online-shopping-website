package com.product.product.controller;

import com.product.product.dto.ProductDTO;
import com.product.product.dto.MessageResponse;
import com.product.product.models.Users;
import com.product.product.services.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;

import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/products")
public class ProductController {
    
    @Autowired
    private ProductService productService;

    // ========== WEB PAGES (HTML) ==========
    
    @GetMapping
    public String redirectToShop() {
        return "redirect:/products/shop";
    }

    @GetMapping("/shop")
    public String showProductShop(Model model) {
        model.addAttribute("products", productService.getAllProducts());
        return "products";
    }

    @GetMapping("/{id}")
    public String getProductDetails(@PathVariable Long id, Model model) {
        Optional<ProductDTO> productOpt = productService.getProductById(id);
        if (productOpt.isPresent()) {
            model.addAttribute("product", productOpt.get());
            return "product-details";
        } else {
            return "redirect:/products/shop";
        }
    }

    // ========== API ENDPOINTS (JSON) ==========
    
    @PostMapping("/api")
    @ResponseBody
    public ResponseEntity<ProductDTO> createProduct(@Valid @RequestBody ProductDTO productDTO) {
        return ResponseEntity.ok(productService.createProduct(productDTO));
    }

    @GetMapping("/api")
    @ResponseBody
    public ResponseEntity<List<ProductDTO>> getAllProducts() {
        System.out.println("=== PRODUCT CONTROLLER: GET ALL PRODUCTS API CALLED ===");
        try {
            System.out.println("Calling productService.getAllProducts()...");
            List<ProductDTO> products = productService.getAllProducts();
            System.out.println("Successfully retrieved " + products.size() + " products from service");
            System.out.println("Returning ResponseEntity.ok() with products");
            return ResponseEntity.ok(products);
        } catch (Exception e) {
            System.err.println("=== PRODUCT CONTROLLER ERROR ===");
            System.err.println("Error in getAllProducts API: " + e.getMessage());
            System.err.println("Error class: " + e.getClass().getSimpleName());
            System.err.println("Stack trace:");
            e.printStackTrace();
            System.err.println("=== END PRODUCT CONTROLLER ERROR ===");
            return ResponseEntity.status(500).body(null);
        }
    }

    @GetMapping("/api/{id}")
    @ResponseBody
    public ResponseEntity<ProductDTO> getProductById(@PathVariable Long id) {
        Optional<ProductDTO> product = productService.getProductById(id);
        return product.map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/api/{id}")
    @ResponseBody
    public ResponseEntity<ProductDTO> updateProduct(@PathVariable Long id, @Valid @RequestBody ProductDTO productDTO) {
        ProductDTO updated = productService.updateProduct(id, productDTO);
        if (updated != null) {
            return ResponseEntity.ok(updated);
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    @DeleteMapping("/api/{id}")
    @ResponseBody
    public ResponseEntity<?> deleteProduct(@PathVariable Long id) {
        if (productService.deleteProduct(id)) {
            return ResponseEntity.ok(new MessageResponse("Product deleted successfully"));
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    // ========== SELLER ENDPOINTS ==========
    
    @PostMapping("/api/seller")
    @ResponseBody
    @PreAuthorize("hasRole('SELLER') or hasRole('ADMIN')")
    public ResponseEntity<ProductDTO> createProductForSeller(@Valid @RequestBody ProductDTO productDTO, 
                                                           Authentication authentication) {
        try {
            System.out.println("=== BACKEND: CREATE PRODUCT FOR SELLER STARTED ===");
            System.out.println("Product DTO received: " + productDTO);
            System.out.println("Product DTO category field: " + productDTO.getCategory());
            System.out.println("Product DTO category field type: " + (productDTO.getCategory() != null ? productDTO.getCategory().getClass().getSimpleName() : "null"));
            System.out.println("Product DTO category field length: " + (productDTO.getCategory() != null ? productDTO.getCategory().length() : "null"));
            System.out.println("Product DTO category field isEmpty: " + (productDTO.getCategory() != null ? productDTO.getCategory().isEmpty() : "null"));
            System.out.println("Product DTO category field equals '': " + (productDTO.getCategory() != null ? productDTO.getCategory().equals("") : "null"));
            System.out.println("Authentication: " + authentication);
            System.out.println("Principal: " + authentication.getPrincipal());
            
            Users user = (Users) authentication.getPrincipal();
            System.out.println("User extracted: " + user);
            System.out.println("User ID: " + user.getId());
            System.out.println("User roles: " + user.getAuthorities());
            
            ProductDTO created = productService.createProductForSeller(productDTO, user);
            System.out.println("Product created successfully: " + created);
            System.out.println("Created product category: " + created.getCategory());
            System.out.println("=== BACKEND: CREATE PRODUCT FOR SELLER COMPLETED ===");
            
            return ResponseEntity.ok(created);
        } catch (Exception e) {
            System.err.println("=== BACKEND: ERROR IN CREATE PRODUCT FOR SELLER ===");
            System.err.println("Exception: " + e.getClass().getSimpleName());
            System.err.println("Message: " + e.getMessage());
            e.printStackTrace();
            throw e;
        }
    }

    @GetMapping("/api/seller/my-products")
    @ResponseBody
    @PreAuthorize("hasRole('SELLER') or hasRole('ADMIN')")
    public ResponseEntity<List<ProductDTO>> getMyProducts(Authentication authentication) {
        Users user = (Users) authentication.getPrincipal();
        List<ProductDTO> products = productService.getProductsBySeller(user);
        return ResponseEntity.ok(products);
    }

    // ========== SEARCH ENDPOINTS ==========
    
    @GetMapping("/api/search")
    @ResponseBody
    public ResponseEntity<List<ProductDTO>> searchProducts(@RequestParam String query) {
        List<ProductDTO> products = productService.searchProducts(query);
        return ResponseEntity.ok(products);
    }

    @GetMapping("/api/category/{categoryId}")
    @ResponseBody
    public ResponseEntity<List<ProductDTO>> getProductsByCategory(@PathVariable Long categoryId) {
        List<ProductDTO> products = productService.getProductsByCategory(categoryId);
        return ResponseEntity.ok(products);
    }

    @GetMapping("/api/featured")
    @ResponseBody
    public ResponseEntity<List<ProductDTO>> getFeaturedProducts() {
        List<ProductDTO> products = productService.getFeaturedProducts();
        return ResponseEntity.ok(products);
    }

}