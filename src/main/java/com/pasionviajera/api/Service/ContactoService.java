package com.pasionviajera.api.Service;

import com.pasionviajera.api.Dto.ContactoRequest;
import com.pasionviajera.api.Dto.ContactoResponse;
import com.pasionviajera.api.model.MensajeContacto;
import com.pasionviajera.api.model.Usuario;
import com.pasionviajera.api.repository.ContactoRepository;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class ContactoService {
    private final ContactoRepository contactos;
    private final UsuarioService usuarios;

    public ContactoService(ContactoRepository contactos, UsuarioService usuarios) {
        this.contactos = contactos;
        this.usuarios = usuarios;
    }

    @Transactional
    public ContactoResponse guardar(String emailCuenta, ContactoRequest datos) {
        Usuario usuario = emailCuenta == null ? null : usuarios.usuarioPorEmail(emailCuenta);
        MensajeContacto contacto = new MensajeContacto(usuario, datos.nombreRemitente().strip(),
                datos.emailRemitente().strip(), datos.asunto(), datos.mensaje().strip());
        return ContactoResponse.desde(contactos.save(contacto));
    }

    public List<ContactoResponse> listar() {
        return contactos.findAllByOrderByIdDesc().stream().map(ContactoResponse::desde).toList();
    }

    @Transactional
    public void eliminar(Integer id) {
        MensajeContacto contacto = contactos.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Mensaje inexistente."));
        contactos.delete(contacto);
    }
}
