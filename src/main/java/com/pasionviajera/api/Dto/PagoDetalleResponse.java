package com.pasionviajera.api.Dto;

import com.pasionviajera.api.model.Destino;
import com.pasionviajera.api.model.Pago;
import com.pasionviajera.api.model.PaqueteViaje;
import com.pasionviajera.api.model.Reserva;
import com.pasionviajera.api.model.Usuario;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/** Sesión o resultado de un pago en línea, con los datos de la reserva para el checkout y el comprobante. */
public record PagoDetalleResponse(
        Integer id,
        String referencia,
        String estadoPago,
        String detalleEstado,
        BigDecimal monto,
        String moneda,
        String metodoPago,
        String franquicia,
        String ultimosDigitos,
        String codigoAutorizacion,
        String proveedor,
        LocalDateTime fechaCreacion,
        LocalDateTime fechaActualizacion,
        Integer reservaId,
        String estadoReserva,
        String paqueteTitulo,
        String destino,
        String imagenUrl,
        LocalDate fechaInicioViaje,
        LocalDate fechaFinViaje,
        Integer cantidadViajeros,
        BigDecimal totalReserva,
        BigDecimal saldoPendiente,
        String clienteNombre,
        String clienteEmail
) {
    public static PagoDetalleResponse desde(Pago pago, ResumenPago resumen) {
        Reserva reserva = pago.getReserva();
        PaqueteViaje paquete = reserva.getPaquete();
        Destino destino = paquete.getDestino();
        Usuario cliente = reserva.getUsuario();
        return new PagoDetalleResponse(
                pago.getId(), pago.getReferencia(), pago.getEstadoPago(), pago.getDetalleEstado(), pago.getMonto(), "COP",
                pago.getMetodoPago(), pago.getFranquicia(), pago.getUltimosDigitos(), pago.getCodigoAutorizacion(),
                pago.getProveedor(), pago.getFechaPago(), pago.getFechaActualizacion(),
                reserva.getId(), reserva.getEstado(), paquete.getTitulo(), destino.getNombre(), destino.getImagenUrl(),
                reserva.getFechaInicioViaje(), reserva.getFechaFinViaje(), reserva.getCantidadViajeros(),
                reserva.getTotalPagar(), resumen.saldoPendiente(),
                (cliente.getNombre() + " " + cliente.getApellido()).trim(), cliente.getEmail());
    }
}
