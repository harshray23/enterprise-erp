package com.erp.backend.supplier.service;

import com.erp.backend.supplier.dto.SupplierCreateRequest;
import com.erp.backend.supplier.dto.SupplierResponse;
import com.erp.backend.supplier.dto.SupplierUpdateRequest;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface SupplierService {

    SupplierResponse create(
            SupplierCreateRequest request
    );

    SupplierResponse getById(Long id);

    Page<SupplierResponse> search(
            String search,
            Boolean active,
            Pageable pageable
    );

    SupplierResponse update(
            Long id,
            SupplierUpdateRequest request
    );

    void delete(Long id);
}