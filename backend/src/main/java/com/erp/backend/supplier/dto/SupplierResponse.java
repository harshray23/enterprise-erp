package com.erp.backend.supplier.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record SupplierResponse(

        Long id,
        String supplierCode,
        String name,
        String email,
        String phone,
        String address,
        String taxNumber,
        Integer paymentTermsDays,
        BigDecimal outstandingBalance,
        Boolean active,
        LocalDateTime createdAt,
        LocalDateTime updatedAt

) {
}