package com.pasionviajera.api.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class CatalogoCors implements WebMvcConfigurer {
    private final String[] origenes;

    public CatalogoCors(@Value("${viajera.catalogo.origenes}") String[] origenes) {
        this.origenes = origenes;
    }

    @Override
    public void addCorsMappings(CorsRegistry registro) {
        registro.addMapping("/api/destinos/**").allowedOrigins(origenes).allowedMethods("GET");
        registro.addMapping("/api/paquetes/**").allowedOrigins(origenes).allowedMethods("GET");
    }
}
