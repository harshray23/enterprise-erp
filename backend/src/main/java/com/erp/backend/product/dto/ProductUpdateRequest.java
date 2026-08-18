package com.erp.backend.product.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record ProductUpdateRequest(

        @NotBlank(message = "SKU is required")
        @Size(max = 100, message = "SKU must not exceed 100 characters")
        String sku,

        @NotBlank(message = "Product name is required")
        @Size(max = 200, message = "Product name must not exceed 200 characters")
        String name,

        @Size(max = 1000, message = "Description must not exceed 1000 characters")
        String description,

        @Size(max = 100, message = "Category must not exceed 100 characters")
        String category,

        @Size(max = 50, message = "Unit must not exceed 50 characters")
        String unit,

        @NotNull(message = "Purchase price is required")
        @DecimalMin(value = "0.00", message = "Purchase price cannot be negative")
        @Digits(integer = 13, fraction = 2, message = "Invalid purchase price")
        BigDecimal purchasePrice,

        @NotNull(message = "Selling price is required")
        @DecimalMin(value = "0.00", message = "Selling price cannot be negative")
        @Digits(integer = 13, fraction = 2, message = "Invalid selling price")
        BigDecimal sellingPrice,

        @NotNull(message = "Tax rate is required")
        @DecimalMin(value = "0.00", message = "Tax rate cannot be negative")
        @Digits(integer = 3, fraction = 2, message = "Invalid tax rate")
        BigDecimal taxRate,

        @NotNull(message = "Minimum stock is required")
        @DecimalMin(value = "0.00", message = "Minimum stock cannot be negative")
        @Digits(integer = 12, fraction = 3, message = "Invalid minimum stock")
        BigDecimal minimumStock,

        @DecimalMin(value = "0.00", message = "Maximum stock cannot be negative")
        @Digits(integer = 12, fraction = 3, message = "Invalid maximum stock")
        BigDecimal maximumStock,

        @NotNull(message = "Active status is required")
        Boolean active
) {
}