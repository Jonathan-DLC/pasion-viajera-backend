package com.pasionviajera.api.Service;

import com.pasionviajera.api.Dto.PagoDetalleResponse;
import com.pasionviajera.api.Dto.PagoRequest;
import com.pasionviajera.api.Dto.PagoResponse;
import com.pasionviajera.api.Dto.ProcesarPagoRequest;
import com.pasionviajera.api.Dto.ResumenPago;
import com.pasionviajera.api.model.EstadoPago;
import com.pasionviajera.api.model.EstadoReserva;
import com.pasionviajera.api.model.Pago;
import com.pasionviajera.api.model.Reserva;
import com.pasionviajera.api.pasarela.BancoPse;
import com.pasionviajera.api.pasarela.PasarelaPago;
import com.pasionviajera.api.pasarela.ResultadoPasarela;
import com.pasionviajera.api.repository.PagoRepository;
import com.pasionviajera.api.repository.ReservaRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import java.math.BigDecimal;
import java.security.SecureRandom;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class PagoService {
    private static final Logger log = LoggerFactory.getLogger(PagoService.class);
    private static final String ALFABETO_REFERENCIA = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";

    private final PagoRepository pagos;
    private final ReservaRepository reservasRepo;
    private final ReservaService reservas;
    private final UsuarioService usuarios;
    private final PasarelaPago pasarela;
    private final EstadoPago estadoManual;
    private final long minutosSesion;
    private final Clock reloj;
    private final EntityManager entityManager;
    private final SecureRandom azar = new SecureRandom();

    public PagoService(PagoRepository pagos, ReservaRepository reservasRepo, ReservaService reservas,
                       UsuarioService usuarios, PasarelaPago pasarela,
                       @Value("${viajera.pagos.estado-inicial}") EstadoPago estadoManual,
                       @Value("${viajera.pagos.minutos-sesion:30}") long minutosSesion,
                       Clock reloj, EntityManager entityManager) {
        this.entityManager = entityManager;
        this.pagos = pagos;
        this.reservasRepo = reservasRepo;
        this.reservas = reservas;
        this.usuarios = usuarios;
        this.pasarela = pasarela;
        this.estadoManual = estadoManual;
        this.minutosSesion = minutosSesion;
        this.reloj = reloj;
    }

    // ---------- Pasarela en línea (cliente) ----------

    /** Abre (o reutiliza) la sesión de pago por el saldo pendiente de una reserva propia. */
    @Transactional
    public PagoDetalleResponse iniciarCheckout(Integer reservaId, String email) {
        Integer usuarioId = usuarios.usuarioPorEmail(email).getId();
        Reserva reserva = reservasRepo.buscarPropiaParaActualizar(reservaId, usuarioId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Reserva inexistente."));
        validarReservaPagable(reserva);

        List<Pago> historial = pagos.findByReservaIdOrderByIdDesc(reservaId);
        if (historial.stream().anyMatch(p -> p.estaEn(EstadoPago.EN_PROCESO))) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Ya hay un pago en verificación para esta reserva. Espera el resultado.");
        }
        BigDecimal saldo = saldoPendiente(reserva, historial);
        if (saldo.signum() <= 0) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Esta reserva ya está pagada.");
        }

        LocalDateTime limite = LocalDateTime.now(reloj).minusMinutes(minutosSesion);
        Pago sesion = null;
        for (Pago pendiente : historial) {
            if (!pendiente.estaEn(EstadoPago.PENDIENTE) || !pasarela.proveedor().equals(pendiente.getProveedor())) {
                continue;
            }
            boolean vigente = pendiente.getFechaPago().isAfter(limite) && pendiente.getMonto().compareTo(saldo) == 0;
            if (sesion == null && vigente) {
                sesion = pendiente;
            } else {
                pendiente.cambiarEstado(EstadoPago.EXPIRADO, "Sesión reemplazada por un nuevo intento de pago.");
            }
        }
        if (sesion == null) {
            sesion = pagos.save(Pago.sesionEnLinea(reserva, saldo, nuevaReferencia(reservaId), pasarela.proveedor()));
            historial = pagos.findByReservaIdOrderByIdDesc(reservaId);
        }
        return PagoDetalleResponse.desde(sesion, ResumenPago.de(reserva, historial));
    }

    /** Envía los datos del checkout a la pasarela y aplica el resultado a la reserva. */
    @Transactional
    public PagoDetalleResponse procesar(String referencia, String email, ProcesarPagoRequest datos) {
        Integer reservaId = pagos.reservaIdDeReferencia(referencia).orElseThrow(this::pagoNoEncontrado);
        Integer usuarioId = usuarios.usuarioPorEmail(email).getId();
        // Primero la reserva y luego el pago: el mismo orden de bloqueo que al cancelar y al verificar.
        // Ninguno estaba cargado antes, así que los dos se leen frescos con su bloqueo.
        Reserva reserva = reservasRepo.buscarPropiaParaActualizar(reservaId, usuarioId)
                .orElseThrow(this::pagoNoEncontrado);
        Pago pago = pagos.buscarParaActualizar(referencia).orElseThrow(this::pagoNoEncontrado);

        if (!pasarela.proveedor().equals(pago.getProveedor())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Este pago no se procesa en línea.");
        }
        if (!pago.estaEn(EstadoPago.PENDIENTE)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, mensajeSesionCerrada(pago));
        }
        if (!pago.getFechaPago().isAfter(LocalDateTime.now(reloj).minusMinutes(minutosSesion))) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "La sesión de pago venció. Vuelve a Mis reservas para intentarlo de nuevo.");
        }
        validarReservaPagable(reserva);

        List<Pago> historial = pagos.findByReservaIdOrderByIdDesc(reserva.getId());
        if (historial.stream().anyMatch(p -> p.estaEn(EstadoPago.EN_PROCESO))) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Ya hay un pago en verificación para esta reserva. Espera el resultado.");
        }
        if (pago.getMonto().compareTo(saldoPendiente(reserva, historial)) > 0) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "El saldo de la reserva cambió. Vuelve a Mis reservas para iniciar un nuevo pago.");
        }

        ResultadoPasarela resultado = pasarela.cobrar(datos, pago.getMonto());
        pago.registrarResultado(datos.metodo(), resultado.estado(), resultado.detalle(), resultado.franquicia(),
                resultado.ultimosDigitos(), resultado.codigoAutorizacion());
        log.info("Pago {} de la reserva {}: {}", referencia, reserva.getId(), resultado.estado());
        if (pago.estaEn(EstadoPago.APROBADO)) {
            confirmarSiEstaPagada(reserva, historial);
        }
        return PagoDetalleResponse.desde(pago, ResumenPago.de(reserva, historial));
    }

    /** Consulta un pago; si estaba en verificación, pregunta de nuevo a la pasarela. */
    @Transactional
    public PagoDetalleResponse consultar(String referencia, String email, boolean esEquipo) {
        Pago pago = pagos.findByReferencia(referencia).orElseThrow(this::pagoNoEncontrado);
        if (!esEquipo && !pago.getReserva().getUsuario().getEmail().equalsIgnoreCase(email.strip())) {
            throw pagoNoEncontrado();
        }
        if (pago.estaEn(EstadoPago.EN_PROCESO)) {
            resolverEnProceso(pago);
        }
        Reserva reserva = pago.getReserva();
        return PagoDetalleResponse.desde(pago, ResumenPago.de(reserva, pagos.findByReservaIdOrderByIdDesc(reserva.getId())));
    }

    public List<BancoPse> bancosPse() {
        return pasarela.bancosPse();
    }

    /** Tarea periódica: resuelve pagos en verificación y vence sesiones abandonadas. */
    @Transactional
    public void revisarPagosPendientes() {
        for (Pago pago : pagos.findByEstadoPago(EstadoPago.EN_PROCESO.name())) {
            resolverEnProceso(pago);
        }
        LocalDateTime limite = LocalDateTime.now(reloj).minusMinutes(minutosSesion);
        for (Pago sesion : pagos.findByEstadoPagoAndProveedorAndFechaPagoBefore(
                EstadoPago.PENDIENTE.name(), pasarela.proveedor(), limite)) {
            sesion.cambiarEstado(EstadoPago.EXPIRADO, "La sesión de pago venció sin completarse.");
        }
    }

    private void resolverEnProceso(Pago pago) {
        // Las entidades ya estaban cargadas: refresh con bloqueo relee su estado actual en la base de datos.
        Reserva reserva = pago.getReserva();
        entityManager.refresh(reserva, LockModeType.PESSIMISTIC_WRITE);
        entityManager.refresh(pago, LockModeType.PESSIMISTIC_WRITE);
        if (!pago.estaEn(EstadoPago.EN_PROCESO)) {
            return;
        }
        Integer reservaId = reserva.getId();
        String referencia = pago.getReferencia();
        pasarela.verificar(pago).ifPresent(resultado -> {
            if (resultado.estado() == EstadoPago.APROBADO) {
                pago.aprobarVerificacion(resultado.codigoAutorizacion(), resultado.detalle());
                confirmarSiEstaPagada(reserva, pagos.findByReservaIdOrderByIdDesc(reservaId));
            } else {
                pago.cambiarEstado(resultado.estado(), resultado.detalle());
            }
            log.info("Pago {} verificado: {}", referencia, resultado.estado());
        });
    }

    // ---------- Registro manual (equipo) ----------

    @Transactional
    public PagoResponse registrar(Integer reservaId, PagoRequest datos) {
        Reserva reserva = reservasRepo.buscarParaActualizar(reservaId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Reserva inexistente."));
        validarReservaPagable(reserva);
        List<Pago> historial = pagos.findByReservaIdOrderByIdDesc(reservaId);
        BigDecimal saldo = saldoPendiente(reserva, historial);
        if (datos.monto().compareTo(saldo) > 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "El monto supera el saldo pendiente de la reserva (" + saldo.toPlainString() + ").");
        }
        Pago pago = pagos.save(new Pago(reserva, datos.monto(), datos.metodoPago().strip(), estadoManual,
                nuevaReferencia(reservaId)));
        if (pago.estaEn(EstadoPago.APROBADO)) {
            confirmarSiEstaPagada(reserva, pagos.findByReservaIdOrderByIdDesc(reservaId));
        }
        return PagoResponse.desde(pago);
    }

    @Transactional(readOnly = true)
    public List<PagoResponse> listar(Integer reservaId, String email, boolean esEquipo) {
        Reserva reserva = esEquipo ? reservas.encontrar(reservaId) : reservas.encontrarPropia(email, reservaId);
        return pagos.findByReservaIdOrderByIdDesc(reserva.getId()).stream().map(PagoResponse::desde).toList();
    }

    // ---------- Reglas comunes ----------

    private void validarReservaPagable(Reserva reserva) {
        if (EstadoReserva.CANCELADA.name().equals(reserva.getEstado())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "No se puede pagar una reserva cancelada.");
        }
    }

    private static BigDecimal saldoPendiente(Reserva reserva, List<Pago> historial) {
        return reserva.getTotalPagar().subtract(ResumenPago.totalAprobado(historial));
    }

    private static void confirmarSiEstaPagada(Reserva reserva, List<Pago> historial) {
        if (EstadoReserva.PENDIENTE.name().equals(reserva.getEstado()) && saldoPendiente(reserva, historial).signum() <= 0) {
            reserva.confirmar();
        }
    }

    private static String mensajeSesionCerrada(Pago pago) {
        return switch (EstadoPago.valueOf(pago.getEstadoPago())) {
            case APROBADO -> "Este pago ya fue aprobado.";
            case EN_PROCESO -> "Este pago ya se está verificando.";
            case RECHAZADO -> "Este intento fue rechazado. Inicia un nuevo intento de pago.";
            case REEMBOLSADO -> "Este pago fue reembolsado.";
            default -> "La sesión de pago venció. Vuelve a Mis reservas para intentarlo de nuevo.";
        };
    }

    private String nuevaReferencia(Integer reservaId) {
        StringBuilder sufijo = new StringBuilder(8);
        for (int i = 0; i < 8; i++) {
            sufijo.append(ALFABETO_REFERENCIA.charAt(azar.nextInt(ALFABETO_REFERENCIA.length())));
        }
        return "PV-" + reservaId + "-" + sufijo;
    }

    private ResponseStatusException pagoNoEncontrado() {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, "Pago inexistente.");
    }
}
