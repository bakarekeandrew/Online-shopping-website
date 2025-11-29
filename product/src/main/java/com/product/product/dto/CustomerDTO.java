package com.product.product.dto;

import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

@Getter
@Setter
@NoArgsConstructor
public class CustomerDTO {
    private Long id;

    @NotBlank
    private String name;

    @Email
    private String email;

    @NotBlank
    private String phone;
} 