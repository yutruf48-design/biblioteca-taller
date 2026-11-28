package com.example.backend.controller;

import com.example.backend.service.RelojService;

import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.format.DateTimeFormatter;
import java.util.Map;

// Permite consultar la fecha y hora del servidor desde el frontend.
@RestController
public class RelojController {

    private final RelojService reloj;

    public RelojController(RelojService reloj) {
        this.reloj = reloj;
    }

    // Puede consultarse incluso antes de iniciar sesión.
    @GetMapping("/api/publico/reloj")
    public ResponseEntity<Map<String, String>> consultar() {
        var ahora = reloj.ahora();
        //modificacion
        /*/String saludo = "Infor";
        var datos = Map.of(
        //
                "saludo",saludo,
        //
                "fecha", ahora.toLocalDate().toString(),
                "fechaHora",
                ahora.format(DateTimeFormatter.ISO_OFFSET_DATE_TIME),
                "zona", ahora.getZone().getId()

        );*/
        var datos = Map.of(
        "fecha", ahora.toLocalDate().toString(),
        "fechaHora", ahora.format(DateTimeFormatter.ISO_OFFSET_DATE_TIME),
        "zona", ahora.getZone().getId()
        );

        // Evita reutilizar una respuesta antigua guardada en caché.
        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(datos);
    }
}
