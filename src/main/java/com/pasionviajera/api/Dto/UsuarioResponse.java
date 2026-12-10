package com.pasionviajera.api.Dto;

import com.pasionviajera.api.model.Usuario;

public record UsuarioResponse(Integer id, String nombre, String apellido, String email, String rol, String telefono) {
    public static UsuarioResponse desde(Usuario usuario) {
        return new UsuarioResponse(usuario.getId(), usuario.getNombre(), usuario.getApellido(),
                usuario.getEmail(), usuario.getRol().getNombre(), usuario.getTelefono());
    }
}
