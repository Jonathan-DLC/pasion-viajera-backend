package com.pasionviajera.api.Dto;

import com.pasionviajera.api.model.Destino;
import com.pasionviajera.api.model.PaqueteViaje;
import java.math.BigDecimal;

public record PaqueteResponse(
        Integer id,
        Integer destinoId,
        String nombreDestino,
        String imagenUrl,
        String titulo,
        String descripcion,
        BigDecimal precioPorPersona,
        Integer duracionDias,
        Integer cuposDisponibles
) {
    public static PaqueteResponse desde(PaqueteViaje paquete) {
        Destino destino = paquete.getDestino();
        return new PaqueteResponse(paquete.getId(), destino.getId(), destino.getNombre(), destino.getImagenUrl(),
                paquete.getTitulo(), paquete.getDescripcion(), paquete.getPrecioPorPersona(),
                paquete.getDuracionDias(), paquete.getCuposDisponibles());
    }
}
