package com.erp.backend.grn.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public record GrnResponse(

        Long id,

        String grnNumber,

        Long purchaseOrderId,

        String purchaseOrderNumber,

        LocalDate receiptDate,

        GrnStatus status,

        String notes,

        Long createdBy,

        List<GrnItemResponse> items,

        LocalDateTime createdAt,
        LocalDateTime updatedAt

) {
}