package com.pasionviajera.api.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "pagos")
public class Pago {
    /** Método guardado mientras el cliente todavía no elige cómo pagar. */
    public static final String METODO_SIN_ELEGIR = "SIN_ELEGIR";
    public static final String PROVEEDOR_MANUAL = "MANUAL";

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

    private String referencia;
    private String proveedor;
    private String codigoAutorizacion;
    private String franquicia;
    private String ultimosDigitos;
    private String detalleEstado;
    private LocalDateTime fechaActualizacion;

    protected Pago() {}

    /** Pago registrado a mano por el equipo (efectivo, transferencia en oficina...). */
    public Pago(Reserva reserva, BigDecimal monto, String metodoPago, EstadoPago estadoPago, String referencia) {
        this.reserva = reserva;
        this.monto = monto;
        this.metodoPago = metodoPago;
        this.estadoPago = estadoPago.name();
        this.referencia = referencia;
        this.proveedor = PROVEEDOR_MANUAL;
        this.detalleEstado = "Pago registrado por el equipo de Pasión Viajera.";
        this.fechaPago = LocalDateTime.now();
        this.fechaActualizacion = this.fechaPago;
    }

    /** Sesión de pago en línea: queda PENDIENTE hasta que el cliente envía sus datos. */
    public static Pago sesionEnLinea(Reserva reserva, BigDecimal monto, String referencia, String proveedor) {
        Pago pago = new Pago();
        pago.reserva = reserva;
        pago.monto = monto;
        pago.metodoPago = METODO_SIN_ELEGIR;
        pago.estadoPago = EstadoPago.PENDIENTE.name();
        pago.referencia = referencia;
        pago.proveedor = proveedor;
        pago.detalleEstado = "Esperando los datos de pago.";
        pago.fechaPago = LocalDateTime.now();
        pago.fechaActualizacion = pago.fechaPago;
        return pago;
    }

    public void registrarResultado(MetodoPago metodo, EstadoPago estado, String detalle, String franquicia,
                                   String ultimosDigitos, String codigoAutorizacion) {
        this.metodoPago = metodo.name();
        this.franquicia = franquicia;
        this.ultimosDigitos = ultimosDigitos;
        cambiarEstado(estado, detalle);
        this.codigoAutorizacion = estado == EstadoPago.APROBADO ? codigoAutorizacion : null;
    }

    public void aprobarVerificacion(String codigoAutorizacion, String detalle) {
        this.codigoAutorizacion = codigoAutorizacion;
        cambiarEstado(EstadoPago.APROBADO, detalle);
    }

    public void cambiarEstado(EstadoPago estado, String detalle) {
        this.estadoPago = estado.name();
        this.detalleEstado = detalle;
        this.fechaActualizacion = LocalDateTime.now();
    }

    public boolean estaEn(EstadoPago estado) {
        return estado.name().equals(estadoPago);
    }

    public Integer getId() { return id; }
    public Reserva getReserva() { return reserva; }
    public BigDecimal getMonto() { return monto; }
    public String getMetodoPago() { return metodoPago; }
    public String getEstadoPago() { return estadoPago; }
    public LocalDateTime getFechaPago() { return fechaPago; }
    public String getReferencia() { return referencia; }
    public String getProveedor() { return proveedor; }
    public String getCodigoAutorizacion() { return codigoAutorizacion; }
    public String getFranquicia() { return franquicia; }
    public String getUltimosDigitos() { return ultimosDigitos; }
    public String getDetalleEstado() { return detalleEstado; }
    public LocalDateTime getFechaActualizacion() { return fechaActualizacion; }
}
