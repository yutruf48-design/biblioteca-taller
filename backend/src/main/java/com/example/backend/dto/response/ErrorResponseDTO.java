package com.example.backend.dto.response;

import java.util.List;
import java.util.Map;

// Conserva message y errors para el frontend actual y añade códigos y campos.
public record ErrorResponseDTO(
        int status,
        String code,
        String message,
        List<String> errors,
        Map<String, String> fieldErrors
) {

    // Copia las colecciones para que la respuesta no cambie después de crearla.
    public ErrorResponseDTO {
        errors = errors == null ? List.of() : List.copyOf(errors);
        fieldErrors = fieldErrors == null ? Map.of() : Map.copyOf(fieldErrors);
    }

    // Facilita crear respuestas que solo necesitan un mensaje general.
    public ErrorResponseDTO(int status, String code, String message) {
        this(status, code, message, List.of(), Map.of());
    }
}