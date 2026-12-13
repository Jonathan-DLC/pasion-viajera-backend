package com.pasionviajera.api.pasarela;

import com.pasionviajera.api.Dto.ProcesarPagoRequest;
import com.pasionviajera.api.model.Pago;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

/**
 * Contrato con el proveedor de pagos. Hoy lo cumple {@link PasarelaSimulada};
 * para usar un proveedor real basta con otra implementación.
 */
public interface PasarelaPago {

    /** Nombre corto que se guarda en la columna {@code pagos.proveedor}. */
    String proveedor();

    /**
     * Envía el cobro al proveedor. Lanza {@link DatoPagoInvalidoException} si los datos no sirven
     * para intentar el cobro (en ese caso no se registra ningún resultado).
     */
    ResultadoPasarela cobrar(ProcesarPagoRequest datos, BigDecimal monto);

    /** Consulta un pago que quedó EN_PROCESO. Vacío mientras el proveedor no tenga respuesta. */
    Optional<ResultadoPasarela> verificar(Pago pago);

    List<BancoPse> bancosPse();
}
