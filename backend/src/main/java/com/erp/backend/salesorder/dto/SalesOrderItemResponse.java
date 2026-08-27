package com.erp.backend.salesorder.dto;

import java.math.BigDecimal;

public record SalesOrderItemResponse(

        Long id,
        Long productId,
        String sku,
        String productName,
        BigDecimal quantity,
        BigDecimal unitPrice,
        BigDecimal taxRate,
        BigDecimal lineSubtotal,
        BigDecimal lineTax,
        BigDecimal lineTotal
) {
}