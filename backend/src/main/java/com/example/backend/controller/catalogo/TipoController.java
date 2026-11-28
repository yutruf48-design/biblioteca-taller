package com.example.backend.controller.catalogo;

import com.example.backend.dto.request.BibliotecaDTO.Tipo;
import com.example.backend.repository.catalogo.CatalogoRepository.Tabla;
import com.example.backend.service.catalogo.CatalogoService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/tipos")
@PreAuthorize("hasAuthority('TIPOS')")
public class TipoController {

    private final CatalogoService service;

    public TipoController(CatalogoService service) {
        this.service = service;
    }

    // GET: Lista tipos con filtros y paginación.
    @GetMapping
    public Object listar(
            @RequestParam(defaultValue = "") String q,
            @RequestParam(required = false) Integer estado,
            @RequestParam(defaultValue = "0") int pagina,
            @RequestParam(defaultValue = "10") int tamano
    ) {
        return service.listar(Tabla.TIPOS, q, estado, pagina, tamano);
    }

    // GET: Consulta un tipo por su código.
    @GetMapping("/{id}")
    public Object obtener(@PathVariable int id) {
        return service.obtener(Tabla.TIPOS, id);
    }

    // POST: Crea un tipo físico o digital.
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Object crear(@Valid @RequestBody Tipo dto) {
        return service.guardar(
                Tabla.TIPOS, null, dto.nombre(), null, null, null, dto.sw()
        );
    }

    // PUT: Modifica el nombre y la clasificación del tipo.
    @PutMapping("/{id}")
    public Object editar(
            @PathVariable int id,
            @Valid @RequestBody Tipo dto
    ) {
        return service.guardar(
                Tabla.TIPOS, id, dto.nombre(), null, null, null, dto.sw()
        );
    }

    // DELETE: Da de baja el tipo sin borrarlo.
    @DeleteMapping("/{id}")
    public Object baja(@PathVariable int id) {
        return service.estado(Tabla.TIPOS, id, 0);
    }

    // PUT: Habilita nuevamente el tipo.
    @PutMapping("/{id}/habilitar")
    public Object habilitar(@PathVariable int id) {
        return service.estado(Tabla.TIPOS, id, 1);
    }
}
