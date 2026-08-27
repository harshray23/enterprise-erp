package com.erp.backend.invoice.service;

import com.erp.backend.invoice.dto.InvoiceResponse;
import com.erp.backend.invoice.dto.InvoiceStatus;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface InvoiceService {

    InvoiceResponse generateFromSalesOrder(
            Long salesOrderId
    );

    InvoiceResponse getById(Long id);

    Page<InvoiceResponse> search(
            InvoiceStatus status,
            Pageable pageable
    );
}