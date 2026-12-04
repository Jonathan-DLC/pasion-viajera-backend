package com.pasionviajera.api.Service;

import com.pasionviajera.api.Dto.PagoRequest;
import com.pasionviajera.api.Dto.PagoResponse;
import com.pasionviajera.api.model.EstadoPago;
import com.pasionviajera.api.model.Pago;
import com.pasionviajera.api.model.Reserva;
import com.pasionviajera.api.repository.PagoRepository;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class PagoService {
    private final PagoRepository pagos;
    private final ReservaService reservas;
    private final EstadoPago estadoInicial;

    public PagoService(PagoRepository pagos, ReservaService reservas,
                       @Value("${viajera.pagos.estado-inicial}") EstadoPago estadoInicial) {
        this.pagos = pagos;
        this.reservas = reservas;
        this.estadoInicial = estadoInicial;
    }

    @Transactional
    public PagoResponse registrar(Integer reservaId, PagoRequest datos) {
        Reserva reserva = reservas.encontrar(reservaId);
        if (datos.monto().compareTo(reserva.getTotalPagar()) > 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El monto supera el total de la reserva.");
        }
        Pago pago = new Pago(reserva, datos.monto(), datos.metodoPago().strip(), estadoInicial);
        return PagoResponse.desde(pagos.save(pago));
    }

    @Transactional(readOnly = true)
    public List<PagoResponse> listar(Integer reservaId, String email, boolean esEquipo) {
        Reserva reserva = esEquipo ? reservas.encontrar(reservaId) : reservas.encontrarPropia(email, reservaId);
        return pagos.findByReservaIdOrderByIdDesc(reserva.getId()).stream().map(PagoResponse::desde).toList();
    }
}
