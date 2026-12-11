package com.pasionviajera.api.controller;

import com.pasionviajera.api.Dto.DestinoRequest;
import com.pasionviajera.api.Dto.DestinoResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import com.pasionviajera.api.Service.DestinoService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;

import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Destinos")
@RestController
@RequestMapping("/api/destinos")
public class DestinoController {
    private final DestinoService servicio;

    public DestinoController(DestinoService servicio) {
        this.servicio = servicio;
    }

    @Operation(summary = "Lista los destinos activos por nombre")
    @GetMapping
    public List<DestinoResponse> listar() {
        return servicio.listarActivos();
    }

    @SecurityRequirement(name = "bearerAuth")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public DestinoResponse crear(@Valid @RequestBody DestinoRequest datos) {
        return servicio.crear(datos);
    }

    @SecurityRequirement(name = "bearerAuth")
    @PutMapping("/{id}")
    public DestinoResponse actualizar(@PathVariable Integer id, @Valid @RequestBody DestinoRequest datos) {
        return servicio.actualizar(id, datos);
    }

    @SecurityRequirement(name = "bearerAuth")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void desactivar(@PathVariable Integer id) {
        servicio.desactivar(id);
    }

    @Operation(summary = "Obtiene la foto subida de un destino activo")
    @GetMapping(value = "/{id}/imagen", produces = MediaType.IMAGE_JPEG_VALUE)
    public ResponseEntity<byte[]> imagen(@PathVariable Integer id) {
        return ResponseEntity.of(servicio.buscarImagen(id));
    }

    @Operation(summary = "Consulta un destino activo por ID")
    @ApiResponse(responseCode = "200", description = "Destino encontrado", useReturnTypeSchema = true)
    @ApiResponse(responseCode = "404", description = "Destino inexistente o inactivo", content = @Content)
    @GetMapping("/{id}")
    public ResponseEntity<DestinoResponse> buscar(@PathVariable Integer id) {
        return ResponseEntity.of(servicio.buscarActivo(id));
    }
}
