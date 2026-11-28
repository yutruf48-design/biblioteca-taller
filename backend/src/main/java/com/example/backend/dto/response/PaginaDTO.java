package com.example.backend.dto.response;

import java.util.List;

public record PaginaDTO<T>(
        List<T> contenido,
        int pagina,
        int tamano,
        long totalElementos,
        long totalPaginas
) {

    // Construye la respuesta y calcula cuántas páginas existen.
    public static <T> PaginaDTO<T> of(
            List<T> datos,
            int pagina,
            int tamano,
            long total
    ) {
        return new PaginaDTO<>(
                datos,
                pagina,
                tamano,
                total,
                (total + tamano - 1) / tamano
        );
    }
}