package com.erp.backend.grn.service;

import com.erp.backend.grn.dto.GrnCreateRequest;
import com.erp.backend.grn.dto.GrnResponse;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface GrnService {

    GrnResponse create(
            GrnCreateRequest request
    );

    GrnResponse getById(Long id);

    Page<GrnResponse> search(
            Long purchaseOrderId,
            Pageable pageable
    );
}