package com.techstock.inventory.dto;

import java.math.BigDecimal;

public record PurchaseOrderSuggestionDto(
        Long productId,
        String sku,
        String productName,
        String category,
        Long supplierId,
        String supplierName,
        Integer supplierLeadTimeDays,
        Integer currentStock,
        Integer minStock,
        Integer idealStock,
        Integer suggestedQuantity,
        BigDecimal unitCost,
        BigDecimal estimatedCost,
        boolean withinBudget,
        String reason
) {
}
