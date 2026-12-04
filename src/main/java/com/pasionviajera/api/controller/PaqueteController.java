package com.pasionviajera.api.controller;

import com.pasionviajera.api.Dto.PaqueteRequest;
import com.pasionviajera.api.Dto.PaqueteResponse;
import com.pasionviajera.api.Service.PaqueteService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@Tag(name = "Paquetes")
@RestController
@RequestMapping("/api/paquetes")
public class PaqueteController {
    private final PaqueteService servicio;

    public PaqueteController(PaqueteService servicio) {
        this.servicio = servicio;
    }

    @Operation(summary = "Lista los paquetes de destinos activos")
    @GetMapping
    public List<PaqueteResponse> listar() {
        return servicio.listar();
    }

    @GetMapping("/{id}")
    public PaqueteResponse buscar(@PathVariable Integer id) {
        return servicio.buscar(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PaqueteResponse crear(@Valid @RequestBody PaqueteRequest datos) {
        return servicio.crear(datos);
    }

    @PutMapping("/{id}")
    public PaqueteResponse actualizar(@PathVariable Integer id, @Valid @RequestBody PaqueteRequest datos) {
        return servicio.actualizar(id, datos);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Integer id) {
        servicio.eliminar(id);
    }
}
