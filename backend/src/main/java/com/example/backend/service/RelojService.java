package com.example.backend.service;

import org.springframework.stereotype.Service;
import java.time.ZoneId;
import java.time.ZonedDateTime;

// Fuente común de fecha y hora para las operaciones de la biblioteca.
@Service
public class RelojService {

    private static final ZoneId ZONA =
            ZoneId.of("America/La_Paz");

    // Obtiene la hora del servidor expresada en la zona de Bolivia.
    public ZonedDateTime ahora() {
        return ZonedDateTime.now(ZONA);
    }
}