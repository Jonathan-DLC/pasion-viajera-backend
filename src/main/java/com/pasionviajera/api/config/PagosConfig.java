package com.pasionviajera.api.config;

import java.time.Clock;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;

/** Activa la revisión periódica de pagos en verificación y de sesiones de pago vencidas. */
@Configuration
@EnableScheduling
public class PagosConfig {

    @Bean
    Clock reloj() {
        return Clock.systemDefaultZone();
    }
}
