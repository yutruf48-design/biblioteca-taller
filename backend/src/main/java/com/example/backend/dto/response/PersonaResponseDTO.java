package com.example.backend.dto.response;

import com.example.backend.model.PersonaE;

public record PersonaResponseDTO(
        Integer codper,
        String nombre,
        String ap,
        String am,
        Short estado,
        String genero,
        String tipoper,
        String foto
) {

    // Convierte una entidad PersonaE en los datos que recibirá el frontend.
    public static PersonaResponseDTO from(PersonaE persona) {
        return new PersonaResponseDTO(
                persona.getCodper(),
                persona.getNombre(),
                persona.getAp(),
                persona.getAm(),
                persona.getEstado(),
                persona.getGenero(),
                persona.getTipoper(),
                persona.getFoto()
        );
    }
}