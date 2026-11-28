package com.example.backend.controller.catalogo;

import com.example.backend.dto.request.BibliotecaDTO.Texto;
import com.example.backend.service.catalogo.TextoService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/textos")
@PreAuthorize("hasAuthority('TEXTOS')")
public class TextoController {

    private final TextoService service;

    public TextoController(TextoService service) {
        this.service = service;
    }

    // GET: Busca textos por título, autor y otros filtros.
    @GetMapping
    public Object listar(
            @RequestParam(defaultValue = "") String q,
            @RequestParam(required = false) String autor,
            @RequestParam(required = false) Integer coda,
            @RequestParam(required = false) Integer code,
            @RequestParam(required = false) Integer codtipo,
            @RequestParam(required = false) Integer estado,
            @RequestParam(defaultValue = "0") int pagina,
            @RequestParam(defaultValue = "15") int tamano
    ) {
        return service.listar(
                q, autor, coda, code, codtipo,
                estado, false, pagina, tamano
        );
    }

    // GET: Consulta un texto por su código.
    @GetMapping("/{id}")
    public Object obtener(@PathVariable int id) {
        return service.obtener(id);
    }

    // POST: Crea un texto con sus autores y tipos.
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Object crear(@Valid @RequestBody Texto dto) {
        return service.guardar(null, dto);
    }

    // PUT: Modifica el texto y reemplaza sus relaciones.
    @PutMapping("/{id}")
    public Object editar(
            @PathVariable int id,
            @Valid @RequestBody Texto dto
    ) {
        return service.guardar(id, dto);
    }

    // DELETE: Da de baja el texto sin borrarlo.
    @DeleteMapping("/{id}")
    public Object baja(@PathVariable int id) {
        return service.estado(id, 0);
    }

    // PUT: Habilita nuevamente el texto.
    @PutMapping("/{id}/habilitar")
    public Object habilitar(@PathVariable int id) {
        return service.estado(id, 1);
    }
}