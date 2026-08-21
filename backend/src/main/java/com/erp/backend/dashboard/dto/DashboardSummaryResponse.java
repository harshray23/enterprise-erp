package com.erp.backend.dashboard.dto;

public record DashboardSummaryResponse(
        long totalProducts,
        long activeProducts,
        long lowStockProducts,
        long inactiveProducts
) {
}