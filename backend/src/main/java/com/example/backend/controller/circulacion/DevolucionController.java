package com.example.backend.controller.circulacion;

import com.example.backend.dto.request.BibliotecaDTO.Devolucion;
import com.example.backend.service.circulacion.DevolucionService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.time.LocalDate;

@RestController
@RequestMapping("/api/devoluciones")
public class DevolucionController {

    private final DevolucionService service;

    public DevolucionController(DevolucionService service) {
        this.service = service;
    }

    // GET: Busca devoluciones por prestatario, fechas y estado.
    @GetMapping
    @PreAuthorize("hasAnyAuthority('DEVOLUCIONES','ANULAR_DEVOLUCIONES')")
    public Object listar(
            @RequestParam(defaultValue = "") String q,
            @RequestParam(required = false) LocalDate desde,
            @RequestParam(required = false) LocalDate hasta,
            @RequestParam(required = false) Integer estado,
            @RequestParam(defaultValue = "0") int pagina,
            @RequestParam(defaultValue = "15") int tamano
    ) {
        return service.listar(q, desde, hasta, estado, pagina, tamano);
    }

    // GET: Consulta una devolución y sus ejemplares.
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('DEVOLUCIONES','ANULAR_DEVOLUCIONES')")
    public Object obtener(@PathVariable int id) {
        return service.obtener(id);
    }

    // POST: Registra una devolución parcial o completa.
    @PostMapping
    @PreAuthorize("hasAuthority('DEVOLUCIONES')")
    @ResponseStatus(HttpStatus.CREATED)
    public Object crear(
            @Valid @RequestBody Devolucion dto,
            Principal principal
    ) {
        return service.crear(dto, principal.getName());
    }

    // DELETE: Anula la devolución y reabre sus detalles del préstamo.
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('ANULAR_DEVOLUCIONES')")
    public Object anular(@PathVariable int id) {
        return service.anular(id);
    }
}