package com.techstock.inventory.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record PurchaseOrderResponseDto(
        Long id,
        Long productId,
        String sku,
        String productName,
        Long supplierId,
        String supplierName,
        Integer quantity,
        BigDecimal unitCost,
        BigDecimal totalCost,
        String status,
        LocalDateTime createdAt
) {
}
