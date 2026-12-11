package com.pasionviajera.api.Dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record DestinoRequest(
        @NotBlank @Size(max = 120) String nombre,
        @NotBlank @Size(max = 100) String pais,
        @NotBlank @Size(max = 100) String ciudad,
        String descripcion,
        @Size(max = 255) @Pattern(regexp = "(?:https?://\\S+|/api/destinos/\\d+/imagen\\?v=[a-f0-9-]+)?") String imagenUrl,
        @Size(max = 1048576, message = "La foto procesada supera 1 MB.") byte[] imagenArchivo,
        Boolean activo
) {}
