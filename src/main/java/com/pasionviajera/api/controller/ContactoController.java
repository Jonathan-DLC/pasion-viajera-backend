package com.pasionviajera.api.controller;

import com.pasionviajera.api.Dto.ContactoRequest;
import com.pasionviajera.api.Dto.ContactoResponse;
import com.pasionviajera.api.Service.ContactoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.security.Principal;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@Tag(name = "Contacto")
@RestController
@RequestMapping("/api/contacto")
public class ContactoController {
    private final ContactoService servicio;

    public ContactoController(ContactoService servicio) {
        this.servicio = servicio;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ContactoResponse crear(Principal cuenta, @Valid @RequestBody ContactoRequest datos) {
        return servicio.guardar(cuenta == null ? null : cuenta.getName(), datos);
    }

    @SecurityRequirement(name = "bearerAuth")
    @GetMapping
    public List<ContactoResponse> listar() {
        return servicio.listar();
    }

    @Operation(summary = "Elimina un mensaje de contacto (solo Administrador)")
    @SecurityRequirement(name = "bearerAuth")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Integer id) {
        servicio.eliminar(id);
    }
}
