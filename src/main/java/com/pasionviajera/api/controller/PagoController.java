package com.pasionviajera.api.controller;

import com.pasionviajera.api.Dto.PagoRequest;
import com.pasionviajera.api.Dto.PagoResponse;
import com.pasionviajera.api.Service.PagoService;
import com.pasionviajera.api.model.TipoRol;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@Tag(name = "Pagos")
@SecurityRequirement(name = "bearerAuth")
@RestController
@RequestMapping("/api/reservas/{reservaId}/pagos")
public class PagoController {
    private final PagoService servicio;

    public PagoController(PagoService servicio) {
        this.servicio = servicio;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PagoResponse registrar(@PathVariable Integer reservaId, @Valid @RequestBody PagoRequest datos) {
        return servicio.registrar(reservaId, datos);
    }

    @GetMapping
    public List<PagoResponse> listar(@PathVariable Integer reservaId, Authentication cuenta) {
        boolean esEquipo = esEquipo(cuenta);
        return servicio.listar(reservaId, cuenta.getName(), esEquipo);
    }

    private boolean esEquipo(Authentication cuenta) {
        return cuenta.getAuthorities().stream().anyMatch(permiso ->
                permiso.getAuthority().equals(TipoRol.ADMINISTRADOR.autoridad())
                        || permiso.getAuthority().equals(TipoRol.AGENTE.autoridad()));
    }
}
