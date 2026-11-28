package com.example.backend.controller.administracion;

import com.example.backend.repository.administracion.AsignacionRepository.Relacion;
import com.example.backend.service.administracion.AsignacionService;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/asignaciones")
public class AsignacionController {

    private final AsignacionService service;

    public AsignacionController(AsignacionService service) {
        this.service = service;
    }

    // GET: Lista procesos e indica cuáles pertenecen al menú.
    @GetMapping("/menus/{padre}/procesos")
    @PreAuthorize("hasAuthority('ASIGNAR_PROCESOS')")
    public Object procesos(
            @PathVariable int padre,
            @RequestParam(defaultValue = "") String q,
            @RequestParam(required = false) Boolean asignado,
            @RequestParam(defaultValue = "0") int pagina,
            @RequestParam(defaultValue = "10") int tamano
    ) {
        return service.listar(
                Relacion.MENU_PROCESO,
                padre, q, asignado, pagina, tamano
        );
    }

    // PUT: Asigna un proceso a un menú.
    @PutMapping("/menus/{padre}/procesos/{hijo}")
    @PreAuthorize("hasAuthority('ASIGNAR_PROCESOS')")
    public Object asignarProcesos(
            @PathVariable int padre,
            @PathVariable int hijo
    ) {
        return service.asignar(
                Relacion.MENU_PROCESO, padre, hijo, true
        );
    }

    // DELETE: Retira un proceso de un menú.
    @DeleteMapping("/menus/{padre}/procesos/{hijo}")
    @PreAuthorize("hasAuthority('ASIGNAR_PROCESOS')")
    public Object quitarProcesos(
            @PathVariable int padre,
            @PathVariable int hijo
    ) {
        return service.asignar(
                Relacion.MENU_PROCESO, padre, hijo, false
        );
    }

    // GET: Lista menús e indica cuáles pertenecen al rol.
    @GetMapping("/roles/{padre}/menus")
    @PreAuthorize("hasAuthority('ASIGNAR_MENUS')")
    public Object menus(
            @PathVariable int padre,
            @RequestParam(defaultValue = "") String q,
            @RequestParam(required = false) Boolean asignado,
            @RequestParam(defaultValue = "0") int pagina,
            @RequestParam(defaultValue = "10") int tamano
    ) {
        return service.listar(
                Relacion.ROL_MENU,
                padre, q, asignado, pagina, tamano
        );
    }

    // PUT: Asigna un menú a un rol.
    @PutMapping("/roles/{padre}/menus/{hijo}")
    @PreAuthorize("hasAuthority('ASIGNAR_MENUS')")
    public Object asignarMenus(
            @PathVariable int padre,
            @PathVariable int hijo
    ) {
        return service.asignar(
                Relacion.ROL_MENU, padre, hijo, true
        );
    }

    // DELETE: Retira un menú de un rol.
    @DeleteMapping("/roles/{padre}/menus/{hijo}")
    @PreAuthorize("hasAuthority('ASIGNAR_MENUS')")
    public Object quitarMenus(
            @PathVariable int padre,
            @PathVariable int hijo
    ) {
        return service.asignar(
                Relacion.ROL_MENU, padre, hijo, false
        );
    }

    // GET: Lista roles e indica cuáles tiene asignados el usuario.
    @GetMapping("/usuarios/{padre}/roles")
    @PreAuthorize("hasAuthority('ASIGNAR_ROLES')")
    public Object roles(
            @PathVariable String padre,
            @RequestParam(defaultValue = "") String q,
            @RequestParam(required = false) Boolean asignado,
            @RequestParam(defaultValue = "0") int pagina,
            @RequestParam(defaultValue = "10") int tamano
    ) {
        return service.listar(
                Relacion.USUARIO_ROL,
                padre, q, asignado, pagina, tamano
        );
    }

    // PUT: Asigna un rol al usuario identificado por su login.
    @PutMapping("/usuarios/{padre}/roles/{hijo}")
    @PreAuthorize("hasAuthority('ASIGNAR_ROLES')")
    public Object asignarRoles(
            @PathVariable String padre,
            @PathVariable int hijo
    ) {
        return service.asignar(
                Relacion.USUARIO_ROL, padre, hijo, true
        );
    }

    // DELETE: Retira un rol del usuario.
    @DeleteMapping("/usuarios/{padre}/roles/{hijo}")
    @PreAuthorize("hasAuthority('ASIGNAR_ROLES')")
    public Object quitarRoles(
            @PathVariable String padre,
            @PathVariable int hijo
    ) {
        return service.asignar(
                Relacion.USUARIO_ROL, padre, hijo, false
        );
    }
}