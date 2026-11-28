package com.example.backend.dto.response;

// Contiene el token, su duración y los datos del usuario autenticado.
public record LoginResponseDTO(
        String token,
        String tipo,
        long expiresIn,
        UsuarioResponseDTO usuario
) {
}