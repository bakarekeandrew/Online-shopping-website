package com.product.product.dto;

import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

@Getter
@Setter
@NoArgsConstructor
public class ProductCategoryDTO {
    private Long id;

    @NotBlank
    private String name;

    @Size(max = 255)
    private String description;
    
    private String slug;
} 