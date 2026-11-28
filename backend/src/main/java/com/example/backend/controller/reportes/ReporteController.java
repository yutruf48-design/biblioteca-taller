package com.example.backend.controller.reportes;

import com.example.backend.repository.catalogo.CatalogoRepository.Tabla;
import com.example.backend.service.catalogo.CatalogoService;
import com.example.backend.service.catalogo.TextoService;
import com.example.backend.service.circulacion.PrestamoService;
import com.example.backend.service.personas.PersonaGestionService;
import com.example.backend.service.reportes.ReporteService;

import org.springframework.http.CacheControl;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/reportes")
public class ReporteController {

    private final ReporteService reportes;
    private final PersonaGestionService personas;
    private final CatalogoService catalogos;
    private final TextoService textos;
    private final PrestamoService prestamos;

    public ReporteController(
            ReporteService reportes,
            PersonaGestionService personas,
            CatalogoService catalogos,
            TextoService textos,
            PrestamoService prestamos
    ) {
        this.reportes = reportes;
        this.personas = personas;
        this.catalogos = catalogos;
        this.textos = textos;
        this.prestamos = prestamos;
    }

    // Construye una respuesta HTML con las cabeceras del reporte.
    private ResponseEntity<String> html(
            String titulo,
            Map<String, Object> datos
    ) {
        return ResponseEntity.ok()
                .contentType(
                        MediaType.parseMediaType("text/html;charset=UTF-8")
                )
                .cacheControl(CacheControl.noStore())
                .header(
                        "Content-Security-Policy",
                        "default-src 'none'; style-src 'unsafe-inline'"
                )
                .body(reportes.ficha(titulo, datos));
    }

    // GET: Genera la ficha de una persona.
    @GetMapping("/personas/{id}")
    @PreAuthorize("hasAuthority('PERSONAS')")
    public ResponseEntity<String> persona(@PathVariable int id) {
        return html(
                "Ficha de persona",
                personas.obtener(id)
        );
    }

    // GET: Genera la ficha de un autor.
    @GetMapping("/autores/{id}")
    @PreAuthorize("hasAuthority('AUTORES')")
    public ResponseEntity<String> autor(@PathVariable int id) {
        return html(
                "Ficha de autor",
                catalogos.obtener(Tabla.AUTORES, id)
        );
    }

    // GET: Genera la ficha bibliográfica de un texto.
    @GetMapping("/textos/{id}")
    @PreAuthorize("hasAuthority('TEXTOS')")
    public ResponseEntity<String> texto(@PathVariable int id) {
        return html(
                "Ficha bibliográfica",
                textos.obtener(id)
        );
    }

    // GET: Genera el comprobante del préstamo con sus detalles.
    @GetMapping("/prestamos/{id}")
    @PreAuthorize("hasAuthority('PRESTAMOS')")
    public ResponseEntity<String> prestamo(@PathVariable int id) {
        return html(
                "Comprobante de préstamo",
                prestamos.obtener(id)
        );
    }
}