package com.pasionviajera.api.config;

import com.pasionviajera.api.Service.UsuarioService;
import com.pasionviajera.api.model.TipoRol;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtValidators;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@SecurityScheme(name = "bearerAuth", type = SecuritySchemeType.HTTP, scheme = "bearer", bearerFormat = "JWT")
public class SeguridadConfig {
    private final SecretKey llave;
    private final String emisor;

    public SeguridadConfig(@Value("${jwt.secreto}") String secreto, @Value("${spring.application.name}") String emisor) {
        byte[] valor = secreto.getBytes(StandardCharsets.UTF_8);
        if (valor.length < 32) {
            throw new IllegalArgumentException("La clave JWT debe tener al menos 32 bytes.");
        }
        this.llave = new SecretKeySpec(valor, "HmacSHA256");
        this.emisor = emisor;
    }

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
    JwtDecoder jwtDecoder() {
        NimbusJwtDecoder decoder = NimbusJwtDecoder.withSecretKey(llave).macAlgorithm(MacAlgorithm.HS256).build();
        decoder.setJwtValidator(JwtValidators.createDefaultWithIssuer(emisor));
        return decoder;
    }

    @Bean
    JwtEncoder jwtEncoder() {
        return NimbusJwtEncoder.withSecretKey(llave).algorithm(MacAlgorithm.HS256).build();
    }

    @Bean
    JwtAuthenticationConverter jwtAuthenticationConverter() {
        JwtGrantedAuthoritiesConverter roles = new JwtGrantedAuthoritiesConverter();
        roles.setAuthoritiesClaimName("rol");
        roles.setAuthorityPrefix("ROLE_");
        JwtAuthenticationConverter convertidor = new JwtAuthenticationConverter();
        convertidor.setJwtGrantedAuthoritiesConverter(roles);
        return convertidor;
    }

    @Bean
    SecurityFilterChain seguridad(HttpSecurity http, JwtAuthenticationConverter convertidor) throws Exception {
        return http
                .cors(Customizer.withDefaults())
                // La API autentica peticiones con el encabezado Bearer.
                .csrf(AbstractHttpConfigurer::disable)
                .sessionManagement(sesion -> sesion.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .exceptionHandling(errores -> errores
                        .authenticationEntryPoint((request, response, error) -> escribirError(response, 401,
                                "No autenticado", "Debes iniciar sesion para continuar."))
                        .accessDeniedHandler((request, response, error) -> escribirError(response, 403,
                                "Acceso denegado", "No tienes permisos para realizar esta accion.")))
                .authorizeHttpRequests(reglas -> reglas
                        .requestMatchers("/error", "/swagger-ui.html", "/swagger-ui/**", "/v3/api-docs/**").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/destinos/**", "/api/paquetes/**").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/registro", "/api/login", "/api/contacto").permitAll()
                        .requestMatchers("/api/destinos/**", "/api/paquetes/**").hasRole(TipoRol.ADMINISTRADOR.name())
                        .requestMatchers(HttpMethod.GET, "/api/contacto").hasAnyRole(TipoRol.ADMINISTRADOR.name(), TipoRol.AGENTE.name())
                        .requestMatchers(HttpMethod.POST, "/api/reservas/*/pagos").hasAnyRole(TipoRol.ADMINISTRADOR.name(), TipoRol.AGENTE.name())
                        .requestMatchers("/api/reservas/**", "/api/cuenta").authenticated()
                        .anyRequest().denyAll())
                .oauth2ResourceServer(oauth -> oauth.jwt(jwt -> jwt.jwtAuthenticationConverter(convertidor)))
                .logout(AbstractHttpConfigurer::disable)
                .build();
    }

    private void escribirError(HttpServletResponse response, int estado, String titulo, String mensaje) throws IOException {
        ProblemDetail problema = ProblemDetail.forStatus(estado);
        problema.setTitle(titulo);
        problema.setDetail(mensaje);
        response.setStatus(estado);
        response.setContentType(MediaType.APPLICATION_PROBLEM_JSON_VALUE);
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        String json = "{\"type\":\"about:blank\",\"title\":\"" + escapar(titulo) + "\",\"status\":" + estado
                + ",\"detail\":\"" + escapar(mensaje) + "\"}";
        response.getWriter().write(json);
    }

    private String escapar(String texto) {
        return texto.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}
