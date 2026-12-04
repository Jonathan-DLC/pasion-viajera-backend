package com.pasionviajera.api.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "mensajes_contacto")
public class MensajeContacto {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_mensaje")
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_usuario")
    private Usuario usuario;
    private String nombreRemitente;
    private String emailRemitente;
    private String asunto;
    private String mensaje;
    private LocalDateTime fechaEnvio;

    protected MensajeContacto() {}

    public MensajeContacto(Usuario usuario, String nombreRemitente, String emailRemitente, String asunto, String mensaje) {
        this.usuario = usuario;
        this.nombreRemitente = nombreRemitente;
        this.emailRemitente = emailRemitente;
        this.asunto = asunto;
        this.mensaje = mensaje;
        this.fechaEnvio = LocalDateTime.now();
    }

    public Integer getId() { return id; }
    public String getNombreRemitente() { return nombreRemitente; }
    public String getEmailRemitente() { return emailRemitente; }
    public String getAsunto() { return asunto; }
    public String getMensaje() { return mensaje; }
    public LocalDateTime getFechaEnvio() { return fechaEnvio; }
}
