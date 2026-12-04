package com.pasionviajera.api.Dto;

import com.pasionviajera.api.model.MensajeContacto;
import java.time.LocalDateTime;

public record ContactoResponse(
        Integer id, String nombreRemitente, String emailRemitente,
        String asunto, String mensaje, LocalDateTime fechaEnvio
) {
    public static ContactoResponse desde(MensajeContacto contacto) {
        return new ContactoResponse(contacto.getId(), contacto.getNombreRemitente(),
                contacto.getEmailRemitente(), contacto.getAsunto(), contacto.getMensaje(), contacto.getFechaEnvio());
    }
}
