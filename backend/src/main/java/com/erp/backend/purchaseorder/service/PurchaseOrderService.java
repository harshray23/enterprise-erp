package com.erp.backend.purchaseorder.service;

import com.erp.backend.purchaseorder.dto.*;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;

public interface PurchaseOrderService {

    PurchaseOrderResponse create(
            PurchaseOrderCreateRequest request
    );

    PurchaseOrderResponse getById(Long id);

    Page<PurchaseOrderResponse> search(
            Long supplierId,
            PurchaseOrderStatus status,
            LocalDate fromDate,
            LocalDate toDate,
            Pageable pageable
    );

    PurchaseOrderResponse updateStatus(
            Long id,
            PurchaseOrderStatus newStatus
    );
}