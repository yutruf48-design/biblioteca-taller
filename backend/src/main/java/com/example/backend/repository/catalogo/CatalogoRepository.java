package com.example.backend.repository.catalogo;

import com.example.backend.dto.response.PaginaDTO;
import com.example.backend.repository.SqlRepository;
import com.example.backend.service.Reglas;

import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Map;

@Repository
public class CatalogoRepository {

    public enum Tabla {
        AREAS("areas", "coda"),
        EDITORIALES("editoriales", "code"),
        TIPOS("tipos", "codtipo"),
        AUTORES("autores", "coda"),
        ROLES("roles", "codr"),
        MENUS("menus", "codm");

        public final String tabla;
        public final String id;

        Tabla(String tabla, String id) {
            this.tabla = tabla;
            this.id = id;
        }
    }

    private final SqlRepository db;

    public CatalogoRepository(SqlRepository db) {
        this.db = db;
    }

    // Busca registros por nombre y estado con paginación.
    public PaginaDTO<Map<String, Object>> listar(
            Tabla t,
            String q,
            Integer estado,
            int pagina,
            int tamano
    ) {
        String texto = t == Tabla.AUTORES
                ? "concat_ws(' ', nombre, ap, am)"
                : "nombre";

        String from = "FROM " + t.tabla
                + " WHERE " + texto + " ILIKE ?"
                + (estado == null ? "" : " AND estado = " + estado);

        return db.page(
                "SELECT *",
                from,
                "ORDER BY nombre, " + t.id,
                pagina,
                tamano,
                Reglas.filtro(q)
        );
    }

    // Consulta un registro por su identificador.
    /*public Map<String, Object> obtener(Tabla t, int id) {
        return db.one(
                "SELECT * FROM " + t.tabla + " WHERE " + t.id + " = ?",
                id
        );
    }*/
   // Identifica el catálogo al que pertenece el registro que no se encontró.
public Map<String, Object> obtener(Tabla t, int id) {
    String nombre = switch (t) {
        case AREAS -> "El área";
        case EDITORIALES -> "La editorial";
        case TIPOS -> "El tipo de texto";
        case AUTORES -> "El autor";
        case ROLES -> "El rol";
        case MENUS -> "El menú";
    };

    return db.oneConMensaje(
            "SELECT * FROM " + t.tabla + " WHERE " + t.id + " = ?",
            "CATALOGO_NO_ENCONTRADO",
            nombre + " no existe. Actualiza la lista.",
            id
    );
}

    // Inserta o actualiza los campos correspondientes al catálogo.
    public int guardar(
            Tabla t,
            Integer id,
            String nombre,
            String ap,
            String am,
            String genero,
            Integer sw
    ) {
        String extra = t == Tabla.AUTORES
                ? ", ap = ?, am = ?, genero = ?"
                : t == Tabla.TIPOS ? ", sw = ?" : "";

        var args = new ArrayList<Object>();
        args.add(nombre.trim());

        if (t == Tabla.AUTORES) {
            args.add(ap);
            args.add(am);
            args.add(genero);
        }

        if (t == Tabla.TIPOS) {
            args.add(sw);
        }

        if (id != null) {
            args.add(id);

            db.update(
                    "UPDATE " + t.tabla
                            + " SET nombre = ?" + extra
                            + " WHERE " + t.id + " = ?",
                    args.toArray()
            );

            return id;
        }

        String columnas = t == Tabla.AUTORES
                ? ", ap, am, genero"
                : t == Tabla.TIPOS ? ", sw" : "";

        String parametros = String.join(
                ",",
                Collections.nCopies(args.size(), "?")
        );

        return db.id(
                "INSERT INTO " + t.tabla
                        + " (nombre" + columnas + ")"
                        + " VALUES (" + parametros + ")"
                        + " RETURNING " + t.id,
                args.toArray()
        );
    }

    // Cambia el estado sin eliminar el registro.
    public void estado(Tabla t, int id, int estado) {
        db.update(
                "UPDATE " + t.tabla
                        + " SET estado = ? WHERE " + t.id + " = ?",
                estado,
                id
        );
    }

    // Comprueba si un tipo está asociado a textos sin documento.
    public boolean tieneTextosSinDocumento(int id) {
        return db.count(
                """
                SELECT count(*)
                FROM tipotex
                WHERE codtipo = ?
                  AND (docum IS NULL OR docum = '')
                """,
                id
        ) > 0;
    }
    //usada en el examen
    /*public int guardarEditorial(Integer id, String nombre, Integer nivel) {
        if (id == null) {
                return db.id(
                        """
                        INSERT INTO editoriales(nombre, nivel)
                        VALUES (?, ?)
                        RETURNING code
                        """,
                        nombre.trim(), nivel
                );
        }

        db.update(
                """
                UPDATE editoriales
                SET nombre = ?, nivel = ?
                WHERE code = ?
                """,
                nombre.trim(), nivel, id
        );

        return id;
    }*/
}