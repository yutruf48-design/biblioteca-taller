package com.example.backend.controller.catalogo;

import com.example.backend.dto.request.BibliotecaDTO.Nombre;
import com.example.backend.repository.catalogo.CatalogoRepository.Tabla;
import com.example.backend.service.catalogo.CatalogoService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/roles")
@PreAuthorize("hasAuthority('ROLES')")
public class RolController {

    private final CatalogoService service;

    public RolController(CatalogoService service) {
        this.service = service;
    }

    // GET: Lista roles con filtros y paginación.
    @GetMapping
    public Object listar(
            @RequestParam(defaultValue = "") String q,
            @RequestParam(required = false) Integer estado,
            @RequestParam(defaultValue = "0") int pagina,
            @RequestParam(defaultValue = "15") int tamano
    ) {
        return service.listar(Tabla.ROLES, q, estado, pagina, tamano);
    }

    // GET: Consulta un rol por su código.
    @GetMapping("/{id}")
    public Object obtener(@PathVariable int id) {
        return service.obtener(Tabla.ROLES, id);
    }

    // POST: Crea un rol.
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Object crear(@Valid @RequestBody Nombre dto) {
        return service.guardar(
                Tabla.ROLES, null, dto.nombre(), null, null, null, null
        );
    }

    // PUT: Modifica el nombre del rol.
    @PutMapping("/{id}")
    public Object editar(
            @PathVariable int id,
            @Valid @RequestBody Nombre dto
    ) {
        return service.guardar(
                Tabla.ROLES, id, dto.nombre(), null, null, null, null
        );
    }

    // DELETE: Desactiva el rol sin borrar sus asignaciones.
    @DeleteMapping("/{id}")
    public Object baja(@PathVariable int id) {
        return service.estado(Tabla.ROLES, id, 0);
    }

    // PUT: Habilita nuevamente el rol.
    @PutMapping("/{id}/habilitar")
    public Object habilitar(@PathVariable int id) {
        return service.estado(Tabla.ROLES, id, 1);
    }
}