package com.pasionviajera.api.pasarela;

import com.pasionviajera.api.Dto.ProcesarPagoRequest;
import com.pasionviajera.api.model.EstadoPago;
import com.pasionviajera.api.model.Pago;
import java.math.BigDecimal;
import java.security.SecureRandom;
import java.time.Clock;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.ZoneId;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * Pasarela de demostración: no se conecta con ningún banco ni mueve dinero.
 * El resultado depende de los datos de prueba (ver README), como en el modo sandbox de una pasarela real.
 */
@Component
public class PasarelaSimulada implements PasarelaPago {
    public static final String PROVEEDOR = "SIMULADA";

    private static final ZoneId ZONA_COLOMBIA = ZoneId.of("America/Bogota");
    private static final Pattern VENCIMIENTO = Pattern.compile("^(0[1-9]|1[0-2])/(\\d{2})$");
    private static final String NEQUI_APRUEBA = "3991111111";
    private static final String NEQUI_RECHAZA = "3992222222";
    private static final String BANCO_RECHAZA = "DEMO_RECHAZO";
    private static final String BANCO_VERIFICA = "DEMO_ESPERA";

    private enum Escenario { APROBAR, RECHAZAR, VERIFICAR }

    private record Regla(Escenario escenario, String mensaje) {}

    private static final Regla APROBAR = new Regla(Escenario.APROBAR, null);

    private static final Map<String, Regla> TARJETAS_PRUEBA = Map.of(
            "4242424242424242", APROBAR,
            "5555555555554444", APROBAR,
            "378282246310005", APROBAR,
            "4000000000000002", new Regla(Escenario.RECHAZAR, "Fondos insuficientes."),
            "4000000000000069", new Regla(Escenario.RECHAZAR, "El banco emisor rechazó la transacción."),
            "4000000000000119", new Regla(Escenario.VERIFICAR, "El banco está verificando el pago."));

    private static final Regla TARJETA_DESCONOCIDA = new Regla(Escenario.RECHAZAR,
            "Tarjeta no habilitada en el modo de demostración. Usa una de las tarjetas de prueba.");

    private static final List<BancoPse> BANCOS_PSE = List.of(
            new BancoPse("BANCOLOMBIA", "Bancolombia"),
            new BancoPse("BOGOTA", "Banco de Bogotá"),
            new BancoPse("DAVIVIENDA", "Davivienda"),
            new BancoPse("BBVA", "BBVA Colombia"),
            new BancoPse("OCCIDENTE", "Banco de Occidente"),
            new BancoPse("POPULAR", "Banco Popular"),
            new BancoPse("CAJA_SOCIAL", "Banco Caja Social"),
            new BancoPse(BANCO_RECHAZA, "Banco Demo Rechazo"),
            new BancoPse(BANCO_VERIFICA, "Banco Demo Espera"));

    private final long segundosVerificacion;
    private final Clock reloj;
    private final SecureRandom azar = new SecureRandom();

    public PasarelaSimulada(@Value("${viajera.pagos.simulada.segundos-verificacion:15}") long segundosVerificacion,
                            Clock reloj) {
        this.segundosVerificacion = segundosVerificacion;
        this.reloj = reloj;
    }

    @Override
    public String proveedor() {
        return PROVEEDOR;
    }

    @Override
    public List<BancoPse> bancosPse() {
        return BANCOS_PSE;
    }

    @Override
    public ResultadoPasarela cobrar(ProcesarPagoRequest datos, BigDecimal monto) {
        if (datos.metodo() == null) {
            throw new DatoPagoInvalidoException("metodo", "Elige un método de pago.");
        }
        return switch (datos.metodo()) {
            case TARJETA -> cobrarTarjeta(datos);
            case PSE -> cobrarPse(datos);
            case NEQUI -> cobrarNequi(datos);
        };
    }

    @Override
    public Optional<ResultadoPasarela> verificar(Pago pago) {
        if (!pago.estaEn(EstadoPago.EN_PROCESO) || pago.getFechaActualizacion() == null) {
            return Optional.empty();
        }
        LocalDateTime listo = pago.getFechaActualizacion().plusSeconds(segundosVerificacion);
        if (LocalDateTime.now(reloj).isBefore(listo)) {
            return Optional.empty();
        }
        return Optional.of(new ResultadoPasarela(EstadoPago.APROBADO, "Pago verificado y aprobado por la entidad.",
                pago.getFranquicia(), pago.getUltimosDigitos(), codigoAutorizacion()));
    }

    private ResultadoPasarela cobrarTarjeta(ProcesarPagoRequest datos) {
        String numero = sinSeparadores(datos.numeroTarjeta());
        if (numero.isEmpty()) {
            throw new DatoPagoInvalidoException("numeroTarjeta", "Escribe el número de la tarjeta.");
        }
        if (!numero.matches("\\d{13,19}") || !pasaLuhn(numero)) {
            throw new DatoPagoInvalidoException("numeroTarjeta", "El número de la tarjeta no es válido.");
        }
        String titular = datos.titular() == null ? "" : datos.titular().strip();
        if (titular.length() < 3) {
            throw new DatoPagoInvalidoException("titular", "Escribe el nombre como aparece en la tarjeta.");
        }
        validarVencimiento(datos.vencimiento());

        String franquicia = franquicia(numero);
        int largoCvv = "AMEX".equals(franquicia) ? 4 : 3;
        String cvv = datos.cvv() == null ? "" : datos.cvv().strip();
        if (!cvv.matches("\\d{" + largoCvv + "}")) {
            throw new DatoPagoInvalidoException("cvv", "El código de seguridad debe tener " + largoCvv + " dígitos.");
        }

        int cuotas = datos.cuotas() == null ? 1 : datos.cuotas();
        String aprobado = cuotas == 1 ? "Pago aprobado." : "Pago aprobado a " + cuotas + " cuotas.";
        Regla regla = TARJETAS_PRUEBA.getOrDefault(numero, TARJETA_DESCONOCIDA);
        return resultado(regla, franquicia, numero.substring(numero.length() - 4), aprobado);
    }

