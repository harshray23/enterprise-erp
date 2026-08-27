package com.erp.backend.salesorder.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.util.List;

public record SalesOrderCreateRequest(

        @NotNull(message = "Customer ID is required")
        Long customerId,

        LocalDate orderDate,

        @NotEmpty(message = "At least one item is required")
        @Valid
        List<SalesOrderItemRequest> items,

        @Size(max = 1000)
        String notes
) {
}