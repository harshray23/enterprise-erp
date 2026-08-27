package com.erp.backend.salesorder;

import com.erp.backend.salesorder.dto.SalesOrderStatus;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.Optional;

public interface SalesOrderRepository
        extends JpaRepository<SalesOrder, Long> {

    Optional<SalesOrder> findByOrderNumber(
            String orderNumber
    );

    @Query("""
            SELECT o
            FROM SalesOrder o
            JOIN o.customer c
            WHERE
                (
                    :customerId IS NULL
                    OR c.id = :customerId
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
    Page<SalesOrder> search(
            @Param("customerId") Long customerId,
            @Param("status") SalesOrderStatus status,
            @Param("fromDate") LocalDate fromDate,
            @Param("toDate") LocalDate toDate,
            Pageable pageable
    );

    long countByStatus(SalesOrderStatus status);
}