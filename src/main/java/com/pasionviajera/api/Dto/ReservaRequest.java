package com.pasionviajera.api.Dto;

import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.time.LocalDate;

public record ReservaRequest(
        @NotNull @Positive Integer paqueteId,
        @NotNull @FutureOrPresent LocalDate fechaInicioViaje,
        @NotNull @Positive Integer cantidadViajeros
) {}
