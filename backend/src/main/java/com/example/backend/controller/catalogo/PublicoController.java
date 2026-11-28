package com.example.backend.controller.catalogo;

import com.example.backend.repository.catalogo.CatalogoRepository.Tabla;
import com.example.backend.service.archivos.ArchivoService;
import com.example.backend.service.catalogo.CatalogoService;
import com.example.backend.service.catalogo.TextoService;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;

@RestController
@RequestMapping("/api/publico")
public class PublicoController {

    private final TextoService service;
    private final ArchivoService archivos;
    private final CatalogoService catalogos;

    public PublicoController(
            TextoService service,
            ArchivoService archivos,
            CatalogoService catalogos
    ) {
        this.service = service;
        this.archivos = archivos;
        this.catalogos = catalogos;
    }

    // GET: Busca textos digitales activos disponibles al público.
    @GetMapping("/textos")
    public Object listar(
            @RequestParam(defaultValue = "") String q,
            @RequestParam(required = false) String autor,
            @RequestParam(required = false) Integer coda,
            @RequestParam(required = false) Integer code,
            @RequestParam(required = false) Integer codtipo,
            @RequestParam(defaultValue = "0") int pagina,
            @RequestParam(defaultValue = "15") int tamano
    ) {
        return service.listar(
                q, autor, coda, code, codtipo,
                1, true, pagina, tamano
        );
    }

    // GET: Devuelve el PDF de un texto digital habilitado.
    @GetMapping("/textos/{texto}/documentos/{tipo}")
    public ResponseEntity<byte[]> pdf(
            @PathVariable int texto,
            @PathVariable int tipo
    ) throws IOException {
        String nombre = service.documentoPublico(texto, tipo);

        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header("Content-Disposition", "inline; filename=documento.pdf")
                .header("Content-Security-Policy", "sandbox")
                .header("X-Content-Type-Options", "nosniff")
                .body(archivos.leer(nombre, true));
    }

    // GET: Devuelve catálogos activos para los filtros públicos.
    @GetMapping("/opciones/{catalogo}")
    public Object opciones(
            @PathVariable String catalogo,
            @RequestParam(defaultValue = "") String q,
            @RequestParam(defaultValue = "0") int pagina,
            @RequestParam(defaultValue = "100") int tamano
    ) {
        Tabla tabla = switch (catalogo) {
            case "areas" -> Tabla.AREAS;
            case "editoriales" -> Tabla.EDITORIALES;
            case "tipos" -> Tabla.TIPOS;
            default -> throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        };

        return catalogos.listar(tabla, q, 1, pagina, tamano);
    }
}