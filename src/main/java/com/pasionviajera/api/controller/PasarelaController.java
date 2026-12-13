package com.pasionviajera.api.controller;

import com.pasionviajera.api.Dto.PagoDetalleResponse;
import com.pasionviajera.api.Dto.ProcesarPagoRequest;
import com.pasionviajera.api.Service.PagoService;
import com.pasionviajera.api.model.TipoRol;
import com.pasionviajera.api.pasarela.BancoPse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.security.Principal;
import java.util.List;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@Tag(name = "Pasarela de pagos (simulada)")
@SecurityRequirement(name = "bearerAuth")
@RestController
public class PasarelaController {
    private final PagoService servicio;

    public PasarelaController(PagoService servicio) {
        this.servicio = servicio;
    }

    @Operation(summary = "Abre la sesión de pago por el saldo pendiente de una reserva propia")
    @PostMapping("/api/reservas/{reservaId}/checkout")
    public PagoDetalleResponse iniciarCheckout(@PathVariable Integer reservaId, Principal cuenta) {
        return servicio.iniciarCheckout(reservaId, cuenta.getName());
    }

    @Operation(summary = "Bancos disponibles para pagar con PSE (simulado)")
    @GetMapping("/api/pagos/bancos-pse")
    public List<BancoPse> bancosPse() {
        return servicio.bancosPse();
    }

    @Operation(summary = "Consulta una sesión o el resultado de un pago por su referencia")
    @GetMapping("/api/pagos/{referencia}")
    public PagoDetalleResponse consultar(@PathVariable String referencia, Authentication cuenta) {
        return servicio.consultar(referencia, cuenta.getName(), esEquipo(cuenta));
    }

    @Operation(summary = "Envía los datos de pago a la pasarela simulada")
    @PostMapping("/api/pagos/{referencia}/procesar")
    public PagoDetalleResponse procesar(@PathVariable String referencia, Principal cuenta,
                                        @Valid @RequestBody ProcesarPagoRequest datos) {
        return servicio.procesar(referencia, cuenta.getName(), datos);
    }

    private static boolean esEquipo(Authentication cuenta) {
        return cuenta.getAuthorities().stream().anyMatch(permiso ->
                permiso.getAuthority().equals(TipoRol.ADMINISTRADOR.autoridad())
                        || permiso.getAuthority().equals(TipoRol.AGENTE.autoridad()));
    }
}
