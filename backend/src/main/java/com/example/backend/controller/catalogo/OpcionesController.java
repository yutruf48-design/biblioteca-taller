package com.example.backend.controller.catalogo;

import com.example.backend.repository.catalogo.CatalogoRepository.Tabla;
import com.example.backend.service.catalogo.CatalogoService;
import com.example.backend.service.catalogo.TextoService;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.Set;

@RestController
@RequestMapping("/api/opciones")
public class OpcionesController {

    private final CatalogoService catalogos;
    private final TextoService textos;

    public OpcionesController(
            CatalogoService catalogos,
            TextoService textos
    ) {
        this.catalogos = catalogos;
        this.textos = textos;
    }

    // GET: Consulta opciones sin conceder permisos para modificar el catálogo.
    @GetMapping("/{catalogo}")
    public Object opciones(
            @PathVariable String catalogo,
            @RequestParam(defaultValue = "") String q,
            @RequestParam(required = false) Integer estado,
            @RequestParam(defaultValue = "0") int pagina,
            @RequestParam(defaultValue = "10") int tamano,
            Authentication auth
    ) {
        Tabla tabla;
        Set<String> permitidos;

        switch (catalogo) {
            case "areas":
                tabla = Tabla.AREAS;
                permitidos = Set.of("AREAS", "TEXTOS", "EJEMPLARES");
                break;
            case "editoriales":
                tabla = Tabla.EDITORIALES;
                permitidos = Set.of("EDITORIALES", "TEXTOS", "EJEMPLARES");
                break;
            case "tipos":
                tabla = Tabla.TIPOS;
                permitidos = Set.of("TIPOS", "TEXTOS", "EJEMPLARES");
                break;
            case "autores":
                tabla = Tabla.AUTORES;
                permitidos = Set.of("AUTORES", "TEXTOS");
                break;
            case "roles":
                tabla = Tabla.ROLES;
                permitidos = Set.of("ROLES", "ASIGNAR_ROLES", "ASIGNAR_MENUS");
                break;
            case "menus":
                tabla = Tabla.MENUS;
                permitidos = Set.of("MENUS", "ASIGNAR_MENUS", "ASIGNAR_PROCESOS");
                break;
            default:
                throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }

        boolean autorizado = auth.getAuthorities().stream()
                .anyMatch(a -> permitidos.contains(a.getAuthority()));

        if (!autorizado) {
            throw new AccessDeniedException("Acceso denegado");
        }

        return catalogos.listar(tabla, q, estado, pagina, tamano);
    }

    // GET: Consulta textos para los selectores de los módulos autorizados.
    @GetMapping("/textos")
    @PreAuthorize("hasAnyAuthority('TEXTOS','EJEMPLARES','PRESTAMOS')")
    public Object textos(
            @RequestParam(defaultValue = "") String q,
            @RequestParam(required = false) String autor,
            @RequestParam(required = false) Integer coda,
            @RequestParam(required = false) Integer code,
            @RequestParam(required = false) Integer codtipo,
            @RequestParam(required = false) Integer estado,
            @RequestParam(defaultValue = "0") int pagina,
            @RequestParam(defaultValue = "15") int tamano
    ) {
        return textos.listar(
                q, autor, coda, code, codtipo,
                estado, false, pagina, tamano
        );
    }
}