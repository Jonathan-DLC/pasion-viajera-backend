package com.pasionviajera.api.Dto;

import com.pasionviajera.api.model.Reserva;
import java.math.BigDecimal;
import java.time.LocalDate;

public record ReservaResponse(
        Integer id, Integer paqueteId, LocalDate fechaInicioViaje, LocalDate fechaFinViaje,
        Integer cantidadViajeros, BigDecimal totalPagar, String estado
) {
    public static ReservaResponse desde(Reserva reserva) {
        return new ReservaResponse(reserva.getId(), reserva.getPaquete().getId(),
                reserva.getFechaInicioViaje(), reserva.getFechaFinViaje(), reserva.getCantidadViajeros(),
                reserva.getTotalPagar(), reserva.getEstado());
    }
}
