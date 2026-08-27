package com.erp.backend.supplier.dto;

import jakarta.validation.constraints.*;

public record SupplierUpdateRequest(

        @NotBlank
        @Size(max = 50)
        String supplierCode,

        @NotBlank
        @Size(max = 200)
        String name,

        @Email
        @Size(max = 150)
        String email,

        @Size(max = 30)
        String phone,

        @Size(max = 500)
        String address,

        @Size(max = 100)
        String taxNumber,

        @Min(0)
        Integer paymentTermsDays,

        @NotNull
        Boolean active
) {
}