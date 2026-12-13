package com.pasionviajera.api.pasarela;

import com.pasionviajera.api.model.EstadoPago;

/** Respuesta del proveedor a un cobro o a una verificación. Nunca incluye el número completo de la tarjeta. */
public record ResultadoPasarela(
        EstadoPago estado,
        String detalle,
        String franquicia,
        String ultimosDigitos,
        String codigoAutorizacion
) {}