    private ResultadoPasarela cobrarPse(ProcesarPagoRequest datos) {
        String codigo = datos.banco() == null ? "" : datos.banco().strip().toUpperCase();
        BancoPse banco = BANCOS_PSE.stream().filter(b -> b.codigo().equals(codigo)).findFirst()
                .orElseThrow(() -> new DatoPagoInvalidoException("banco", "Elige tu banco."));
        String tipo = datos.tipoPersona() == null ? "" : datos.tipoPersona().strip().toUpperCase();
        if (!tipo.equals("NATURAL") && !tipo.equals("JURIDICA")) {
            throw new DatoPagoInvalidoException("tipoPersona", "Elige si eres persona natural o jurídica.");
        }
        String documento = sinSeparadores(datos.documento());
        if (!documento.matches("\\d{5,12}")) {
            throw new DatoPagoInvalidoException("documento", "Escribe un número de documento de 5 a 12 dígitos.");
        }

        Regla regla = switch (codigo) {
            case BANCO_RECHAZA -> new Regla(Escenario.RECHAZAR, "El banco rechazó la transacción PSE.");
            case BANCO_VERIFICA -> new Regla(Escenario.VERIFICAR, "El banco está confirmando la transacción PSE.");
            default -> APROBAR;
        };
        return resultado(regla, banco.nombre(), null, "Pago PSE aprobado por " + banco.nombre() + ".");
    }

    private ResultadoPasarela cobrarNequi(ProcesarPagoRequest datos) {
        String celular = sinSeparadores(datos.celular());
        if (!celular.matches("3\\d{9}")) {
            throw new DatoPagoInvalidoException("celular", "Escribe un celular de 10 dígitos que empiece por 3.");
        }
        Regla regla = switch (celular) {
            case NEQUI_APRUEBA -> APROBAR;
            case NEQUI_RECHAZA -> new Regla(Escenario.RECHAZAR, "El pago se rechazó desde la app Nequi.");
            default -> new Regla(Escenario.VERIFICAR, "Acepta la notificación de pago en tu app Nequi.");
        };
        return resultado(regla, "Nequi", celular.substring(6), "Pago aprobado desde Nequi.");
    }

    private ResultadoPasarela resultado(Regla regla, String franquicia, String ultimosDigitos, String detalleAprobado) {
        return switch (regla.escenario()) {
            case APROBAR -> new ResultadoPasarela(EstadoPago.APROBADO, detalleAprobado, franquicia, ultimosDigitos,
                    codigoAutorizacion());
            case RECHAZAR -> new ResultadoPasarela(EstadoPago.RECHAZADO, regla.mensaje(), franquicia, ultimosDigitos, null);
            case VERIFICAR -> new ResultadoPasarela(EstadoPago.EN_PROCESO, regla.mensaje(), franquicia, ultimosDigitos, null);
        };
    }

    private void validarVencimiento(String vencimiento) {
        Matcher partes = VENCIMIENTO.matcher(vencimiento == null ? "" : vencimiento.strip());
        if (!partes.matches()) {
            throw new DatoPagoInvalidoException("vencimiento", "Escribe el vencimiento como MM/AA.");
        }
        YearMonth vence = YearMonth.of(2000 + Integer.parseInt(partes.group(2)), Integer.parseInt(partes.group(1)));
        if (vence.isBefore(YearMonth.now(reloj.withZone(ZONA_COLOMBIA)))) {
            throw new DatoPagoInvalidoException("vencimiento", "La tarjeta está vencida.");
        }
    }

    static String franquicia(String numero) {
        if (numero.startsWith("4")) return "VISA";
        if (numero.startsWith("34") || numero.startsWith("37")) return "AMEX";
        int dos = Integer.parseInt(numero.substring(0, 2));
        int cuatro = Integer.parseInt(numero.substring(0, 4));
        if ((dos >= 51 && dos <= 55) || (cuatro >= 2221 && cuatro <= 2720)) return "MASTERCARD";
        if (dos == 36 || dos == 38 || (cuatro >= 3000 && cuatro <= 3059)) return "DINERS";
        return "TARJETA";
    }

    static boolean pasaLuhn(String numero) {
        int suma = 0;
        boolean doblar = false;
        for (int i = numero.length() - 1; i >= 0; i--) {
            int digito = numero.charAt(i) - '0';
            if (doblar) {
                digito *= 2;
                if (digito > 9) digito -= 9;
            }
            suma += digito;
            doblar = !doblar;
        }
        return suma % 10 == 0;
    }

    private static String sinSeparadores(String valor) {
        return valor == null ? "" : valor.replaceAll("[\\s.-]", "");
    }

    private String codigoAutorizacion() {
        return String.format("%06d", azar.nextInt(1_000_000));
    }
}
