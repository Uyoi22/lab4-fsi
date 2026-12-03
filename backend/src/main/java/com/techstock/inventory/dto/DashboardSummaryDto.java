package com.techstock.inventory.dto;

import java.math.BigDecimal;
import java.util.List;

public record DashboardSummaryDto(
        String period,
        BigDecimal monthlyRevenue,
        BigDecimal paymentCommitments,
        BigDecimal reorderCapacity,
        BigDecimal immobilizedCapital,
        long totalProducts,
        long criticalCount,
        long staleCount,
        BigDecimal staleCapital,
        List<CategoryBreakdownDto> categoryBreakdown
) {
}
