package com.techstock.inventory.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record ProductRequestDto(
        @NotBlank(message = "El SKU es obligatorio")
        @Size(max = 40, message = "El SKU no debe superar 40 caracteres")
        String sku,

        @NotBlank(message = "El nombre del producto es obligatorio")
        @Size(max = 150, message = "El nombre no debe superar 150 caracteres")
        String name,

        @NotBlank(message = "La marca es obligatoria")
        @Size(max = 80, message = "La marca no debe superar 80 caracteres")
        String brand,

        @NotBlank(message = "La categoría es obligatoria")
        @Size(max = 60, message = "La categoría no debe superar 60 caracteres")
        String category,

        @Size(max = 80, message = "La subcategoría no debe superar 80 caracteres")
        String subcategory,

        @NotNull(message = "El costo unitario es obligatorio")
        @DecimalMin(value = "0.0", inclusive = true, message = "El costo unitario debe ser mayor o igual a 0")
        BigDecimal unitCost,

        @NotNull(message = "El precio de venta es obligatorio")
        @DecimalMin(value = "0.0", inclusive = true, message = "El precio de venta debe ser mayor o igual a 0")
        BigDecimal salePrice,

        @NotNull(message = "El stock actual es obligatorio")
        @Min(value = 0, message = "El stock actual no puede ser negativo")
        Integer currentStock,

        @NotNull(message = "El stock mínimo es obligatorio")
        @Min(value = 0, message = "El stock mínimo no puede ser negativo")
        Integer minStock,

        @NotNull(message = "El stock ideal es obligatorio")
        @Min(value = 0, message = "El stock ideal no puede ser negativo")
        Integer idealStock,

        @NotNull(message = "Los días en inventario son obligatorios")
        @Min(value = 0, message = "Los días en inventario no pueden ser negativos")
        Integer daysInInventory,

        @NotNull(message = "El proveedor es obligatorio")
        Long supplierId
) {
}
