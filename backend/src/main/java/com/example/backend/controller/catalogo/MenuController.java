package com.example.backend.controller.catalogo;

import com.example.backend.dto.request.BibliotecaDTO.Nombre;
import com.example.backend.repository.catalogo.CatalogoRepository.Tabla;
import com.example.backend.service.catalogo.CatalogoService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/menus")
@PreAuthorize("hasAuthority('MENUS')")
public class MenuController {

    private final CatalogoService service;

    public MenuController(CatalogoService service) {
        this.service = service;
    }

    // GET: Lista menús con filtros y paginación.
    @GetMapping
    public Object listar(
            @RequestParam(defaultValue = "") String q,
            @RequestParam(required = false) Integer estado,
            @RequestParam(defaultValue = "0") int pagina,
            @RequestParam(defaultValue = "10") int tamano
    ) {
        return service.listar(Tabla.MENUS, q, estado, pagina, tamano);
    }

    // GET: Consulta un menú por su código.
    @GetMapping("/{id}")
    public Object obtener(@PathVariable int id) {
        return service.obtener(Tabla.MENUS, id);
    }

    // POST: Crea un menú.
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Object crear(@Valid @RequestBody Nombre dto) {
        return service.guardar(
                Tabla.MENUS, null, dto.nombre(), null, null, null, null
        );
    }

    // PUT: Modifica el nombre del menú.
    @PutMapping("/{id}")
    public Object editar(
            @PathVariable int id,
            @Valid @RequestBody Nombre dto
    ) {
        return service.guardar(
                Tabla.MENUS, id, dto.nombre(), null, null, null, null
        );
    }

    // DELETE: Desactiva el menú sin borrar sus asignaciones.
    @DeleteMapping("/{id}")
    public Object baja(@PathVariable int id) {
        return service.estado(Tabla.MENUS, id, 0);
    }

    // PUT: Habilita nuevamente el menú.
    @PutMapping("/{id}/habilitar")
    public Object habilitar(@PathVariable int id) {
        return service.estado(Tabla.MENUS, id, 1);
    }
}