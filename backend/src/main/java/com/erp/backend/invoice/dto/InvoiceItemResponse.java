package com.erp.backend.invoice.dto;

import java.math.BigDecimal;

public record InvoiceItemResponse(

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