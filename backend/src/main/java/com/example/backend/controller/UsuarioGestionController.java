package com.example.backend.controller;

import com.example.backend.dto.request.BibliotecaDTO.Clave;
import com.example.backend.dto.request.BibliotecaDTO.Estado;
import com.example.backend.service.personas.PersonaGestionService;

import jakarta.validation.Valid;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/gestion-usuarios")
public class UsuarioGestionController {

    private final PersonaGestionService service;

    public UsuarioGestionController(PersonaGestionService service) {
        this.service = service;
    }

    // GET: Busca usuarios sin mostrar sus contraseñas.
    @GetMapping
    @PreAuthorize("hasAnyAuthority('PERSONAS','ASIGNAR_ROLES')")
    public Object listar(
            @RequestParam(defaultValue = "") String q,
            @RequestParam(defaultValue = "0") int pagina,
            @RequestParam(defaultValue = "10") int tamano
    ) {
        return service.usuarios(q, pagina, tamano);
    }

    // PUT: Restablece la contraseña de una cuenta.
    @PutMapping("/{login}/clave")
    @PreAuthorize("hasAuthority('PERSONAS')")
    public Object clave(
            @PathVariable String login,
            @Valid @RequestBody Clave dto
    ) {
        return service.clave(login, dto);
    }

    // PUT: Habilita o deshabilita una cuenta.
    @PutMapping("/{login}/estado")
    @PreAuthorize("hasAuthority('PERSONAS')")
    public Object estado(
            @PathVariable String login,
            @Valid @RequestBody Estado dto
    ) {
        return service.estadoUsuario(login, dto.estado());
    }
}