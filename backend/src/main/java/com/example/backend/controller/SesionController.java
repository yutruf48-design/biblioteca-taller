package com.example.backend.controller;

import com.example.backend.repository.PermisoRepository;
import com.example.backend.service.Reglas;

import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.Map;

@RestController
@RequestMapping("/api/sesion")
public class SesionController {

    private final PermisoRepository repo;

    public SesionController(PermisoRepository repo) {
        this.repo = repo;
    }

    // POST: Invalida todos los tokens actuales de esta cuenta.
    @PostMapping("/logout")
    @Transactional
    public Map<String, String> logout(Principal principal) {
        repo.revocar(principal.getName());

        return Map.of(
                "message",
                "Todas las sesiones fueron cerradas"
        );
    }

    // GET: Devuelve los roles activos del usuario conectado.
    @GetMapping("/roles")
    public Object roles(Principal principal) {
        return repo.roles(principal.getName());
    }

    // GET: Devuelve los permisos actuales del usuario conectado.
    @GetMapping("/permisos")
    public Object permisos(Principal principal) {
        return repo.permisos(principal.getName());
    }

    // GET: Devuelve los menús y procesos de un rol del usuario.
    @GetMapping("/roles/{rol}/menus")
    public Object menus(
            @PathVariable int rol,
            Principal principal
    ) {
        Reglas.exigir(
                repo.roles(principal.getName())
                        .stream()
                        .anyMatch(r -> Reglas.numero(r, "codr") == rol),
                "Ese rol no pertenece a tu cuenta activa"
        );

        var menus = repo.menus(principal.getName(), rol);

        menus.forEach(menu ->
                menu.put(
                        "procesos",
                        repo.procesos(Reglas.numero(menu, "codm"))
                )
        );

        return menus;
    }
    @GetMapping("/cantidad-telefonos")
    public long cantidadTelefonos(Principal principal) {
        return repo.cantidadTelefonos(principal.getName());
    }
}