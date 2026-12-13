package com.pasionviajera.api.pasarela;

import static org.junit.jupiter.api.Assertions.*;

import com.pasionviajera.api.Dto.ProcesarPagoRequest;
import com.pasionviajera.api.model.EstadoPago;
import com.pasionviajera.api.model.MetodoPago;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class PasarelaSimuladaTest {
    // 12 de diciembre de 2026, 10:00 en Bogotá.
    private final Clock reloj = Clock.fixed(Instant.parse("2026-12-12T15:00:00Z"), ZoneId.of("America/Bogota"));
    private final PasarelaSimulada pasarela = new PasarelaSimulada(15, reloj);
    private final BigDecimal monto = new BigDecimal("950000.00");

    private static ProcesarPagoRequest tarjeta(String numero, String vencimiento, String cvv) {
        return new ProcesarPagoRequest(MetodoPago.TARJETA, numero, "Ana Gómez", vencimiento, cvv, 1,
                null, null, null, null);
    }

    @ParameterizedTest
    @CsvSource({
            "4242 4242 4242 4242, 123, APROBADO, VISA",
            "5555-5555-5555-4444, 123, APROBADO, MASTERCARD",
            "378282246310005, 1234, APROBADO, AMEX",
            "4000000000000002, 123, RECHAZADO, VISA",
            "4000000000000069, 123, RECHAZADO, VISA",
            "4000000000000119, 123, EN_PROCESO, VISA",
            "4111111111111111, 123, RECHAZADO, VISA"
    })
    void tarjetasDePruebaProducenElResultadoEsperado(String numero, String cvv, EstadoPago esperado, String franquicia) {
        ResultadoPasarela resultado = pasarela.cobrar(tarjeta(numero, "12/30", cvv), monto);

        assertEquals(esperado, resultado.estado());
        assertEquals(franquicia, resultado.franquicia());
        assertEquals(4, resultado.ultimosDigitos().length());
        if (esperado == EstadoPago.APROBADO) {
            assertTrue(resultado.codigoAutorizacion().matches("\\d{6}"));
        } else {
            assertNull(resultado.codigoAutorizacion());
        }
    }

    @Test
    void nuncaDevuelveElNumeroCompletoDeLaTarjeta() {
        ResultadoPasarela resultado = pasarela.cobrar(tarjeta("4242424242424242", "12/30", "123"), monto);
        assertEquals("4242", resultado.ultimosDigitos());
        assertFalse(resultado.toString().contains("4242424242424242"));
        assertFalse(tarjeta("4242424242424242", "12/30", "123").toString().contains("4242424242424242"));
    }

    @ParameterizedTest
    @CsvSource({
            "4242424242424241, 12/30, 123, numeroTarjeta",
            "1234, 12/30, 123, numeroTarjeta",
            "4242424242424242, 11/26, 123, vencimiento",
            "4242424242424242, 13/30, 123, vencimiento",
            "4242424242424242, 12/30, 12, cvv",
            "378282246310005, 12/30, 123, cvv"
    })
    void rechazaDatosDeTarjetaInvalidosSinCobrar(String numero, String vencimiento, String cvv, String campo) {
        DatoPagoInvalidoException error = assertThrows(DatoPagoInvalidoException.class,
                () -> pasarela.cobrar(tarjeta(numero, vencimiento, cvv), monto));
        assertEquals(campo, error.getCampo());
    }

    @Test
    void elMesActualTodaviaEsValido() {
        ResultadoPasarela resultado = pasarela.cobrar(tarjeta("4242424242424242", "12/26", "123"), monto);
        assertEquals(EstadoPago.APROBADO, resultado.estado());
    }

    @ParameterizedTest
    @CsvSource({
            "BANCOLOMBIA, APROBADO, Bancolombia",
            "DEMO_RECHAZO, RECHAZADO, Banco Demo Rechazo",
            "DEMO_ESPERA, EN_PROCESO, Banco Demo Espera"
    })
    void psePorBanco(String banco, EstadoPago esperado, String entidad) {
        ProcesarPagoRequest datos = new ProcesarPagoRequest(MetodoPago.PSE, null, null, null, null, null,
                banco, "NATURAL", "1020304050", null);
        ResultadoPasarela resultado = pasarela.cobrar(datos, monto);
        assertEquals(esperado, resultado.estado());
        assertEquals(entidad, resultado.franquicia());
    }

    @Test
    void pseExigeBancoConocido() {
        ProcesarPagoRequest datos = new ProcesarPagoRequest(MetodoPago.PSE, null, null, null, null, null,
                "BANCO_FALSO", "NATURAL", "1020304050", null);
        assertEquals("banco", assertThrows(DatoPagoInvalidoException.class, () -> pasarela.cobrar(datos, monto)).getCampo());
    }

    @ParameterizedTest
    @CsvSource({
            "3991111111, APROBADO",
            "3992222222, RECHAZADO",
            "300 123 4567, EN_PROCESO"
    })
    void nequiPorCelular(String celular, EstadoPago esperado) {
        ProcesarPagoRequest datos = new ProcesarPagoRequest(MetodoPago.NEQUI, null, null, null, null, null,
                null, null, null, celular);
        assertEquals(esperado, pasarela.cobrar(datos, monto).estado());
    }

    @Test
    void nequiExigeCelularColombiano() {
        ProcesarPagoRequest datos = new ProcesarPagoRequest(MetodoPago.NEQUI, null, null, null, null, null,
                null, null, null, "2001234567");
        assertEquals("celular", assertThrows(DatoPagoInvalidoException.class, () -> pasarela.cobrar(datos, monto)).getCampo());
    }

    @Test
    void luhnYFranquicias() {
        assertTrue(PasarelaSimulada.pasaLuhn("4242424242424242"));
        assertFalse(PasarelaSimulada.pasaLuhn("4242424242424243"));
        assertEquals("MASTERCARD", PasarelaSimulada.franquicia("2223003122003222"));
        assertEquals("DINERS", PasarelaSimulada.franquicia("36227206271667"));
    }
}
