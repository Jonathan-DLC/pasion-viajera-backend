package com.pasionviajera.api.Dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record DestinoRequest(
        @NotBlank @Size(max = 120) String nombre,
        @NotBlank @Size(max = 100) String pais,
        @NotBlank @Size(max = 100) String ciudad,
        String descripcion,
        @Size(max = 255) @Pattern(regexp = "(?:https?://\\S+)?") String imagenUrl,
        Boolean activo
) {}
