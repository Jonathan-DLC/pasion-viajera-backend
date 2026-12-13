package com.pasionviajera.api.Service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * Hace el papel del aviso (webhook) que envía una pasarela real cuando termina de verificar un pago:
 * revisa los pagos EN_PROCESO aunque el cliente haya cerrado la página.
 */
@Component
public class RevisionPagosProgramada {
    private static final Logger log = LoggerFactory.getLogger(RevisionPagosProgramada.class);

    private final PagoService pagos;

    public RevisionPagosProgramada(PagoService pagos) {
        this.pagos = pagos;
    }

    @Scheduled(initialDelayString = "${viajera.pagos.intervalo-revision-ms:10000}",
            fixedDelayString = "${viajera.pagos.intervalo-revision-ms:10000}")
    public void revisar() {
        try {
            pagos.revisarPagosPendientes();
        } catch (RuntimeException error) {
            log.warn("No se pudieron revisar los pagos pendientes: {}", error.getMessage());
        }
    }
}
