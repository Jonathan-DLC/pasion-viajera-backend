package com.pasionviajera.api.model;

public enum EstadoPago {
    /** Sesión de pago creada; el cliente aún no ha enviado sus datos. */
    PENDIENTE,
    /** La pasarela recibió el pago y lo está verificando. */
    EN_PROCESO,
    APROBADO,
    RECHAZADO,
    REEMBOLSADO,
    /** La sesión venció o quedó reemplazada sin que se procesara el pago. */
    EXPIRADO
}
