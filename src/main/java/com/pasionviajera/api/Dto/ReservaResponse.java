package com.pasionviajera.api.Dto;

import com.pasionviajera.api.model.Pago;
import com.pasionviajera.api.model.Reserva;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record ReservaResponse(
        Integer id, Integer paqueteId, LocalDate fechaInicioViaje, LocalDate fechaFinViaje,
        Integer cantidadViajeros, BigDecimal totalPagar, String estado,
        String estadoPago, String referenciaPago, BigDecimal totalPagado, BigDecimal saldoPendiente
) {
    public static ReservaResponse desde(Reserva reserva) {
        return desde(reserva, List.of());
    }

    public static ReservaResponse desde(Reserva reserva, List<Pago> pagos) {
        ResumenPago pago = ResumenPago.de(reserva, pagos);
        return new ReservaResponse(reserva.getId(), reserva.getPaquete().getId(),
                reserva.getFechaInicioViaje(), reserva.getFechaFinViaje(), reserva.getCantidadViajeros(),
                reserva.getTotalPagar(), reserva.getEstado(),
                pago.estadoPago(), pago.referenciaPago(), pago.totalPagado(), pago.saldoPendiente());
    }
}
