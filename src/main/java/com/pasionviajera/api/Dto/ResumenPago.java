package com.pasionviajera.api.Dto;

import com.pasionviajera.api.model.EstadoPago;
import com.pasionviajera.api.model.EstadoReserva;
import com.pasionviajera.api.model.Pago;
import com.pasionviajera.api.model.Reserva;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

/**
 * Estado de pago de una reserva a partir de su historial (ordenado del más reciente al más antiguo).
 * estadoPago: SIN_PAGO, EN_PROCESO, APROBADO, RECHAZADO o REEMBOLSADO.
 */
public record ResumenPago(
        String estadoPago,
        String referenciaPago,
        String metodoPago,
        BigDecimal totalPagado,
        BigDecimal saldoPendiente
) {
    public static final String SIN_PAGO = "SIN_PAGO";

    public static ResumenPago de(Reserva reserva, List<Pago> historial) {
        BigDecimal pagado = totalAprobado(historial);
        BigDecimal saldo = EstadoReserva.CANCELADA.name().equals(reserva.getEstado())
                ? BigDecimal.ZERO
                : reserva.getTotalPagar().subtract(pagado).max(BigDecimal.ZERO);

        Optional<Pago> destacado = primero(historial, EstadoPago.EN_PROCESO)
                .or(() -> primero(historial, EstadoPago.APROBADO))
                .or(() -> primero(historial, EstadoPago.REEMBOLSADO))
                .or(() -> primero(historial, EstadoPago.RECHAZADO));

        return destacado
                .map(p -> new ResumenPago(p.getEstadoPago(), p.getReferencia(), p.getMetodoPago(), pagado, saldo))
                .orElse(new ResumenPago(SIN_PAGO, null, null, pagado, saldo));
    }

    public static BigDecimal totalAprobado(List<Pago> historial) {
        return historial.stream()
                .filter(p -> p.estaEn(EstadoPago.APROBADO))
                .map(Pago::getMonto)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private static Optional<Pago> primero(List<Pago> historial, EstadoPago estado) {
        return historial.stream().filter(p -> p.estaEn(estado)).findFirst();
    }
}
