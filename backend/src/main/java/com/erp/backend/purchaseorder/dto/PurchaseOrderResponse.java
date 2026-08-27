package com.erp.backend.purchaseorder.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public record PurchaseOrderResponse(

        Long id,
        String orderNumber,
        Long supplierId,
        String supplierCode,
        String supplierName,
        LocalDate orderDate,
        PurchaseOrderStatus status,
        BigDecimal subtotal,
        BigDecimal taxAmount,
        BigDecimal totalAmount,
        LocalDate expectedDate,
        String notes,
        Long createdBy,
        List<PurchaseOrderItemResponse> items,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}