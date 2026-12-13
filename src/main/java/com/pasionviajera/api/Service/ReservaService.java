package com.pasionviajera.api.Service;

import com.pasionviajera.api.Dto.ReservaAdminResponse;
import com.pasionviajera.api.Dto.ReservaRequest;
import com.pasionviajera.api.Dto.ReservaResponse;
import com.pasionviajera.api.model.EstadoPago;
import com.pasionviajera.api.model.EstadoReserva;
import com.pasionviajera.api.model.Pago;
import com.pasionviajera.api.model.PaqueteViaje;
import com.pasionviajera.api.model.Reserva;
import com.pasionviajera.api.model.Usuario;
import com.pasionviajera.api.repository.PagoRepository;
import com.pasionviajera.api.repository.ReservaRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class ReservaService {
    private final ReservaRepository reservas;
    private final PagoRepository pagos;
    private final PaqueteService paquetes;
    private final UsuarioService usuarios;
    private final EstadoReserva estadoInicial;

    public ReservaService(ReservaRepository reservas, PagoRepository pagos, PaqueteService paquetes,
                          UsuarioService usuarios,
                          @Value("${viajera.reservas.estado-inicial}") EstadoReserva estadoInicial) {
        this.reservas = reservas;
        this.pagos = pagos;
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
        List<Reserva> lista = reservas.findByUsuarioIdOrderByIdDesc(usuarioId);
        Map<Integer, List<Pago>> historial = pagosPorReserva(lista);
        return lista.stream()
                .map(r -> ReservaResponse.desde(r, historial.getOrDefault(r.getId(), List.of())))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ReservaAdminResponse> listarTodas() {
        List<Reserva> lista = reservas.findAllByOrderByIdDesc();
        Map<Integer, List<Pago>> historial = pagosPorReserva(lista);
        return lista.stream()
                .map(r -> ReservaAdminResponse.desde(r, historial.getOrDefault(r.getId(), List.of())))
                .toList();
    }

    @Transactional(readOnly = true)
    public ReservaResponse buscar(String email, Integer id) {
        Reserva reserva = encontrarPropia(email, id);
        return ReservaResponse.desde(reserva, pagos.findByReservaIdOrderByIdDesc(reserva.getId()));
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
        return ReservaResponse.desde(reserva, pagos.findByReservaIdOrderByIdDesc(id));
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

        // La reserva ya está bloqueada, así que ningún pago puede cambiar mientras se cancela.
        List<Pago> historial = pagos.findByReservaIdOrderByIdDesc(reserva.getId());
        if (historial.stream().anyMatch(p -> p.estaEn(EstadoPago.EN_PROCESO))) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Hay un pago en verificación para esta reserva. Espera el resultado antes de cancelarla.");
        }

        // Bloquea el paquete para devolver los cupos de forma segura.
        PaqueteViaje paquete = paquetes.buscarParaActualizar(reserva.getPaquete().getId());
        paquete.devolverCupos(reserva.getCantidadViajeros());
        reserva.cancelar();

        for (Pago pago : historial) {
            if (pago.estaEn(EstadoPago.APROBADO)) {
                pago.cambiarEstado(EstadoPago.REEMBOLSADO, "Reembolso simulado por la cancelación de la reserva.");
            } else if (pago.estaEn(EstadoPago.PENDIENTE)) {
                pago.cambiarEstado(EstadoPago.EXPIRADO, "Sesión cerrada porque la reserva se canceló.");
            }
        }
        return ReservaResponse.desde(reserva, historial);
    }

    Reserva encontrar(Integer id) {
        return reservas.findById(id).orElseThrow(this::reservaNoEncontrada);
    }

    Reserva encontrarPropia(String email, Integer id) {
        Integer usuarioId = usuarios.usuarioPorEmail(email).getId();
        return reservas.findByIdAndUsuarioId(id, usuarioId).orElseThrow(this::reservaNoEncontrada);
    }

    private Map<Integer, List<Pago>> pagosPorReserva(List<Reserva> lista) {
        if (lista.isEmpty()) {
            return Map.of();
        }
        List<Integer> ids = lista.stream().map(Reserva::getId).toList();
        // La consulta ya viene ordenada del pago más reciente al más antiguo; groupingBy conserva ese orden.
        return pagos.findByReservaIdInOrderByIdDesc(ids).stream()
                .collect(Collectors.groupingBy(p -> p.getReserva().getId()));
    }

    private ResponseStatusException reservaNoEncontrada() {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, "Reserva inexistente.");
    }
}
