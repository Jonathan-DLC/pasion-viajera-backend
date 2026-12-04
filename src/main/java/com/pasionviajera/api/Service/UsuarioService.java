package com.pasionviajera.api.Service;

import com.pasionviajera.api.Dto.RegistroRequest;
import com.pasionviajera.api.Dto.UsuarioResponse;
import com.pasionviajera.api.model.Rol;
import com.pasionviajera.api.model.Usuario;
import com.pasionviajera.api.repository.RolRepository;
import com.pasionviajera.api.repository.UsuarioRepository;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class UsuarioService implements UserDetailsService {
    private final UsuarioRepository usuarios;
    private final RolRepository roles;
    private final PasswordEncoder encoder;

    public UsuarioService(UsuarioRepository usuarios, RolRepository roles, PasswordEncoder encoder) {
        this.usuarios = usuarios;
        this.roles = roles;
        this.encoder = encoder;
    }

    @Transactional
    public UsuarioResponse registrar(RegistroRequest datos) {
        String email = datos.email().strip().toLowerCase(Locale.ROOT);
        if (datos.contrasena().getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La contraseña supera el límite de 72 bytes.");
        }
        String hash = encoder.encode(datos.contrasena());
        // El bloqueo del rol evita que dos registros simultáneos guarden el mismo correo.
        Rol rol = roles.findByNombre("Cliente")
                .orElseThrow(() -> new IllegalStateException("Falta el rol Cliente en el SQL base."));
        if (usuarios.existsByEmailIgnoreCase(email)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El correo ya tiene una cuenta.");
        }
        Usuario usuario = new Usuario(rol, datos.nombre().strip(), datos.apellido().strip(),
                email, hash, datos.telefono());
        return UsuarioResponse.desde(usuarios.save(usuario));
    }

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String email) {
        Usuario usuario = usuarioPorEmail(email);
        String rol = switch (usuario.getRol().getNombre()) {
            case "Administrador" -> "ADMINISTRADOR";
            case "Agente de viajes" -> "AGENTE";
            case "Cliente" -> "CLIENTE";
            default -> throw new UsernameNotFoundException("Rol de cuenta desconocido.");
        };
        return User.withUsername(usuario.getEmail()).password(usuario.getPasswordHash()).roles(rol).build();
    }

    @Transactional(readOnly = true)
    public UsuarioResponse perfil(String email) {
        return UsuarioResponse.desde(usuarioPorEmail(email));
    }

    @Transactional(readOnly = true)
    public Usuario usuarioPorEmail(String email) {
        return usuarios.findByEmailIgnoreCase(email.strip())
                .orElseThrow(() -> new UsernameNotFoundException("Cuenta inexistente."));
    }
}
