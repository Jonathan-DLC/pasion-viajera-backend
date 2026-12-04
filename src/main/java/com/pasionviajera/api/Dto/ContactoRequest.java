package com.pasionviajera.api.Dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ContactoRequest(
        @NotBlank @Size(max = 120) String nombreRemitente,
        @NotBlank @Email @Size(max = 150) String emailRemitente,
        @Size(max = 150) String asunto,
        @NotBlank @Size(max = 4000) String mensaje
) {}
