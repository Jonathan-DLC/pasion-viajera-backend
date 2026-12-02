package com.pasionviajera.api.Dto;

public record DestinoResponse(
        Integer id,
        String nombre,
        String pais,
        String ciudad,
        String descripcion,
        String imagenUrl,
        Boolean activo
) {}
