package com.pasionviajera.api.model;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "paquetes_viaje")
public class PaqueteViaje {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_paquete")
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_destino")
    private Destino destino;
    private String titulo;
    private String descripcion;

    @Column(precision = 10, scale = 2)
    private BigDecimal precioPorPersona;
    private Integer duracionDias;
    private Integer cuposDisponibles;

    protected PaqueteViaje() {}

    public PaqueteViaje(Destino destino, String titulo, String descripcion, BigDecimal precioPorPersona,
                        Integer duracionDias, Integer cuposDisponibles) {
        actualizar(destino, titulo, descripcion, precioPorPersona, duracionDias, cuposDisponibles);
    }

    public void actualizar(Destino destino, String titulo, String descripcion, BigDecimal precioPorPersona,
                           Integer duracionDias, Integer cuposDisponibles) {
        this.destino = destino;
        this.titulo = titulo;
        this.descripcion = descripcion;
        this.precioPorPersona = precioPorPersona;
        this.duracionDias = duracionDias;
        this.cuposDisponibles = cuposDisponibles;
    }

    public void descontarCupos(int cantidad) {
        cuposDisponibles -= cantidad;
    }

    public void devolverCupos(int cantidad) {
        cuposDisponibles += cantidad;
    }

    public Integer getId() { return id; }
    public Destino getDestino() { return destino; }
    public String getTitulo() { return titulo; }
    public String getDescripcion() { return descripcion; }
    public BigDecimal getPrecioPorPersona() { return precioPorPersona; }
    public Integer getDuracionDias() { return duracionDias; }
    public Integer getCuposDisponibles() { return cuposDisponibles; }
}
