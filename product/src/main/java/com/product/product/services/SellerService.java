package com.product.product.services;

import com.product.product.dto.SellerDTO;
import com.product.product.models.Seller;
import com.product.product.models.Users;
import com.product.product.repository.SellerRepository;
import com.product.product.repository.UsersRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class SellerService {

    @Autowired
    private SellerRepository sellerRepository;

    @Autowired
    private UsersRepository usersRepository;

    public SellerDTO createSeller(SellerDTO sellerDTO) {
        Seller seller = toEntity(sellerDTO);
        return toDTO(sellerRepository.save(seller));
    }

    public List<SellerDTO> getAllSellers() {
        return sellerRepository.findAll().stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    public Optional<SellerDTO> getSellerById(Long id) {
        return sellerRepository.findById(id).map(this::toDTO);
    }

    public Optional<SellerDTO> getSellerByUser(Users user) {
        return sellerRepository.findByUser(user).map(this::toDTO);
    }

    public SellerDTO updateSeller(Long id, SellerDTO sellerDTO) {
        return sellerRepository.findById(id)
                .map(seller -> {
                    seller.setCompanyName(sellerDTO.getCompanyName());
                    seller.setBusinessEmail(sellerDTO.getBusinessEmail());
                    seller.setBusinessPhone(sellerDTO.getBusinessPhone());
                    seller.setBusinessAddress(sellerDTO.getBusinessAddress());
                    seller.setTaxId(sellerDTO.getTaxId());
                    seller.setDescription(sellerDTO.getDescription());
                    seller.setWebsiteUrl(sellerDTO.getWebsiteUrl());
                    seller.setLogoUrl(sellerDTO.getLogoUrl());
                    if (sellerDTO.getVerificationStatus() != null) {
                        seller.setVerificationStatus(sellerDTO.getVerificationStatus());
                    }
                    return toDTO(sellerRepository.save(seller));
                })
                .orElseThrow(() -> new RuntimeException("Seller not found with id: " + id));
    }

    public boolean deleteSeller(Long id) {
        if (sellerRepository.existsById(id)) {
            sellerRepository.deleteById(id);
            return true;
        }
        return false;
    }

    private SellerDTO toDTO(Seller seller) {
        SellerDTO dto = new SellerDTO();
        dto.setId(seller.getId());
        dto.setCompanyName(seller.getCompanyName());
        dto.setBusinessEmail(seller.getBusinessEmail());
        dto.setBusinessPhone(seller.getBusinessPhone());
        dto.setBusinessAddress(seller.getBusinessAddress());
        dto.setTaxId(seller.getTaxId());
        dto.setDescription(seller.getDescription());
        dto.setWebsiteUrl(seller.getWebsiteUrl());
        dto.setLogoUrl(seller.getLogoUrl());
        dto.setVerificationStatus(seller.getVerificationStatus());
        dto.setCreatedAt(seller.getCreatedAt());
        dto.setUpdatedAt(seller.getUpdatedAt());
        
        if (seller.getUser() != null) {
            dto.setUserId(seller.getUser().getId());
            dto.setUsername(seller.getUser().getUsername());
            dto.setEmail(seller.getUser().getEmail());
            dto.setFirstName(seller.getUser().getFirstName());
            dto.setLastName(seller.getUser().getLastName());
        }
        
        return dto;
    }

    private Seller toEntity(SellerDTO dto) {
        Seller seller = new Seller();
        seller.setId(dto.getId());
        seller.setCompanyName(dto.getCompanyName());
        seller.setBusinessEmail(dto.getBusinessEmail());
        seller.setBusinessPhone(dto.getBusinessPhone());
        seller.setBusinessAddress(dto.getBusinessAddress());
        seller.setTaxId(dto.getTaxId());
        seller.setDescription(dto.getDescription());
        seller.setWebsiteUrl(dto.getWebsiteUrl());
        seller.setLogoUrl(dto.getLogoUrl());
        
        if (dto.getVerificationStatus() != null) {
            seller.setVerificationStatus(dto.getVerificationStatus());
        }
        
        if (dto.getUserId() != null) {
            Users user = usersRepository.findById(dto.getUserId())
                    .orElseThrow(() -> new RuntimeException("User not found with id: " + dto.getUserId()));
            seller.setUser(user);
        }
        
        return seller;
    }
}
