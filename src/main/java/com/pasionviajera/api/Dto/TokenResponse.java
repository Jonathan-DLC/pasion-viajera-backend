package com.pasionviajera.api.Dto;

public record TokenResponse(String token, long expiraEnSegundos, UsuarioResponse usuario) {}
