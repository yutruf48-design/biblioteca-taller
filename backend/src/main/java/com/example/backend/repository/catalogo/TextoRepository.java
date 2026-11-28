package com.example.backend.repository.catalogo;

import com.example.backend.dto.request.BibliotecaDTO.Texto;
import com.example.backend.dto.response.PaginaDTO;
import com.example.backend.exception.NegocioException;
import com.example.backend.repository.SqlRepository;
import com.example.backend.service.Reglas;

import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Map;

@Repository
public class TextoRepository {

    private final SqlRepository db;

    public TextoRepository(SqlRepository db) {
        this.db = db;
    }

    // Busca textos con filtros para la gestión interna o la consulta pública.
    public PaginaDTO<Map<String, Object>> listar(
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
        var args = new ArrayList<Object>();
        String where = " WHERE t.titulo ILIKE ?";
        args.add(Reglas.filtro(q));

        if (!publico) {
            where = """
                     WHERE (
                         t.titulo ILIKE ?
                         OR EXISTS (
                             SELECT 1
                             FROM escriben es
                             JOIN autores au USING (coda)
                             WHERE es.codt = t.codt
                               AND concat_ws(' ', au.nombre, au.ap, au.am) ILIKE ?
                         )
                     )
                    """;
            args.add(Reglas.filtro(q));
        }

        if (autor != null && !autor.isBlank()) {
            where += """
                     AND EXISTS (
                         SELECT 1
                         FROM escriben es
                         JOIN autores au USING (coda)
                         WHERE es.codt = t.codt
                           AND concat_ws(' ', au.nombre, au.ap, au.am) ILIKE ?
                     )
                    """;
            args.add(Reglas.filtro(autor));
        }

        if (area != null) {
            where += " AND t.coda = ?";
            args.add(area);
        }

        if (editorial != null) {
            where += " AND t.code = ?";
            args.add(editorial);
        }

        if (tipo != null) {
            where += """
                     AND EXISTS (
                         SELECT 1
                         FROM tipotex tt
                         JOIN tipos ti USING (codtipo)
                         WHERE tt.codt = t.codt AND tt.codtipo = ?
                    """
                    + (publico
                    ? " AND ti.estado = 1 AND ti.sw = 1 AND tt.docum IS NOT NULL"
                    : "")
                    + ")";
            args.add(tipo);
        }

        if (estado != null) {
            where += " AND t.estado = ?";
            args.add(estado);
        }

        if (publico) {
            where += """
                     AND t.estado = 1
                     AND a.estado = 1
                     AND e.estado = 1
                     AND EXISTS (
                         SELECT 1
                         FROM tipotex tt
                         JOIN tipos ti USING (codtipo)
                         WHERE tt.codt = t.codt
                           AND ti.estado = 1
                           AND ti.sw = 1
                           AND tt.docum IS NOT NULL
                     )
                    """;
        }

        var result = db.page(
                "SELECT t.*, a.nombre AS area, e.nombre AS editorial",
                """
                FROM textos t
                JOIN areas a ON a.coda = t.coda
                JOIN editoriales e ON e.code = t.code
                """ + where,
                "ORDER BY t.titulo, t.codt",
                pagina,
                tamano,
                args.toArray()
        );

        result.contenido().forEach(row -> relaciones(row, publico));

        return result;
    }

    // Consulta un texto e incorpora sus autores y tipos.
    /*public Map<String, Object> obtener(int id) {
        var texto = db.one(
                """
                SELECT t.*, a.nombre AS area, e.nombre AS editorial
                FROM textos t
                JOIN areas a ON a.coda = t.coda
                JOIN editoriales e ON e.code = t.code
                WHERE t.codt = ?
                """,
                id
        );

        relaciones(texto, false);
        return texto;
    }*/
   // Consulta un texto y añade sus autores y tipos.
public Map<String, Object> obtener(int id) {
    var texto = db.oneConMensaje(
            """
            SELECT t.*, a.nombre AS area, e.nombre AS editorial
            FROM textos t
            JOIN areas a ON a.coda = t.coda
            JOIN editoriales e ON e.code = t.code
            WHERE t.codt = ?
            """,
            "TEXTO_NO_ENCONTRADO",
            "El texto seleccionado no existe. Actualiza la lista.",
            id
    );

    relaciones(texto, false);

    return texto;
}

    // Agrega las listas de autores y tipos a la respuesta.
    private void relaciones(Map<String, Object> texto, boolean publico) {
        int id = Reglas.numero(texto, "codt");

        texto.put(
                "autores",
                db.list(
                        """
                        SELECT a.*
                        FROM autores a
                        JOIN escriben e USING (coda)
                        WHERE e.codt = ?
                        ORDER BY a.nombre, a.coda
                        """,
                        id
                )
        );

        texto.put(
                "tipos",
                db.list(
                        """
                        SELECT ti.*, tt.docum
                        FROM tipos ti
                        JOIN tipotex tt USING (codtipo)
                        WHERE tt.codt = ?
                        """
                                + (publico
                                ? " AND ti.estado = 1 AND ti.sw = 1 AND tt.docum IS NOT NULL"
                                : "")
                                + " ORDER BY ti.nombre, ti.codtipo",
                        id
                )
        );
    }

    // Bloquea el texto durante una modificación transaccional.
    public void bloquear(int id) {
        db.one(
                "SELECT codt FROM textos WHERE codt = ? FOR UPDATE",
                id
        );
    }

