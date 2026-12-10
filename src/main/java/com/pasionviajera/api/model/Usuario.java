package com.pasionviajera.api.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "usuarios")
public class Usuario {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_usuario")
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_rol")
    private Rol rol;
    private String nombre;
    private String apellido;
    private String email;
    private String passwordHash;
    private String telefono;
    private LocalDateTime fechaRegistro;

    protected Usuario() {}

    public Usuario(Rol rol, String nombre, String apellido, String email, String passwordHash, String telefono) {
        this.rol = rol;
        this.nombre = nombre;
        this.apellido = apellido;
        this.email = email;
        this.passwordHash = passwordHash;
        this.telefono = telefono;
        this.fechaRegistro = LocalDateTime.now();
    }

    public Integer getId() { return id; }
    public Rol getRol() { return rol; }
    public String getNombre() { return nombre; }
    public String getApellido() { return apellido; }
    public String getEmail() { return email; }
    public String getTelefono() { return telefono; }
    public String getPasswordHash() { return passwordHash; }
}
