package com.erp.backend.grn.dto;

import java.math.BigDecimal;

public record GrnItemResponse(

        Long id,

        Long purchaseOrderItemId,

        Long productId,

        String sku,

        String productName,

        BigDecimal quantity,

        BigDecimal unitCost

) {
}