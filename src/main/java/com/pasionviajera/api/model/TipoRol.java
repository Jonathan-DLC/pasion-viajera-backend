package com.pasionviajera.api.model;

import java.util.Arrays;
import java.util.Optional;

public enum TipoRol {
    ADMINISTRADOR("Administrador"),
    AGENTE("Agente de viajes"),
    CLIENTE("Cliente");

    private final String nombre;

    TipoRol(String nombre) {
        this.nombre = nombre;
    }

    public String nombre() {
        return nombre;
    }

    public String autoridad() {
        return "ROLE_" + name();
    }

    public static Optional<TipoRol> desdeNombre(String nombre) {
        return Arrays.stream(values()).filter(rol -> rol.nombre.equals(nombre)).findFirst();
    }
}
