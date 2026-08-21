package com.erp.backend.customer.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record CustomerResponse(
        Long id,
        String customerCode,
        String name,
        String email,
        String phone,
        String billingAddress,
        String shippingAddress,
        String taxNumber,
        BigDecimal creditLimit,
        BigDecimal outstandingBalance,
        Boolean active,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}