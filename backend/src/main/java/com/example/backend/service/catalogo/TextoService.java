package com.example.backend.service.catalogo;

import com.example.backend.dto.request.BibliotecaDTO.Texto;
import com.example.backend.repository.catalogo.TextoRepository;
import com.example.backend.service.Reglas;
import com.example.backend.service.archivos.ArchivoService;
import com.example.backend.exception.NegocioException;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;

@Service
public class TextoService {

    private final TextoRepository repo;
    private final ArchivoService archivos;

    public TextoService(
            TextoRepository repo,
            ArchivoService archivos
    ) {
        this.repo = repo;
        this.archivos = archivos;
    }

    // Valida el filtro de estado y consulta los textos.
    public Object listar(
            String q,
            String autor,
            Integer area,
            Integer editorial,
            Integer tipo,
            Integer estado,
            boolean publico,
            int pagina,
            int tamano
    ) {
        Reglas.estado(estado);

        return repo.listar(
                q, autor, area, editorial, tipo,
                estado, publico, pagina, tamano
        );
    }

    // Consulta un texto con sus relaciones.
    public Map<String, Object> obtener(int id) {
        return repo.obtener(id);
    }

    // Valida las referencias y guarda el texto completo en una transacción.
    /*@Transactional
    public Object guardar(Integer id, Texto dto) {
        if (id != null) {
            repo.bloquear(id);
        }

        repo.activo("areas", "coda", dto.coda());
        repo.activo("editoriales", "code", dto.code());

        for (int autor : Reglas.ids(dto.autores())) {
            repo.activo("autores", "coda", autor);
        }

        Reglas.exigir(
                dto.tipos().stream()
                        .map(t -> t.codtipo())
                        .distinct()
                        .count() == dto.tipos().size(),
                "No repitas tipos"
        );

        for (var relacion : dto.tipos()) {
            var tipo = repo.tipo(relacion.codtipo());

            Reglas.exigir(
                    Reglas.numero(tipo, "estado") == 1,
                    "El tipo está inactivo"
            );

            if (Reglas.numero(tipo, "sw") == 1) {
                Reglas.exigir(
                        archivos.existePdf(relacion.docum()),
                        "Sube primero el PDF y envía el nombre recibido en docum"
                );
            } else {
                Reglas.exigir(
                        relacion.docum() == null,
                        "Un tipo físico no recibe documento digital"
                );
            }
        }

        return repo.obtener(repo.guardar(id, dto));
    }*/
    // Valida las selecciones y documentos antes de guardar el texto.
@Transactional
public Object guardar(Integer id, Texto dto) {
    if (id != null) {
        repo.bloquear(id);
    }

    // Comprueba las referencias principales.
    repo.activo("areas", "coda", dto.coda());
    repo.activo("editoriales", "code", dto.code());

    // Conserva la validación de autores vacíos, inválidos o repetidos.
    var autores = Reglas.ids(dto.autores());

    for (int autor : autores) {
        repo.activo("autores", "coda", autor);
    }

    // Comprueba que cada tipo aparezca una sola vez.
    long tiposDistintos = dto.tipos().stream()
            .map(t -> t.codtipo())
            .distinct()
            .count();

    if (tiposDistintos != dto.tipos().size()) {
        String mensaje = "No selecciones el mismo tipo de texto más de una vez.";

        throw new NegocioException(
                400,
                "TIPO_REPETIDO",
                mensaje,
                Map.of("tipos", mensaje)
        );
    }

    // Revisa cada tipo y asocia sus errores a la fila del formulario.
    for (int i = 0; i < dto.tipos().size(); i++) {
        var relacion = dto.tipos().get(i);
        var tipo = repo.tipo(relacion.codtipo());

        String campo = "tipos[" + i + "]";

        if (Reglas.numero(tipo, "estado") != 1) {
            String mensaje = "El tipo de texto «" + tipo.get("nombre")
                    + "» está de baja. Selecciona un tipo activo.";

            throw new NegocioException(
                    409,
                    "TIPO_INACTIVO",
                    mensaje,
                    Map.of(campo + ".codtipo", mensaje)
            );
        }

        if (Reglas.numero(tipo, "sw") == 1) {
            // Un tipo digital necesita un documento.
            if (relacion.docum() == null || relacion.docum().isBlank()) {
                String mensaje = "Adjunta un PDF al tipo digital «"
                        + tipo.get("nombre") + "».";

                throw new NegocioException(
                        400,
                        "PDF_OBLIGATORIO",
                        mensaje,
                        Map.of(campo + ".docum", mensaje)
                );
            }

            // Comprueba que el documento indicado esté disponible.
            if (!archivos.existePdf(relacion.docum())) {
                String mensaje = "El PDF del tipo «" + tipo.get("nombre")
                        + "» no está disponible. Vuelve a cargarlo.";

                throw new NegocioException(
                        409,
                        "PDF_NO_DISPONIBLE",
                        mensaje,
                        Map.of(campo + ".docum", mensaje)
                );
            }

        } else if (relacion.docum() != null) {
            // Los tipos físicos continúan guardándose sin documento.
            String mensaje = "El tipo físico «" + tipo.get("nombre")
                    + "» no admite un PDF. Retira el documento de ese tipo.";

            throw new NegocioException(
                    400,
                    "DOCUMENTO_EN_TIPO_FISICO",
                    mensaje,
                    Map.of(campo + ".docum", mensaje)
            );
        }
    }

    return repo.obtener(repo.guardar(id, dto));
}
    // Cambia el estado del texto sin eliminar sus relaciones.
    @Transactional
    public Object estado(int id, int estado) {
        repo.bloquear(id);
        repo.estado(id, estado);

        return repo.obtener(id);
    }

    // Obtiene el nombre de un documento disponible públicamente.
    public String documentoPublico(int texto, int tipo) {
        return repo.documentoPublico(texto, tipo);
    }
}