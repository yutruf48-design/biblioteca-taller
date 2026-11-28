package com.example.backend.controller.archivos;

import com.example.backend.service.IUsuarioService;
import com.example.backend.service.archivos.ArchivoService;
import com.example.backend.service.archivos.FotoService;

import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Map;

@RestController
public class ArchivoController {

    private final ArchivoService archivos;
    private final FotoService fotos;
    private final IUsuarioService usuarios;

    public ArchivoController(
            ArchivoService archivos,
            FotoService fotos,
            IUsuarioService usuarios
    ) {
        this.archivos = archivos;
        this.fotos = fotos;
        this.usuarios = usuarios;
    }

    // POST: Sube un PDF y devuelve el nombre que se usará en docum.
    @PostMapping(
            value = "/api/archivos/documentos",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    @PreAuthorize("hasAuthority('TEXTOS')")
    @ResponseStatus(HttpStatus.CREATED)
    public Object documento(
            @RequestParam("archivo") MultipartFile archivo
    ) throws IOException {
        return Map.of("docum", archivos.guardar(archivo, true));
    }

    /*/ POST: Sube y asigna una foto a la persona.
    @PostMapping(
            value = "/api/personas/{id}/foto",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    @PreAuthorize("hasAuthority('PERSONAS')")
    public Object foto(
            @PathVariable int id,
            @RequestParam("archivo") MultipartFile archivo
    ) throws IOException {
        return fotos.guardar(id, archivo);
    }*/
   // POST: Permite cambiar la foto propia o gestionar fotos con permiso PERSONAS.
        @PostMapping(
                value = "/api/personas/{id}/foto",
                consumes = MediaType.MULTIPART_FORM_DATA_VALUE
        )
        @PreAuthorize("isAuthenticated()")
        public Object foto(
                @PathVariable int id,
                @RequestParam("archivo") MultipartFile archivo,
                Authentication auth
        ) throws IOException {

        // Comprueba si la cuenta tiene permiso para gestionar otras personas.
        boolean puedeGestionar = auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("PERSONAS"));

        // Sin ese permiso, únicamente puede modificar su propia fotografía.
        if (!puedeGestionar) {
                int idPropio = usuarios.obtenerPorLogin(auth.getName())
                        .persona()
                        .codper();

                if (idPropio != id) {
                throw new AccessDeniedException(
                        "Solo puedes modificar tu propia fotografía"
                );
                }
        }

        // Guarda la imagen usando las validaciones existentes.
        return fotos.guardar(id, archivo);
        }
    // GET: Devuelve la foto propia o una foto consultada con permiso.
    @GetMapping("/api/personas/{id}/foto")
    public ResponseEntity<byte[]> leer(
            @PathVariable int id,
            Authentication auth
    ) throws IOException {
        boolean puedeGestionar = auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("PERSONAS"));

        if (!puedeGestionar
                && usuarios.obtenerPorLogin(auth.getName()).persona().codper() != id) {
            throw new AccessDeniedException("Acceso denegado");
        }

        byte[] bytes = fotos.leer(id);

        MediaType tipo = bytes.length > 0 && bytes[0] == (byte) 137
                ? MediaType.IMAGE_PNG
                : MediaType.IMAGE_JPEG;

        return ResponseEntity.ok()
                .contentType(tipo)
                .cacheControl(CacheControl.noStore())
                .header("X-Content-Type-Options", "nosniff")
                .body(bytes);
    }
}