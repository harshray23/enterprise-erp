package com.erp.backend.purchaseorder.dto;

import java.math.BigDecimal;

public record PurchaseOrderItemResponse(

        Long id,
        Long productId,
        String sku,
        String productName,
        BigDecimal quantity,
        BigDecimal receivedQuantity,
        BigDecimal unitPrice,
        BigDecimal taxRate,
        BigDecimal lineSubtotal,
        BigDecimal lineTax,
        BigDecimal lineTotal

) {
}