package com.example.backend.controller.circulacion;

import com.example.backend.dto.request.BibliotecaDTO.Ejemplar;
import com.example.backend.dto.request.BibliotecaDTO.Inventario;
import com.example.backend.service.circulacion.EjemplarService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/ejemplares")  
public class EjemplarController {

    private final EjemplarService service;

    public EjemplarController(EjemplarService service) {
        this.service = service;
    }

    // GET: Lista ejemplares con filtros y paginación.
    @GetMapping
    @PreAuthorize("hasAnyAuthority('EJEMPLARES','PRESTAMOS','DEVOLUCIONES')")
    public Object listar(
            @RequestParam(required = false) Integer codt,
            @RequestParam(required = false) Integer estado,
            @RequestParam(required = false) Boolean disponible,
            @RequestParam(defaultValue = "") String q,
            @RequestParam(defaultValue = "0") int pagina,
            @RequestParam(defaultValue = "10") int tamano
    ) {
        return service.listar(codt, estado, disponible, q, pagina, tamano);
    }

    // GET: Consulta un ejemplar por su inventario.
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('EJEMPLARES','PRESTAMOS','DEVOLUCIONES')")
    public Object obtener(@PathVariable int id) {
        return service.obtener(id);
    }

    // POST: Registra un ejemplar físico.
    @PostMapping
    @PreAuthorize("hasAuthority('EJEMPLARES')")
    @ResponseStatus(HttpStatus.CREATED)
    public Object crear(@Valid @RequestBody Ejemplar dto) {
        return service.crear(dto);
    }

    // PUT: Corrige el número de inventario.
    @PutMapping("/{id}/inventario")
    @PreAuthorize("hasAuthority('EJEMPLARES')")
    public Object editar(
            @PathVariable int id,
            @Valid @RequestBody Inventario dto
    ) {
        return service.renumerar(id, dto.codinv());
    }

    // DELETE: Da de baja un ejemplar disponible.
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('EJEMPLARES')")
    public Object baja(@PathVariable int id) {
        return service.estado(id, 0);
    }

    // PUT: Habilita nuevamente un ejemplar.
    @PutMapping("/{id}/habilitar")
    @PreAuthorize("hasAuthority('EJEMPLARES')")
    public Object habilitar(@PathVariable int id) {
        return service.estado(id, 1);
    }
}