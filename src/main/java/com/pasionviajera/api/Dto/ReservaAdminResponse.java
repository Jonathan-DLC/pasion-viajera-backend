package com.pasionviajera.api.Dto;

import com.pasionviajera.api.model.Pago;
import com.pasionviajera.api.model.Reserva;
import com.pasionviajera.api.model.Usuario;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record ReservaAdminResponse(
        Integer id,
        Integer paqueteId,
        String tituloPaquete,
        String clienteNombre,
        String clienteEmail,
        LocalDate fechaInicioViaje,
        LocalDate fechaFinViaje,
        Integer cantidadViajeros,
        BigDecimal totalPagar,
        String estado,
        String estadoPago,
        String referenciaPago,
        String metodoPago,
        BigDecimal totalPagado,
        BigDecimal saldoPendiente
) {
    public static ReservaAdminResponse desde(Reserva reserva, List<Pago> pagos) {
        Usuario cliente = reserva.getUsuario();
        String nombreCompleto = (cliente.getNombre() + " " + cliente.getApellido()).trim();
        ResumenPago pago = ResumenPago.de(reserva, pagos);
        return new ReservaAdminResponse(
                reserva.getId(),
                reserva.getPaquete().getId(),
                reserva.getPaquete().getTitulo(),
                nombreCompleto,
                cliente.getEmail(),
                reserva.getFechaInicioViaje(),
                reserva.getFechaFinViaje(),
                reserva.getCantidadViajeros(),
                reserva.getTotalPagar(),
                reserva.getEstado(),
                pago.estadoPago(),
                pago.referenciaPago(),
                pago.metodoPago(),
                pago.totalPagado(),
                pago.saldoPendiente()
        );
    }
}
