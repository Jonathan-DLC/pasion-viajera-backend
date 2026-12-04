package com.pasionviajera.api.controller;

import com.pasionviajera.api.Dto.ReservaRequest;
import com.pasionviajera.api.Dto.ReservaResponse;
import com.pasionviajera.api.Service.ReservaService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.security.Principal;
import java.util.List;
import org.springframework.http.HttpStatus;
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

    @GetMapping("/{id}")
    public ReservaResponse buscar(Principal cuenta, @PathVariable Integer id) {
        return servicio.buscar(cuenta.getName(), id);
    }
}
