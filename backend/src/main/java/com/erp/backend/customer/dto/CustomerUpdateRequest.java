package com.erp.backend.customer.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record CustomerUpdateRequest(

        @NotBlank(message = "Customer code is required")
        @Size(max = 50)
        String customerCode,

        @NotBlank(message = "Customer name is required")
        @Size(max = 200)
        String name,

        @Email(message = "Invalid email address")
        @Size(max = 150)
        String email,

        @Size(max = 30)
        String phone,

        @Size(max = 500)
        String billingAddress,

        @Size(max = 500)
        String shippingAddress,

        @Size(max = 100)
        String taxNumber,

        @DecimalMin(value = "0.00")
        @Digits(integer = 13, fraction = 2)
        BigDecimal creditLimit,

        @NotNull(message = "Active status is required")
        Boolean active
) {
}