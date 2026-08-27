package com.erp.backend.grn.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.util.List;

public record GrnCreateRequest(

        @NotNull(message = "Purchase order ID is required")
        Long purchaseOrderId,

        LocalDate receiptDate,

        @NotEmpty(message = "At least one GRN item is required")
        @Valid
        List<GrnItemRequest> items,

        @Size(max = 1000)
        String notes
) {
}