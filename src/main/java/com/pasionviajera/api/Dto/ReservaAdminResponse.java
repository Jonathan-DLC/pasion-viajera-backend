package com.pasionviajera.api.Dto;

import com.pasionviajera.api.model.Reserva;
import com.pasionviajera.api.model.Usuario;
import java.math.BigDecimal;
import java.time.LocalDate;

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
        String estado
) {
    public static ReservaAdminResponse desde(Reserva reserva) {
        Usuario cliente = reserva.getUsuario();
        String nombreCompleto = (cliente.getNombre() + " " + cliente.getApellido()).trim();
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
                reserva.getEstado()
        );
    }
}
