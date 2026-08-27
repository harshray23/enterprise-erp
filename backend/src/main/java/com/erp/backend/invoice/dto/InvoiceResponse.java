package com.erp.backend.invoice.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public record InvoiceResponse(

        Long id,

        String invoiceNumber,

        Long salesOrderId,

        String salesOrderNumber,

        Long customerId,

        String customerCode,

        String customerName,

        LocalDate invoiceDate,

        InvoiceStatus status,

        BigDecimal subtotal,

        BigDecimal taxAmount,

        BigDecimal totalAmount,

        String notes,

        List<InvoiceItemResponse> items,

        Long createdBy,

        LocalDateTime createdAt,

        LocalDateTime updatedAt

) {
}