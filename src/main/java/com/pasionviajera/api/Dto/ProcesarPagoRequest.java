package com.pasionviajera.api.Dto;

import com.pasionviajera.api.model.MetodoPago;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Datos que el cliente escribe en el checkout. Los campos obligatorios dependen del método;
 * la pasarela los valida. El número de tarjeta y el CVV nunca se guardan.
 */
public record ProcesarPagoRequest(
        @NotNull(message = "Elige un método de pago.") MetodoPago metodo,
        @Size(max = 25) String numeroTarjeta,
        @Size(max = 80) String titular,
        @Size(max = 7) String vencimiento,
        @Size(max = 4) String cvv,
        @Min(value = 1, message = "Elige entre 1 y 36 cuotas.") @Max(value = 36, message = "Elige entre 1 y 36 cuotas.") Integer cuotas,
        @Size(max = 30) String banco,
        @Size(max = 10) String tipoPersona,
        @Size(max = 15) String documento,
        @Size(max = 15) String celular
) {
    /** Evita que los datos sensibles terminen en un log por accidente. */
    @Override
    public String toString() {
        return "ProcesarPagoRequest[metodo=" + metodo + "]";
    }
}
