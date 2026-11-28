package com.example.backend.controller.administracion;

import com.example.backend.service.administracion.AsignacionService;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/procesos")
@PreAuthorize("hasAuthority('ASIGNAR_PROCESOS')")
public class ProcesoController {

    private final AsignacionService service;

    public ProcesoController(AsignacionService service) {
        this.service = service;
    }

    // GET: Lista los procesos programados disponibles para asignar.
    @GetMapping
    public Object listar(
            @RequestParam(defaultValue = "") String q,
            @RequestParam(defaultValue = "0") int pagina,
            @RequestParam(defaultValue = "10") int tamano
    ) {
        return service.procesos(q, pagina, tamano);
    }
}