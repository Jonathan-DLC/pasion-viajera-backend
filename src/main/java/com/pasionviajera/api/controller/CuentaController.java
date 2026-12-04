package com.pasionviajera.api.controller;

import com.pasionviajera.api.Dto.LoginRequest;
import com.pasionviajera.api.Dto.RegistroRequest;
import com.pasionviajera.api.Dto.UsuarioResponse;
import com.pasionviajera.api.Service.UsuarioService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import java.security.Principal;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.security.web.csrf.HttpSessionCsrfTokenRepository;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@Tag(name = "Cuentas")
@RestController
@RequestMapping("/api")
public class CuentaController {
    private final UsuarioService usuarios;
    private final AuthenticationManager autenticador;
    private final HttpSessionSecurityContextRepository sesiones;
    private final HttpSessionCsrfTokenRepository tokensCsrf;

    public CuentaController(UsuarioService usuarios, AuthenticationManager autenticador,
                            HttpSessionSecurityContextRepository sesiones, HttpSessionCsrfTokenRepository tokensCsrf) {
        this.usuarios = usuarios;
        this.autenticador = autenticador;
        this.sesiones = sesiones;
        this.tokensCsrf = tokensCsrf;
    }

    @GetMapping("/csrf")
    public CsrfToken csrf(CsrfToken token) {
        return token;
    }

    @PostMapping("/registro")
    @ResponseStatus(HttpStatus.CREATED)
    public UsuarioResponse registrar(@Valid @RequestBody RegistroRequest datos) {
        return usuarios.registrar(datos);
    }

    @PostMapping("/login")
    public UsuarioResponse login(@Valid @RequestBody LoginRequest datos, HttpServletRequest request,
                                 HttpServletResponse response) {
        Authentication cuenta;
        try {
            cuenta = autenticador.authenticate(
                    UsernamePasswordAuthenticationToken.unauthenticated(datos.email(), datos.contrasena()));
        } catch (AuthenticationException error) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "El correo o la contraseña no son válidos.");
        }
        // La sesión anónima del token CSRF cambia de identificador cuando el viajero entra.
        if (request.getSession(false) != null) {
            request.changeSessionId();
        }
        tokensCsrf.saveToken(null, request, response);
        SecurityContext contexto = SecurityContextHolder.createEmptyContext();
        contexto.setAuthentication(cuenta);
        sesiones.saveContext(contexto, request, response);
        return usuarios.perfil(cuenta.getName());
    }

    @GetMapping("/cuenta")
    public UsuarioResponse cuenta(Principal cuenta) {
        return usuarios.perfil(cuenta.getName());
    }
}
