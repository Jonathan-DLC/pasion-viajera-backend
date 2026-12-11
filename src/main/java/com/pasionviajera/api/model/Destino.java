package com.pasionviajera.api.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "destinos")
public class Destino {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_destino")
    private Integer id;
    private String nombre;
    private String pais;
    private String ciudad;
    private String descripcion;
    @Column(name = "imagen_url")
    private String imagenUrl;
    private Boolean activo;

    protected Destino() {}

    public Destino(String nombre, String pais, String ciudad, String descripcion, String imagenUrl) {
        actualizar(nombre, pais, ciudad, descripcion, imagenUrl, true);
    }

    public void actualizar(String nombre, String pais, String ciudad, String descripcion, String imagenUrl, Boolean activo) {
        this.nombre = nombre;
        this.pais = pais;
        this.ciudad = ciudad;
        this.descripcion = descripcion;
        this.imagenUrl = imagenUrl;
        if (activo != null) {
            this.activo = activo;
        }
    }

    public void cambiarImagen(String imagenUrl) {
        this.imagenUrl = imagenUrl;
    }

    public void desactivar() {
        activo = false;
    }

    public Integer getId() { return id; }
    public String getNombre() { return nombre; }
    public String getPais() { return pais; }
    public String getCiudad() { return ciudad; }
    public String getDescripcion() { return descripcion; }
    public String getImagenUrl() { return imagenUrl; }
    public Boolean getActivo() { return activo; }
}
