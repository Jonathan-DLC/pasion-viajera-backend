package com.pasionviajera.api.pasarela;

/** Un dato del formulario de pago no permite intentar el cobro. Se responde 400 con el campo afectado. */
public class DatoPagoInvalidoException extends RuntimeException {
    private final String campo;

    public DatoPagoInvalidoException(String campo, String mensaje) {
        super(mensaje);
        this.campo = campo;
    }

    public String getCampo() {
        return campo;
    }
}
