package com.pasionviajera.api.controller;

import com.pasionviajera.api.Dto.LoginRequest;
import com.pasionviajera.api.Dto.RegistroRequest;
import com.pasionviajera.api.Dto.TokenResponse;
import com.pasionviajera.api.Dto.UsuarioResponse;
import com.pasionviajera.api.Service.TokenService;
import com.pasionviajera.api.Service.UsuarioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.security.Principal;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@Tag(name = "Cuentas")
@RestController
@RequestMapping("/api")
public class CuentaController {
    private final UsuarioService usuarios;
    private final AuthenticationManager autenticador;
    private final TokenService tokens;

    public CuentaController(UsuarioService usuarios, AuthenticationManager autenticador, TokenService tokens) {
        this.usuarios = usuarios;
        this.autenticador = autenticador;
        this.tokens = tokens;
    }

    @PostMapping("/registro")
    @ResponseStatus(HttpStatus.CREATED)
    public UsuarioResponse registrar(@Valid @RequestBody RegistroRequest datos) {
        return usuarios.registrar(datos);
    }

    @Operation(summary = "Inicia sesión y devuelve un JWT para usar como Bearer token")
    @PostMapping("/login")
    public TokenResponse login(@Valid @RequestBody LoginRequest datos) {
        Authentication cuenta;
        try {
            cuenta = autenticador.authenticate(
                    UsernamePasswordAuthenticationToken.unauthenticated(datos.email(), datos.contrasena()));
        } catch (AuthenticationException error) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "El correo o la contraseña no son válidos.");
        }
        return tokens.emitir(cuenta, usuarios.perfil(cuenta.getName()));
    }

    @SecurityRequirement(name = "bearerAuth")
    @GetMapping("/cuenta")
    public UsuarioResponse cuenta(Principal cuenta) {
        return usuarios.perfil(cuenta.getName());
    }
}
