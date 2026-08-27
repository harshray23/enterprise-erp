package com.erp.backend.salesorder.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public record SalesOrderResponse(

        Long id,
        String orderNumber,
        Long customerId,
        String customerCode,
        String customerName,
        LocalDate orderDate,
        SalesOrderStatus status,
        BigDecimal subtotal,
        BigDecimal taxAmount,
        BigDecimal totalAmount,
        String notes,
        Long createdBy,
        List<SalesOrderItemResponse> items,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}