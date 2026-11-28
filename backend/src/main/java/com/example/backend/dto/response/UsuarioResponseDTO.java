package com.example.backend.dto.response;

import com.example.backend.model.UsuarioE;

public record UsuarioResponseDTO(
        String login,
        Short estado,
        PersonaResponseDTO persona
) {

    // Convierte una entidad UsuarioE en una respuesta sin contraseña.
    public static UsuarioResponseDTO from(UsuarioE usuario) {
        return new UsuarioResponseDTO(
                usuario.getLogin(),
                usuario.getEstado(),
                PersonaResponseDTO.from(usuario.getPersona())
        );
    }
}