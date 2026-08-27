package com.erp.backend.supplier;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface SupplierRepository
        extends JpaRepository<Supplier, Long> {

    Optional<Supplier> findBySupplierCode(
            String supplierCode
    );

    boolean existsBySupplierCode(
            String supplierCode
    );

    @Query("""
            SELECT s
            FROM Supplier s
            WHERE
                (
                    :search IS NULL
                    OR :search = ''
                    OR LOWER(s.supplierCode)
                        LIKE LOWER(CONCAT('%', :search, '%'))
                    OR LOWER(s.name)
                        LIKE LOWER(CONCAT('%', :search, '%'))
                    OR LOWER(COALESCE(s.email, ''))
                        LIKE LOWER(CONCAT('%', :search, '%'))
                    OR LOWER(COALESCE(s.phone, ''))
                        LIKE LOWER(CONCAT('%', :search, '%'))
                )
                AND (:active IS NULL
                     OR s.active = :active)
            """)
    Page<Supplier> search(
            @Param("search") String search,
            @Param("active") Boolean active,
            Pageable pageable
    );
}