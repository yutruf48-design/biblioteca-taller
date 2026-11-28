package com.example.backend.controller.catalogo;

import com.example.backend.dto.request.BibliotecaDTO.Autor;
import com.example.backend.repository.catalogo.CatalogoRepository.Tabla;
import com.example.backend.service.catalogo.CatalogoService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/autores")
@PreAuthorize("hasAuthority('AUTORES')")
public class AutorController {

    private final CatalogoService service;

    public AutorController(CatalogoService service) {
        this.service = service;
    }

    // GET: Lista autores con filtros y paginación.
    @GetMapping
    public Object listar(
            @RequestParam(defaultValue = "") String q,
            @RequestParam(required = false) Integer estado,
            @RequestParam(defaultValue = "0") int pagina,
            @RequestParam(defaultValue = "15") int tamano
    ) {
        return service.listar(Tabla.AUTORES, q, estado, pagina, tamano);
    }

    // GET: Consulta un autor por su código.
    @GetMapping("/{id}")
    public Object obtener(@PathVariable int id) {
        return service.obtener(Tabla.AUTORES, id);
    }

    // POST: Crea un autor.
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Object crear(@Valid @RequestBody Autor dto) {
        return service.guardar(
                Tabla.AUTORES,
                null,
                dto.nombre(),
                dto.ap(),
                dto.am(),
                dto.genero(),
                null
        );
    }

    // PUT: Modifica los datos del autor.
    @PutMapping("/{id}")
    public Object editar(
            @PathVariable int id,
            @Valid @RequestBody Autor dto
    ) {
        return service.guardar(
                Tabla.AUTORES,
                id,
                dto.nombre(),
                dto.ap(),
                dto.am(),
                dto.genero(),
                null
        );
    }

    // DELETE: Da de baja el autor sin borrarlo.
    @DeleteMapping("/{id}")
    public Object baja(@PathVariable int id) {
        return service.estado(Tabla.AUTORES, id, 0);
    }

    // PUT: Habilita nuevamente el autor.
    @PutMapping("/{id}/habilitar")
    public Object habilitar(@PathVariable int id) {
        return service.estado(Tabla.AUTORES, id, 1);
    }
}