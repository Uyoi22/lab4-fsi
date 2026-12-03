package com.techstock.inventory.dto;

import jakarta.validation.constraints.*;

public record SupplierRequestDto(
        @NotBlank(message = "El nombre del proveedor es obligatorio")
        @Size(max = 120, message = "El nombre no debe superar 120 caracteres")
        String name,

        @NotBlank(message = "El correo de contacto es obligatorio")
        @Email(message = "El correo electrónico no es válido")
        String contactEmail,

        @Size(max = 30, message = "El teléfono no debe superar 30 caracteres")
        String phone,

        @NotNull(message = "El tiempo de entrega es obligatorio")
        @Min(value = 1, message = "El tiempo de entrega debe ser al menos 1 día")
        Integer leadTimeDays,

        @NotBlank(message = "Las condiciones de pago son obligatorias")
        @Size(max = 80, message = "Las condiciones de pago no deben superar 80 caracteres")
        String paymentTerms,

        @NotNull(message = "La calificación es obligatoria")
        @DecimalMin(value = "1.0", message = "La calificación mínima es 1.0")
        @DecimalMax(value = "5.0", message = "La calificación máxima es 5.0")
        Double rating
) {
}
