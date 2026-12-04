package com.pasionviajera.api.Service;

import com.pasionviajera.api.Dto.TokenResponse;
import com.pasionviajera.api.Dto.UsuarioResponse;
import java.time.Duration;
import java.time.Instant;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

@Service
public class TokenService {
    private final JwtEncoder encoder;
    private final String emisor;
    private final Duration vigencia;

    public TokenService(JwtEncoder encoder, @Value("${spring.application.name}") String emisor,
                        @Value("${jwt.minutos}") long minutos) {
        if (minutos < 1) {
            throw new IllegalArgumentException("La duración del JWT debe ser de al menos un minuto.");
        }
        this.encoder = encoder;
        this.emisor = emisor;
        this.vigencia = Duration.ofMinutes(minutos);
    }

    public TokenResponse emitir(Authentication cuenta, UsuarioResponse usuario) {
        String rol = cuenta.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .filter(permiso -> permiso.startsWith("ROLE_"))
                .findFirst()
                .orElseThrow()
                .substring("ROLE_".length());
        Instant ahora = Instant.now();
        JwtClaimsSet datos = JwtClaimsSet.builder()
                .issuer(emisor)
                .subject(cuenta.getName())
                .claim("rol", rol)
                .issuedAt(ahora)
                .expiresAt(ahora.plus(vigencia))
                .build();
        JwsHeader encabezado = JwsHeader.with(MacAlgorithm.HS256).build();
        String token = encoder.encode(JwtEncoderParameters.from(encabezado, datos)).getTokenValue();
        return new TokenResponse(token, vigencia.toSeconds(), usuario);
    }
}
