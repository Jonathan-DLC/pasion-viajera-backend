package com.pasionviajera.api.Service;

import com.pasionviajera.api.Dto.ReservaAdminResponse;
import com.pasionviajera.api.Dto.ReservaRequest;
import com.pasionviajera.api.Dto.ReservaResponse;
import com.pasionviajera.api.model.EstadoReserva;
import com.pasionviajera.api.model.PaqueteViaje;
import com.pasionviajera.api.model.Reserva;
import com.pasionviajera.api.model.Usuario;
import com.pasionviajera.api.repository.ReservaRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class ReservaService {
    private final ReservaRepository reservas;
    private final PaqueteService paquetes;
    private final UsuarioService usuarios;
    private final EstadoReserva estadoInicial;

    public ReservaService(ReservaRepository reservas, PaqueteService paquetes, UsuarioService usuarios,
                          @Value("${viajera.reservas.estado-inicial}") EstadoReserva estadoInicial) {
        this.reservas = reservas;
        this.paquetes = paquetes;
        this.usuarios = usuarios;
        this.estadoInicial = estadoInicial;
    }

    @Transactional
    public ReservaResponse crear(String email, ReservaRequest datos) {
        Usuario usuario = usuarios.usuarioPorEmail(email);
        // La misma fila queda bloqueada hasta guardar la reserva y descontar los cupos.
        PaqueteViaje paquete = paquetes.buscarParaActualizar(datos.paqueteId());
        if (!Boolean.TRUE.equals(paquete.getDestino().getActivo())) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Paquete no disponible.");
        }
        int cantidad = datos.cantidadViajeros();
        if (paquete.getCuposDisponibles() < cantidad) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El paquete no tiene cupos suficientes.");
        }
        BigDecimal total = paquete.getPrecioPorPersona().multiply(BigDecimal.valueOf(cantidad));
        if (total.precision() - total.scale() > 10) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El total de la reserva supera el límite permitido.");
        }
        LocalDate inicio = datos.fechaInicioViaje();
        int duracion = paquete.getDuracionDias();
        if (ChronoUnit.DAYS.between(inicio, LocalDate.of(9999, 12, 31)) < duracion) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La fecha de regreso supera el rango permitido.");
        }
        Reserva reserva = new Reserva(usuario, paquete, inicio, inicio.plusDays(duracion),
                cantidad, total, estadoInicial);
        paquete.descontarCupos(cantidad);
        return ReservaResponse.desde(reservas.save(reserva));
    }

    @Transactional(readOnly = true)
    public List<ReservaResponse> listar(String email) {
        Integer usuarioId = usuarios.usuarioPorEmail(email).getId();
        return reservas.findByUsuarioIdOrderByIdDesc(usuarioId).stream().map(ReservaResponse::desde).toList();
    }

    @Transactional(readOnly = true)
    public List<ReservaAdminResponse> listarTodas() {
        return reservas.findAllByOrderByIdDesc().stream().map(ReservaAdminResponse::desde).toList();
    }

    @Transactional(readOnly = true)
    public ReservaResponse buscar(String email, Integer id) {
        return ReservaResponse.desde(encontrarPropia(email, id));
    }

    @Transactional
    public ReservaResponse confirmar(Integer id) {
        Reserva reserva = reservas.buscarParaActualizar(id).orElseThrow(this::reservaNoEncontrada);
        if (EstadoReserva.CANCELADA.name().equals(reserva.getEstado())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "No se puede confirmar una reserva cancelada.");
        }
        if (EstadoReserva.CONFIRMADA.name().equals(reserva.getEstado())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "La reserva ya está confirmada.");
        }
        reserva.confirmar();
        return ReservaResponse.desde(reserva);
    }

    @Transactional
    public ReservaResponse cancelar(Integer id, String email, boolean esEquipo) {
        Reserva reserva = esEquipo
                ? reservas.buscarParaActualizar(id).orElseThrow(this::reservaNoEncontrada)
                : reservas.buscarPropiaParaActualizar(id, usuarios.usuarioPorEmail(email).getId())
                        .orElseThrow(this::reservaNoEncontrada);

        if (EstadoReserva.CANCELADA.name().equals(reserva.getEstado())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "La reserva ya está cancelada.");
        }

        // Bloquea el paquete para devolver los cupos de forma segura.
        PaqueteViaje paquete = paquetes.buscarParaActualizar(reserva.getPaquete().getId());
        paquete.devolverCupos(reserva.getCantidadViajeros());
        reserva.cancelar();
        return ReservaResponse.desde(reserva);
    }

    Reserva encontrar(Integer id) {
        return reservas.findById(id).orElseThrow(this::reservaNoEncontrada);
    }

    Reserva encontrarPropia(String email, Integer id) {
        Integer usuarioId = usuarios.usuarioPorEmail(email).getId();
        return reservas.findByIdAndUsuarioId(id, usuarioId).orElseThrow(this::reservaNoEncontrada);
    }

    private ResponseStatusException reservaNoEncontrada() {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, "Reserva inexistente.");
    }
}
