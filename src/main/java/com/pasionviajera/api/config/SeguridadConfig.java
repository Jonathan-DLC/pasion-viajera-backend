package com.pasionviajera.api.config;

import com.pasionviajera.api.Service.UsuarioService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.authentication.logout.HttpStatusReturningLogoutSuccessHandler;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.csrf.HttpSessionCsrfTokenRepository;

import static org.springframework.http.HttpStatus.NO_CONTENT;
import static org.springframework.http.HttpStatus.UNAUTHORIZED;

@Configuration
public class SeguridadConfig {
    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    AuthenticationManager authenticationManager(UsuarioService usuarios, PasswordEncoder encoder) {
        DaoAuthenticationProvider proveedor = new DaoAuthenticationProvider(usuarios);
        proveedor.setPasswordEncoder(encoder);
        return new ProviderManager(proveedor);
    }

    @Bean
    HttpSessionSecurityContextRepository sesiones() {
        return new HttpSessionSecurityContextRepository();
    }

    @Bean
    HttpSessionCsrfTokenRepository tokensCsrf() {
        return new HttpSessionCsrfTokenRepository();
    }

    @Bean
    SecurityFilterChain seguridad(HttpSecurity http, HttpSessionSecurityContextRepository sesiones,
                                  HttpSessionCsrfTokenRepository tokensCsrf) throws Exception {
        return http
                .cors(Customizer.withDefaults())
                .csrf(csrf -> csrf.csrfTokenRepository(tokensCsrf))
                .securityContext(contexto -> contexto.securityContextRepository(sesiones))
                .exceptionHandling(errores -> errores.authenticationEntryPoint(new HttpStatusEntryPoint(UNAUTHORIZED)))
                .authorizeHttpRequests(reglas -> reglas
                        .requestMatchers("/error", "/swagger-ui.html", "/swagger-ui/**", "/v3/api-docs/**").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/csrf", "/api/destinos/**", "/api/paquetes/**").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/registro", "/api/login", "/api/contacto").permitAll()
                        .requestMatchers("/api/destinos/**", "/api/paquetes/**").hasRole("ADMINISTRADOR")
                        .requestMatchers(HttpMethod.GET, "/api/contacto").hasAnyRole("ADMINISTRADOR", "AGENTE")
                        .requestMatchers(HttpMethod.POST, "/api/reservas/*/pagos").hasAnyRole("ADMINISTRADOR", "AGENTE")
                        .requestMatchers("/api/reservas/**", "/api/cuenta").authenticated()
                        .anyRequest().denyAll())
                .logout(salir -> salir.logoutUrl("/api/logout")
                        .logoutSuccessHandler(new HttpStatusReturningLogoutSuccessHandler(NO_CONTENT)))
                .build();
    }
}
