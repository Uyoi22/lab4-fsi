package com.techstock.inventory.dto;

import java.math.BigDecimal;
import java.util.List;

public record PurchaseOrderSuggestionsResponseDto(
        BigDecimal reorderCapacity,
        List<PurchaseOrderSuggestionDto> suggestions
) {
}