    // Comprueba que una referencia elegida esté activa.
    /*public void activo(String tabla, String campo, int id) {
        Reglas.exigir(
                db.count(
                        "SELECT count(*) FROM " + tabla
                                + " WHERE " + campo + " = ? AND estado = 1",
                        id
                ) == 1,
                "Selecciona un registro activo en " + tabla
        );
    }*/
// Distingue entre una selección inexistente y una selección dada de baja.
public void activo(String tabla, String campo, int id) {
    String etiqueta;
    String clave;
    String codigo;

    // Admite únicamente las referencias que utiliza el formulario de textos.
    switch (tabla + "." + campo) {
        case "areas.coda" -> {
            etiqueta = "El área";
            clave = "coda";
            codigo = "AREA";
        }

        case "editoriales.code" -> {
            etiqueta = "La editorial";
            clave = "code";
            codigo = "EDITORIAL";
        }

        case "autores.coda" -> {
            etiqueta = "El autor";
            clave = "autores";
            codigo = "AUTOR";
        }

        default -> throw new IllegalArgumentException(
                "Referencia de catálogo no permitida"
        );
    }

    var fila = db.oneConMensaje(
            "SELECT estado FROM " + tabla + " WHERE " + campo + " = ?",
            codigo + "_NO_ENCONTRADO",
            etiqueta + " de la selección no existe. Actualiza las opciones.",
            id
    );

    if (Reglas.numero(fila, "estado") != 1) {
        String mensaje = etiqueta + " de la selección está de baja. "
                + "Selecciona una opción activa.";

        throw new NegocioException(
                409,
                codigo + "_INACTIVO",
                mensaje,
                Map.of(clave, mensaje)
        );
    }
}
    // Consulta la configuración de un tipo.
    /*public Map<String, Object> tipo(int id) {
        return db.one(
                "SELECT * FROM tipos WHERE codtipo = ?",
                id
        );
    }*/
   // Consulta la configuración de un tipo y explica cuando ya no existe.
public Map<String, Object> tipo(int id) {
    return db.oneConMensaje(
            "SELECT * FROM tipos WHERE codtipo = ?",
            "TIPO_NO_ENCONTRADO",
            "Uno de los tipos de texto seleccionados no existe. "
                    + "Actualiza las opciones.",
            id
    );
}

    // Guarda el texto y reemplaza sus relaciones con autores y tipos.
    public int guardar(Integer id, Texto dto) {
        Object[] args = {
                dto.titulo().trim(),
                dto.resumen(),
                dto.isbn(),
                dto.edicion(),
                dto.fechapub(),
                dto.coda(),
                dto.code()
        };

        if (id == null) {
            id = db.id(
                    """
                    INSERT INTO textos(
                        titulo, resumen, isbn, edicion, fechapub, coda, code
                    )
                    VALUES (?, ?, ?, ?, ?, ?, ?)
                    RETURNING codt
                    """,
                    args
            );
        } else {
            var parametros = new ArrayList<>(Arrays.asList(args));
            parametros.add(id);

            db.update(
                    """
                    UPDATE textos
                    SET titulo = ?, resumen = ?, isbn = ?, edicion = ?,
                        fechapub = ?, coda = ?, code = ?
                    WHERE codt = ?
                    """,
                    parametros.toArray()
            );
        }

        db.update("DELETE FROM escriben WHERE codt = ?", id);

        for (int autor : dto.autores()) {
            db.update(
                    "INSERT INTO escriben(codt, coda) VALUES (?, ?)",
                    id,
                    autor
            );
        }

        db.update("DELETE FROM tipotex WHERE codt = ?", id);

        for (var tipo : dto.tipos()) {
            db.update(
                    "INSERT INTO tipotex(codt, codtipo, docum) VALUES (?, ?, ?)",
                    id,
                    tipo.codtipo(),
                    tipo.docum()
            );
        }

        return id;
    }

    // Activa o desactiva el texto sin eliminarlo.
    public void estado(int id, int estado) {
        db.update(
                "UPDATE textos SET estado = ? WHERE codt = ?",
                estado,
                id
        );
    }

    // Obtiene un documento cuya publicación sigue habilitada.
    /*public String documentoPublico(int texto, int tipo) {
        return (String) db.one(
                """
                SELECT tt.docum
                FROM tipotex tt
                JOIN textos t USING (codt)
                JOIN tipos ti USING (codtipo)
                JOIN areas a ON a.coda = t.coda
                JOIN editoriales e ON e.code = t.code
                WHERE tt.codt = ?
                  AND tt.codtipo = ?
                  AND t.estado = 1
                  AND ti.estado = 1
                  AND ti.sw = 1
                  AND a.estado = 1
                  AND e.estado = 1
                  AND tt.docum IS NOT NULL
                """,
                texto,
                tipo
        ).get("docum");
    }*/
   // Obtiene un documento cuya publicación sigue habilitada.
public String documentoPublico(int texto, int tipo) {
    var documento = db.oneConMensaje(
            """
            SELECT tt.docum
            FROM tipotex tt
            JOIN textos t USING (codt)
            JOIN tipos ti USING (codtipo)
            JOIN areas a ON a.coda = t.coda
            JOIN editoriales e ON e.code = t.code
            WHERE tt.codt = ?
              AND tt.codtipo = ?
              AND t.estado = 1
              AND ti.estado = 1
              AND ti.sw = 1
              AND a.estado = 1
              AND e.estado = 1
              AND tt.docum IS NOT NULL
            """,
            "DOCUMENTO_NO_DISPONIBLE",
            "Este documento no está disponible para consulta. Actualiza el catálogo.",
            texto,
            tipo
    );

    return (String) documento.get("docum");
}
}