package com.pasionviajera.api.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "reservas")
public class Reserva {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_reserva")
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_usuario")
    private Usuario usuario;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_paquete")
    private PaqueteViaje paquete;
    private LocalDateTime fechaReserva;
    private LocalDate fechaInicioViaje;
    private LocalDate fechaFinViaje;
    private Integer cantidadViajeros;

    @Column(precision = 12, scale = 2)
    private BigDecimal totalPagar;
    private String estado;

    protected Reserva() {}

    public Reserva(Usuario usuario, PaqueteViaje paquete, LocalDate fechaInicioViaje,
                   LocalDate fechaFinViaje, Integer cantidadViajeros, BigDecimal totalPagar, EstadoReserva estado) {
        this.usuario = usuario;
        this.paquete = paquete;
        this.fechaReserva = LocalDateTime.now();
        this.fechaInicioViaje = fechaInicioViaje;
        this.fechaFinViaje = fechaFinViaje;
        this.cantidadViajeros = cantidadViajeros;
        this.totalPagar = totalPagar;
        this.estado = estado.name();
    }

    public void confirmar() {
        this.estado = EstadoReserva.CONFIRMADA.name();
    }

    public void cancelar() {
        this.estado = EstadoReserva.CANCELADA.name();
    }

    public Integer getId() { return id; }
    public Usuario getUsuario() { return usuario; }
    public PaqueteViaje getPaquete() { return paquete; }
    public LocalDate getFechaInicioViaje() { return fechaInicioViaje; }
    public LocalDate getFechaFinViaje() { return fechaFinViaje; }
    public Integer getCantidadViajeros() { return cantidadViajeros; }
    public BigDecimal getTotalPagar() { return totalPagar; }
    public String getEstado() { return estado; }
}
