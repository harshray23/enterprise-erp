package com.erp.backend.invoice;

import com.erp.backend.invoice.dto.InvoiceStatus;

import jakarta.persistence.LockModeType;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

import java.time.LocalDate;
import java.util.Optional;

public interface InvoiceRepository
        extends JpaRepository<Invoice, Long> {

    Optional<Invoice> findByInvoiceNumber(
            String invoiceNumber
    );

    Optional<Invoice> findBySalesOrderId(
            Long salesOrderId
    );

    Page<Invoice> findByStatus(
            InvoiceStatus status,
            Pageable pageable
    );

    Page<Invoice> findByInvoiceDateBetween(
            LocalDate from,
            LocalDate to,
            Pageable pageable
    );

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Invoice> findWithLockById(Long id);
}