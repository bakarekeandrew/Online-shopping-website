package com.product.product.services;

import com.product.product.dto.BrandDTO;
import com.product.product.models.Brand;
import com.product.product.repository.BrandRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class BrandService {

    @Autowired
    private BrandRepository brandRepository;

    public List<BrandDTO> getAllBrands() {
        List<Brand> brands = brandRepository.findByIsActiveTrue();
        return brands.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public List<BrandDTO> getFeaturedBrands() {
        List<Brand> brands = brandRepository.findByIsFeaturedTrue();
        return brands.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public BrandDTO getBrandById(Long id) {
        Brand brand = brandRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Brand not found"));
        return convertToDTO(brand);
    }

    public BrandDTO createBrand(Brand brand) {
        if (brandRepository.existsByName(brand.getName())) {
            throw new RuntimeException("Brand with this name already exists");
        }
        Brand savedBrand = brandRepository.save(brand);
        return convertToDTO(savedBrand);
    }

    public BrandDTO updateBrand(Long id, Brand brand) {
        Brand existingBrand = brandRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Brand not found"));
        
        existingBrand.setName(brand.getName());
        existingBrand.setDescription(brand.getDescription());
        existingBrand.setLogoUrl(brand.getLogoUrl());
        existingBrand.setWebsite(brand.getWebsite());
        existingBrand.setCountry(brand.getCountry());
        existingBrand.setFoundedYear(brand.getFoundedYear());
        existingBrand.setVerificationStatus(brand.getVerificationStatus());
        existingBrand.setActive(brand.isActive());
        existingBrand.setFeatured(brand.isFeatured());
        
        Brand savedBrand = brandRepository.save(existingBrand);
        return convertToDTO(savedBrand);
    }

    public void deleteBrand(Long id) {
        Brand brand = brandRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Brand not found"));
        brandRepository.delete(brand);
    }

    public List<BrandDTO> searchBrands(String query) {
        List<Brand> brands = brandRepository.searchBrands(query);
        return brands.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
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
