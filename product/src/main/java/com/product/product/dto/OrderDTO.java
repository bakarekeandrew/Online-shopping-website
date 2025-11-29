package com.product.product.dto;

import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Set;

@Getter
@Setter
@NoArgsConstructor
public class OrderDTO {
    private Long id;

    @NotNull
    private Long customerId;

    @NotNull
    private Set<Long> productIds;

    private LocalDateTime orderDate;
    private String status;
    private BigDecimal totalAmount;
} 