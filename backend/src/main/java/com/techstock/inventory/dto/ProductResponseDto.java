package com.techstock.inventory.dto;

import java.math.BigDecimal;

public record ProductResponseDto(
        Long id,
        String sku,
        String name,
        String brand,
        String category,
        String subcategory,
        BigDecimal unitCost,
        BigDecimal salePrice,
        Integer currentStock,
        Integer minStock,
        Integer idealStock,
        Integer daysInInventory,
        boolean critical,
        boolean stale,
        BigDecimal immobilizedValue,
        Long supplierId,
        String supplierName
) {
}
