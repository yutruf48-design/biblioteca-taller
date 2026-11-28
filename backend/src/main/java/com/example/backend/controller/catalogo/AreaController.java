package com.example.backend.controller.catalogo;

import com.example.backend.dto.request.BibliotecaDTO.Nombre;
import com.example.backend.repository.catalogo.CatalogoRepository.Tabla;
import com.example.backend.service.catalogo.CatalogoService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/areas")
@PreAuthorize("hasAuthority('AREAS')")
public class AreaController {

    private final CatalogoService service;

    public AreaController(CatalogoService service) {
        this.service = service;
    }

    // GET: Lista áreas con filtros y paginación.
    @GetMapping
    public Object listar(
            @RequestParam(defaultValue = "") String q,
            @RequestParam(required = false) Integer estado,
            @RequestParam(defaultValue = "0") int pagina,
            @RequestParam(defaultValue = "10") int tamano
    ) {
        return service.listar(Tabla.AREAS, q, estado, pagina, tamano);
    }

    // GET: Consulta un área por su código.
    @GetMapping("/{id}")
    public Object obtener(@PathVariable int id) {
        return service.obtener(Tabla.AREAS, id);
    }

    // POST: Crea un área.
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Object crear(@Valid @RequestBody Nombre dto) {
        return service.guardar(
                Tabla.AREAS, null, dto.nombre(), null, null, null, null
        );
    }

    // PUT: Modifica el nombre del área.
    @PutMapping("/{id}")
    public Object editar(
            @PathVariable int id,
            @Valid @RequestBody Nombre dto
    ) {
        return service.guardar(
                Tabla.AREAS, id, dto.nombre(), null, null, null, null
        );
    }

    // DELETE: Da de baja el área sin borrarla.
    @DeleteMapping("/{id}")
    public Object baja(@PathVariable int id) {
        return service.estado(Tabla.AREAS, id, 0);
    }

    // PUT: Habilita nuevamente el área.
    @PutMapping("/{id}/habilitar")
    public Object habilitar(@PathVariable int id) {
        return service.estado(Tabla.AREAS, id, 1);
    }
}
