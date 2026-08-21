package com.erp.backend.dashboard.service;

import com.erp.backend.dashboard.dto.DashboardSummaryResponse;
import com.erp.backend.product.ProductRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class DashboardServiceImpl implements DashboardService {

    private final ProductRepository productRepository;

    public DashboardServiceImpl(
            ProductRepository productRepository
    ) {
        this.productRepository = productRepository;
    }

    @Override
    public DashboardSummaryResponse getSummary() {

        long totalProducts =
                productRepository.count();

        long activeProducts =
                productRepository.countByActiveTrue();

        long inactiveProducts =
                productRepository.countByActiveFalse();

        long lowStockProducts =
                productRepository
                        .findLowStockProducts(
                                org.springframework.data.domain.PageRequest.of(
                                        0,
                                        1
                                )
                        )
                        .getTotalElements();

        return new DashboardSummaryResponse(
                totalProducts,
                activeProducts,
                lowStockProducts,
                inactiveProducts
        );
    }
}