package com.erp.backend.product;

import jakarta.persistence.LockModeType;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.Optional;

public interface ProductRepository
        extends JpaRepository<Product, Long> {

    Optional<Product> findBySku(String sku);

    boolean existsBySku(String sku);

    @Query("""
            SELECT p
            FROM Product p
            WHERE
                (
                    :search IS NULL
                    OR :search = ''
                    OR LOWER(p.sku)
                        LIKE LOWER(CONCAT('%', :search, '%'))
                    OR LOWER(p.name)
                        LIKE LOWER(CONCAT('%', :search, '%'))
                    OR LOWER(COALESCE(p.category, ''))
                        LIKE LOWER(CONCAT('%', :search, '%'))
                )
                AND (
                    :active IS NULL
                    OR p.active = :active
                )
            """)
    Page<Product> search(
            @Param("search") String search,
            @Param("active") Boolean active,
            Pageable pageable
    );

    @Query("""
            SELECT p
            FROM Product p
            WHERE p.active = true
            AND p.currentStock <= p.minimumStock
            ORDER BY p.currentStock ASC
            """)
    Page<Product> findLowStockProducts(
            Pageable pageable
    );

    long countByActiveTrue();

    long countByActiveFalse();

    @Query("""
            SELECT COALESCE(SUM(p.currentStock), 0)
            FROM Product p
            WHERE p.active = true
            """)
    BigDecimal sumCurrentStock();

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            SELECT p
            FROM Product p
            WHERE p.id = :id
            """)
    Optional<Product> findByIdForUpdate(
            @Param("id") Long id
    );
}