package com.erp.backend.purchaseorder.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record PurchaseOrderItemRequest(

        @NotNull
        Long productId,

        @NotNull
        @DecimalMin("0.001")
        @Digits(integer = 12, fraction = 3)
        BigDecimal quantity,

        @NotNull
        @DecimalMin("0.00")
        @Digits(integer = 13, fraction = 2)
        BigDecimal unitPrice,

        @DecimalMin("0.00")
        @Digits(integer = 3, fraction = 2)
        BigDecimal taxRate
) {
}