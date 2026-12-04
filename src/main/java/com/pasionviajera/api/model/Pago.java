package com.pasionviajera.api.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "pagos")
public class Pago {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_pago")
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_reserva")
    private Reserva reserva;

    @Column(precision = 12, scale = 2)
    private BigDecimal monto;
    private String metodoPago;
    private String estadoPago;
    private LocalDateTime fechaPago;

    protected Pago() {}

    public Pago(Reserva reserva, BigDecimal monto, String metodoPago, EstadoPago estadoPago) {
        this.reserva = reserva;
        this.monto = monto;
        this.metodoPago = metodoPago;
        this.estadoPago = estadoPago.name();
        this.fechaPago = LocalDateTime.now();
    }

    public Integer getId() { return id; }
    public Reserva getReserva() { return reserva; }
    public BigDecimal getMonto() { return monto; }
    public String getMetodoPago() { return metodoPago; }
    public String getEstadoPago() { return estadoPago; }
    public LocalDateTime getFechaPago() { return fechaPago; }
}
