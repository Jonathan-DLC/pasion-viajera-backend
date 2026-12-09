package com.pasionviajera.api.controller;

import com.pasionviajera.api.Dto.ReservaAdminResponse;
import com.pasionviajera.api.Dto.ReservaRequest;
import com.pasionviajera.api.Dto.ReservaResponse;
import com.pasionviajera.api.Service.ReservaService;
import com.pasionviajera.api.model.TipoRol;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.security.Principal;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@Tag(name = "Reservas")
@SecurityRequirement(name = "bearerAuth")
@RestController
@RequestMapping("/api/reservas")
public class ReservaController {
    private final ReservaService servicio;

    public ReservaController(ReservaService servicio) {
        this.servicio = servicio;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ReservaResponse crear(Principal cuenta, @Valid @RequestBody ReservaRequest datos) {
        return servicio.crear(cuenta.getName(), datos);
    }

    @GetMapping
    public List<ReservaResponse> listar(Principal cuenta) {
        return servicio.listar(cuenta.getName());
    }

    @Operation(summary = "Lista todas las reservas de clientes (solo Administrador o Agente)")
    @GetMapping("/todas")
    public List<ReservaAdminResponse> listarTodas() {
        return servicio.listarTodas();
    }

    @GetMapping("/{id}")
    public ReservaResponse buscar(Principal cuenta, @PathVariable Integer id) {
        return servicio.buscar(cuenta.getName(), id);
    }

    @Operation(summary = "Confirma una reserva pendiente (solo Administrador o Agente)")
    @PatchMapping("/{id}/confirmar")
    public ReservaResponse confirmar(@PathVariable Integer id) {
        return servicio.confirmar(id);
    }

    @Operation(summary = "Cancela una reserva y devuelve los cupos al paquete")
    @PatchMapping("/{id}/cancelar")
    public ReservaResponse cancelar(@PathVariable Integer id, Authentication cuenta) {
        boolean esEquipo = cuenta.getAuthorities().stream().anyMatch(permiso ->
                permiso.getAuthority().equals(TipoRol.ADMINISTRADOR.autoridad())
                        || permiso.getAuthority().equals(TipoRol.AGENTE.autoridad()));
        return servicio.cancelar(id, cuenta.getName(), esEquipo);
    }
}
