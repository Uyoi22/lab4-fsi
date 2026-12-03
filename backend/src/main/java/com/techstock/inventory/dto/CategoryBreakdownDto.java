package com.techstock.inventory.dto;

import java.math.BigDecimal;

public record CategoryBreakdownDto(
        String category,
        long productCount,
        int totalUnits,
        BigDecimal totalCostValue
) {
}
