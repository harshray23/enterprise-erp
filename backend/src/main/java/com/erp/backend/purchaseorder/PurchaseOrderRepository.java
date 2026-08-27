package com.erp.backend.purchaseorder;

import com.erp.backend.purchaseorder.dto.PurchaseOrderStatus;

import jakarta.persistence.LockModeType;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.Optional;

public interface PurchaseOrderRepository
        extends JpaRepository<PurchaseOrder, Long> {

    @Query("""
            SELECT o
            FROM PurchaseOrder o
            JOIN o.supplier s
            WHERE
                (
                    :supplierId IS NULL
                    OR s.id = :supplierId
                )
                AND (
                    :status IS NULL
                    OR o.status = :status
                )
                AND (
                    :fromDate IS NULL
                    OR o.orderDate >= :fromDate
                )
                AND (
                    :toDate IS NULL
                    OR o.orderDate <= :toDate
                )
            ORDER BY o.orderDate DESC, o.id DESC
            """)
    Page<PurchaseOrder> search(
            @Param("supplierId") Long supplierId,
            @Param("status") PurchaseOrderStatus status,
            @Param("fromDate") LocalDate fromDate,
            @Param("toDate") LocalDate toDate,
            Pageable pageable
    );

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            SELECT o
            FROM PurchaseOrder o
            WHERE o.id = :id
            """)
    Optional<PurchaseOrder> findByIdForUpdate(
            @Param("id") Long id
    );
}