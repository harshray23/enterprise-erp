package com.erp.backend.salesorder.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record SalesOrderItemRequest(

        @NotNull(message = "Product ID is required")
        Long productId,

        @NotNull(message = "Quantity is required")
        @DecimalMin(
                value = "0.001",
                message = "Quantity must be greater than zero"
        )
        @Digits(
                integer = 12,
                fraction = 3,
                message = "Invalid quantity"
        )
        BigDecimal quantity,

        @NotNull(message = "Unit price is required")
        @DecimalMin(
                value = "0.00",
                message = "Unit price cannot be negative"
        )
        @Digits(
                integer = 13,
                fraction = 2,
                message = "Invalid unit price"
        )
        BigDecimal unitPrice,

        @DecimalMin(
                value = "0.00",
                message = "Tax rate cannot be negative"
        )
        @Digits(
                integer = 3,
                fraction = 2
        )
        BigDecimal taxRate
) {
}