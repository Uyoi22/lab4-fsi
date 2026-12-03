package com.techstock.inventory.dto;

public record SupplierResponseDto(
        Long id,
        String name,
        String contactEmail,
        String phone,
        Integer leadTimeDays,
        String paymentTerms,
        Double rating,
        long productCount
) {
}
