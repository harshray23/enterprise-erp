package com.erp.backend.purchaseorder.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.util.List;

public record PurchaseOrderCreateRequest(

        @NotNull
        Long supplierId,

        LocalDate orderDate,

        LocalDate expectedDate,

        @NotEmpty
        @Valid
        List<PurchaseOrderItemRequest> items,

        @Size(max = 1000)
        String notes
) {
}