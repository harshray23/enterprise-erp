package com.erp.backend.product.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record ProductResponse(

        Long id,
        String sku,
        String name,
        String description,
        String category,
        String unit,
        BigDecimal purchasePrice,
        BigDecimal sellingPrice,
        BigDecimal taxRate,
        BigDecimal currentStock,
        BigDecimal minimumStock,
        BigDecimal maximumStock,
        Boolean active,
        boolean lowStock,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}