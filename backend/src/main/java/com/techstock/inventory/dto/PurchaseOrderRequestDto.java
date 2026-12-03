package com.techstock.inventory.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record PurchaseOrderRequestDto(
        @NotNull(message = "El producto es obligatorio")
        Long productId,

        @NotNull(message = "El proveedor es obligatorio")
        Long supplierId,

        @NotNull(message = "La cantidad es obligatoria")
        @Min(value = 1, message = "La cantidad debe ser al menos 1")
        Integer quantity
) {
}
