package com.example.backend.controller.catalogo;
//usado en el examen
//import com.example.backend.dto.request.BibliotecaDTO.Editorial;
import com.example.backend.dto.request.BibliotecaDTO.Nombre;
import com.example.backend.repository.catalogo.CatalogoRepository.Tabla;
import com.example.backend.service.catalogo.CatalogoService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/editoriales")
@PreAuthorize("hasAuthority('EDITORIALES')")
public class EditorialController {

    private final CatalogoService service;

    public EditorialController(CatalogoService service) {
        this.service = service;
    }

    // GET: Lista editoriales con filtros y paginación.
    @GetMapping
    public Object listar(
            @RequestParam(defaultValue = "") String q,
            @RequestParam(required = false) Integer estado,
            @RequestParam(defaultValue = "0") int pagina,
            @RequestParam(defaultValue = "10") int tamano
    ) {
        return service.listar(Tabla.EDITORIALES, q, estado, pagina, tamano);
    }

    // GET: Consulta una editorial por su código.
    @GetMapping("/{id}")
    public Object obtener(@PathVariable int id) {
        return service.obtener(Tabla.EDITORIALES, id);
    }

    // POST: Crea una editorial.
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Object crear(@Valid @RequestBody Nombre dto) {
        return service.guardar(
                Tabla.EDITORIALES, null, dto.nombre(), null, null, null, null
        );
    }
    //funcion usada en el examen
    /*@PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Object crear(@Valid @RequestBody Editorial dto) {
        return service.guardarEditorial(
                null, dto.nombre(), dto.nivel()
        );
    }*/
    // PUT: Modifica el nombre de la editorial.
    @PutMapping("/{id}")
    public Object editar(
            @PathVariable int id,
            @Valid @RequestBody Nombre dto
    ) {
        return service.guardar(
                Tabla.EDITORIALES, id, dto.nombre(), null, null, null, null
        );
    }
   //usada en el examend
   /*@PutMapping("/{id}")
    public Object editar(
            @PathVariable int id,
            @Valid @RequestBody Editorial dto
    ) {
        return service.guardarEditorial(
                id, dto.nombre(), dto.nivel()
        );
    }*/

    // DELETE: Da de baja la editorial sin borrarla.
    @DeleteMapping("/{id}")
    public Object baja(@PathVariable int id) {
        return service.estado(Tabla.EDITORIALES, id, 0);
    }

    // PUT: Habilita nuevamente la editorial.
    @PutMapping("/{id}/habilitar")
    public Object habilitar(@PathVariable int id) {
        return service.estado(Tabla.EDITORIALES, id, 1);
    }
}