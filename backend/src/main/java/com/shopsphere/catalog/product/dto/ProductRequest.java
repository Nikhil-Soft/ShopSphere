package com.shopsphere.catalog.product.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record ProductRequest(

        @NotBlank
        @Size(max = 255)
        String name,

        String description,

        @NotBlank
        @Size(max = 100)
        String sku,

        @NotNull
        @DecimalMin("0.01")
        @Digits(integer = 10, fraction = 2)
        BigDecimal price,

        @NotNull
        Long categoryId,

        @Size(max = 150)
        String brand,

        @Size(max = 1000)
        String imageUrl,

        @NotNull
        @Min(0)
        Integer stockQuantity

) {}
