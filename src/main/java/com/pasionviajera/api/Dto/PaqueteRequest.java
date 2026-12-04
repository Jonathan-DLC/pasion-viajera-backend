package com.pasionviajera.api.Dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

public record PaqueteRequest(
        @NotNull @Positive Integer destinoId,
        @NotBlank @Size(max = 150) String titulo,
        String descripcion,
        @NotNull @DecimalMin("0.01") @Digits(integer = 8, fraction = 2) BigDecimal precioPorPersona,
        @NotNull @Positive Integer duracionDias,
        @NotNull @PositiveOrZero Integer cuposDisponibles
) {}
