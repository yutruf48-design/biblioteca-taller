package com.example.backend.controller.circulacion;

import com.example.backend.dto.request.BibliotecaDTO.Prestamo;
import com.example.backend.service.circulacion.PrestamoService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.time.LocalDate;

@RestController
@RequestMapping("/api/prestamos")
public class PrestamoController {

    private final PrestamoService service;

    public PrestamoController(PrestamoService service) {
        this.service = service;
    }

    // GET: Busca préstamos por prestatario, fechas, estado y pendientes.
    @GetMapping
    @PreAuthorize("hasAnyAuthority('PRESTAMOS','DEVOLUCIONES','ANULAR_DEVOLUCIONES')")
    public Object listar(
            @RequestParam(defaultValue = "") String q,
            @RequestParam(required = false) LocalDate desde,
            @RequestParam(required = false) LocalDate hasta,
            @RequestParam(required = false) Integer estado,
            @RequestParam(required = false) Boolean pendientes,
            @RequestParam(defaultValue = "0") int pagina,
            @RequestParam(defaultValue = "15") int tamano
    ) {
        return service.listar(
                q, desde, hasta, estado, pendientes, pagina, tamano
        );
    }

    // GET: Consulta la cabecera y los detalles del préstamo.
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('PRESTAMOS','DEVOLUCIONES','ANULAR_DEVOLUCIONES')")
    public Object obtener(@PathVariable int id) {
        return service.obtener(id);
    }

    // POST: Registra un préstamo con el operador obtenido del token.
    @PostMapping
    @PreAuthorize("hasAuthority('PRESTAMOS')")
    @ResponseStatus(HttpStatus.CREATED)
    public Object crear(
            @Valid @RequestBody Prestamo dto,
            Principal principal
    ) {
        return service.crear(dto, principal.getName());
    }

    // DELETE: Anula el préstamo sin eliminar su historial.
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('PRESTAMOS')")
    public Object anular(@PathVariable int id) {
        return service.anular(id);
    }

    // GET: Lista únicamente los préstamos del usuario conectado.
    @GetMapping("/mis-prestamos")
    public Object propios(
            Principal principal,
            @RequestParam(defaultValue = "0") int pagina,
            @RequestParam(defaultValue = "15") int tamano
    ) {
        return service.propios(principal.getName(), pagina, tamano);
    }

    // GET: Consulta un préstamo que pertenece al usuario conectado.
    @GetMapping("/mis-prestamos/{id}")
    public Object propio(
            @PathVariable int id,
            Principal principal
    ) {
        return service.propio(id, principal.getName());
    }

    // GET: Busca personas activas para registrar un préstamo.
    @GetMapping("/prestatarios")
    @PreAuthorize("hasAuthority('PRESTAMOS')")
    public Object personas(
            @RequestParam(defaultValue = "") String q,
            @RequestParam(defaultValue = "0") int pagina,
            @RequestParam(defaultValue = "15") int tamano
    ) {
        return service.prestatarios(q, pagina, tamano);
    }
}