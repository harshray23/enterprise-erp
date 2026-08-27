package com.erp.backend.grn;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface GrnRepository
        extends JpaRepository<Grn, Long> {

    Optional<Grn> findByGrnNumber(
            String grnNumber
    );

    Page<Grn> findByPurchaseOrderId(
            Long purchaseOrderId,
            Pageable pageable
    );
}