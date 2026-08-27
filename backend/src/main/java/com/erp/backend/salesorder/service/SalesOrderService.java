package com.erp.backend.salesorder.service;

import com.erp.backend.salesorder.dto.*;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface SalesOrderService {

    SalesOrderResponse create(
            SalesOrderCreateRequest request
    );

    SalesOrderResponse getById(Long id);

    Page<SalesOrderResponse> search(
            Long customerId,
            SalesOrderStatus status,
            java.time.LocalDate fromDate,
            java.time.LocalDate toDate,
            Pageable pageable
    );

    SalesOrderResponse updateStatus(
            Long id,
            SalesOrderStatus newStatus
    );
}