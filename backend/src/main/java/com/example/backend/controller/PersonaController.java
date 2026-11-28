/*package com.example.backend.controller;

import com.example.backend.model.PersonaE;
import com.example.backend.repository.PersonaRepo;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/personas")
public class PersonaController {

    private final PersonaRepo personaRepo;

    // Inyección de dependencia por constructor (sin necesidad de @Autowired)
    public PersonaController(PersonaRepo personaRepo) {
        this.personaRepo = personaRepo;
    }

    // GET: Obtener todas las personas (http://localhost:8081/api/personas)
    @GetMapping
    public ResponseEntity<List<PersonaE>> listarTodas() {
        List<PersonaE> personas = personaRepo.findAll();
        return ResponseEntity.ok(personas);
    }

    // GET: Obtener persona por ID (http://localhost:8081/api/personas/1)
    @GetMapping("/{id}")
    public ResponseEntity<PersonaE> obtenerPorId(@PathVariable Integer id) {
        return personaRepo.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // POST: Crear nueva persona (http://localhost:8081/api/personas)
    @PostMapping
    public ResponseEntity<PersonaE> crear(@RequestBody PersonaE persona) {
        PersonaE nuevaPersona = personaRepo.save(persona);
        return new ResponseEntity<>(nuevaPersona, HttpStatus.CREATED);
    }
}*/
package com.example.backend.controller;

import com.example.backend.dto.request.BibliotecaDTO.Acceso;
import com.example.backend.dto.request.BibliotecaDTO.Persona;
import com.example.backend.service.IUsuarioService;
import com.example.backend.service.personas.PersonaGestionService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/personas")
public class PersonaController {

    private final PersonaGestionService service;
    private final IUsuarioService usuarios;

    public PersonaController(
            PersonaGestionService service,
            IUsuarioService usuarios
    ) {
        this.service = service;
        this.usuarios = usuarios;
    }

    // GET: Lista personas con filtros y paginación.
    @GetMapping
    @PreAuthorize("hasAuthority('PERSONAS')")
    public Object listar(
            @RequestParam(defaultValue = "") String q,
            @RequestParam(required = false) Integer estado,
            @RequestParam(required = false) String tipoper,
            @RequestParam(defaultValue = "0") int pagina,
            @RequestParam(defaultValue = "15") int tamano
    ) {
        return service.listar(q, estado, tipoper, pagina, tamano);
    }

    // GET: Consulta una persona con permiso o el perfil propio.
    @GetMapping("/{id}")
    public Object obtener(
            @PathVariable int id,
            Authentication auth
    ) {
        boolean puedeGestionar = auth.getAuthorities()
                .stream()
                .anyMatch(a -> a.getAuthority().equals("PERSONAS"));

        if (!puedeGestionar) {
            var persona = usuarios.obtenerPorLogin(auth.getName()).persona();

            if (persona.codper() != id) {
                throw new AccessDeniedException("Acceso denegado");
            }

            return persona;
        }

        return service.obtener(id);
    }

    // POST: Crea una persona sin generar una cuenta de acceso.
    @PostMapping
    @PreAuthorize("hasAuthority('PERSONAS')")
    @ResponseStatus(HttpStatus.CREATED)
    public Object crear(@Valid @RequestBody Persona dto) {
        return service.guardar(null, dto);
    }

    // PUT: Reemplaza los datos editables de una persona.
    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('PERSONAS')")
    public Object editar(
            @PathVariable int id,
            @Valid @RequestBody Persona dto
    ) {
        return service.guardar(id, dto);
    }

    // DELETE: Da de baja a la persona sin eliminarla.
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('PERSONAS')")
    public Object baja(@PathVariable int id) {
        return service.estado(id, 0);
    }

    // PUT: Vuelve a habilitar una persona.
    @PutMapping("/{id}/habilitar")
    @PreAuthorize("hasAuthority('PERSONAS')")
    public Object habilitar(@PathVariable int id) {
        return service.estado(id, 1);
    }

    // POST: Asigna una cuenta a una persona existente.
    @PostMapping("/{id}/acceso")
    @PreAuthorize("hasAuthority('PERSONAS')")
    @ResponseStatus(HttpStatus.CREATED)
    public Object acceso(
            @PathVariable int id,
            @Valid @RequestBody Acceso dto
    ) {
        return service.acceso(id, dto);
    }
}