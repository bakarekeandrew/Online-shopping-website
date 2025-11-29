package com.product.product.controller;

import com.product.product.dto.BrandDTO;
import com.product.product.models.Brand;
import com.product.product.repository.BrandRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/brands")
@CrossOrigin(origins = "*")
public class BrandController {

    @Autowired
    private BrandRepository brandRepository;

    @GetMapping
    public ResponseEntity<List<BrandDTO>> getAllBrands() {
        List<Brand> brands = brandRepository.findByIsActiveTrue();
        List<BrandDTO> brandDTOs = brands.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
        return ResponseEntity.ok(brandDTOs);
    }

    @GetMapping("/featured")
    public ResponseEntity<List<BrandDTO>> getFeaturedBrands() {
        List<Brand> brands = brandRepository.findByIsFeaturedTrue();
        List<BrandDTO> brandDTOs = brands.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
        return ResponseEntity.ok(brandDTOs);
    }

    @GetMapping("/{id}")
    public ResponseEntity<BrandDTO> getBrandById(@PathVariable Long id) {
        return brandRepository.findById(id)
                .map(this::convertToDTO)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/search")
    public ResponseEntity<List<BrandDTO>> searchBrands(@RequestParam String query) {
        List<Brand> brands = brandRepository.searchBrands(query);
        List<BrandDTO> brandDTOs = brands.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
        return ResponseEntity.ok(brandDTOs);
    }

    @PostMapping
    public ResponseEntity<BrandDTO> createBrand(@RequestBody Brand brand) {
        if (brandRepository.existsByName(brand.getName())) {
            return ResponseEntity.badRequest().build();
        }
        Brand savedBrand = brandRepository.save(brand);
        return ResponseEntity.ok(convertToDTO(savedBrand));
    }

    @PutMapping("/{id}")
    public ResponseEntity<BrandDTO> updateBrand(@PathVariable Long id, @RequestBody Brand brand) {
        return brandRepository.findById(id)
                .map(existingBrand -> {
                    brand.setId(id);
                    Brand savedBrand = brandRepository.save(brand);
                    return ResponseEntity.ok(convertToDTO(savedBrand));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteBrand(@PathVariable Long id) {
        return brandRepository.findById(id)
                .map(brand -> {
                    brandRepository.delete(brand);
                    return ResponseEntity.ok().<Void>build();
                })
                .orElse(ResponseEntity.notFound().build());
    }

    private BrandDTO convertToDTO(Brand brand) {
        return new BrandDTO(
                brand.getId(),
                brand.getName(),
                brand.getDescription(),
                brand.getLogoUrl(),
                brand.getWebsite(),
                brand.getCountry(),
                brand.getFoundedYear(),
                brand.getVerificationStatus().name(),
                brand.isActive(),
                brand.isFeatured(),
                brand.getCreatedAt(),
                brand.getUpdatedAt(),
                0 // Temporarily set to 0 since products relationship is commented out
        );
    }
}
