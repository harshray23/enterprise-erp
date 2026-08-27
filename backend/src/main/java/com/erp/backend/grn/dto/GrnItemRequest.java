package com.erp.backend.grn.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record GrnItemRequest(

        @NotNull(message = "Purchase order item ID is required")
        Long purchaseOrderItemId,

        @NotNull(message = "Quantity is required")
        @DecimalMin(
                value = "0.001",
                message = "Quantity must be greater than zero"
        )
        @Digits(
                integer = 12,
                fraction = 3
        )
        BigDecimal quantity
) {
}