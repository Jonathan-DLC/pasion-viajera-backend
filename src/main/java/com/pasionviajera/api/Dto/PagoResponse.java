package com.pasionviajera.api.Dto;

import com.pasionviajera.api.model.Pago;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public record PagoResponse(
        Integer id, Integer reservaId, BigDecimal monto, String metodoPago, String estadoPago, LocalDateTime fechaPago
) {
    public static PagoResponse desde(Pago pago) {
        return new PagoResponse(pago.getId(), pago.getReserva().getId(), pago.getMonto(),
                pago.getMetodoPago(), pago.getEstadoPago(), pago.getFechaPago());
    }
}
