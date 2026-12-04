package com.pasionviajera.api.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "roles")
public class Rol {
    @Id
    @Column(name = "id_rol")
    private Integer id;

    @Column(name = "nombre_rol")
    private String nombre;

    public String getNombre() {
        return nombre;
    }
}
