package com.product.product.dto;

import com.product.product.models.Seller.VerificationStatus;
import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
public class SellerDTO {
    private Long id;

    @NotBlank
    private String companyName;

    @NotBlank
    private String businessEmail;

    @NotBlank
    private String businessPhone;

    private String businessAddress;
    private String taxId;
    private String description;
    private String websiteUrl;
    private String logoUrl;
    
    private VerificationStatus verificationStatus;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    // User information
    private Long userId;
    private String username;
    private String email;
    private String firstName;
    private String lastName;
}
