package com.pasionviajera.api.controller;

import com.pasionviajera.api.Dto.DestinoResponse;
import com.pasionviajera.api.Service.DestinoService;

import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/destinos")
public class DestinoController {
    private final DestinoService servicio;

    public DestinoController(DestinoService servicio) {
        this.servicio = servicio;
    }

    @GetMapping
    public List<DestinoResponse> listar() {
        return servicio.listarActivos();
    }

    @GetMapping("/{id}")
    public ResponseEntity<DestinoResponse> buscar(@PathVariable Integer id) {
        return ResponseEntity.of(servicio.buscarActivo(id));
    }
}
