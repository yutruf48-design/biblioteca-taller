package com.example.backend.repository.administracion;

import com.example.backend.dto.response.PaginaDTO;
import com.example.backend.repository.SqlRepository;
import com.example.backend.service.Reglas;
import com.example.backend.exception.NegocioException;

import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.Map;

@Repository
public class AsignacionRepository {
        // Distingue ausencia y baja sin impedir retirar asignaciones existentes.
private void comprobarAsignacion(
        String tabla,
        String campo,
        Object id,
        boolean exigirActivo,
        String etiqueta
) {
    var fila = db.oneConMensaje(
            "SELECT estado FROM " + tabla + " WHERE " + campo + " = ?",
            "ASIGNACION_REGISTRO_NO_ENCONTRADO",
            etiqueta + " no existe. Actualiza las opciones.",
            id
    );

    if (exigirActivo && Reglas.numero(fila, "estado") != 1) {
        throw new NegocioException(
                409,
                "ASIGNACION_REGISTRO_INACTIVO",
                etiqueta + " está de baja. "
                        + "Actívalo antes de realizar la asignación."
        );
    }
}

    public enum Relacion {
        MENU_PROCESO(
                "menus", "codm",
                "procesos", "codp",
                "mepro"
        ),
        ROL_MENU(
                "roles", "codr",
                "menus", "codm",
                "rolme"
        ),
        USUARIO_ROL(
                "usuarios", "login",
                "roles", "codr",
                "rolusu"
        );

        public final String padre;
        public final String padreId;
        public final String hijo;
        public final String hijoId;
        public final String puente;

        Relacion(
                String padre,
                String padreId,
                String hijo,
                String hijoId,
                String puente
        ) {
            this.padre = padre;
            this.padreId = padreId;
            this.hijo = hijo;
            this.hijoId = hijoId;
            this.puente = puente;
        }
    }

    private final SqlRepository db;

    public AsignacionRepository(SqlRepository db) {
        this.db = db;
    }

    // Comprueba que el registro principal exista y, si corresponde, esté activo.
    /*public void padre(Relacion r, Object id, boolean activo) {
        Reglas.exigir(
                db.count(
                        "SELECT count(*) FROM " + r.padre
                                + " WHERE " + r.padreId + " = ?"
                                + (activo ? " AND estado = 1" : ""),
                        id
                ) == 1,
                "Registro padre inexistente o inactivo"
        );
    }*/
   // Comprueba la cuenta, rol o menú sobre el que se realiza la asignación.
public void padre(Relacion r, Object id, boolean activo) {
    String etiqueta = switch (r) {
        case MENU_PROCESO -> "El menú";
        case ROL_MENU -> "El rol";
        case USUARIO_ROL -> "La cuenta de usuario";
    };

    comprobarAsignacion(
            r.padre,
            r.padreId,
            id,
            activo,
            etiqueta
    );
}

    // Comprueba que el registro relacionado exista y esté disponible para asignarlo.
    /*public void hijo(Relacion r, int id, boolean activo) {
        Reglas.exigir(
                db.count(
                        "SELECT count(*) FROM " + r.hijo
                                + " WHERE " + r.hijoId + " = ?"
                                + (activo ? " AND estado = 1" : ""),
                        id
                ) == 1,
                "Registro relacionado inexistente o inactivo"
        );
    }*/
   // Comprueba el proceso, menú o rol que se desea asignar.
public void hijo(Relacion r, int id, boolean activo) {
    String etiqueta = switch (r) {
        case MENU_PROCESO -> "El proceso";
        case ROL_MENU -> "El menú";
        case USUARIO_ROL -> "El rol";
    };

    comprobarAsignacion(
            r.hijo,
            r.hijoId,
            id,
            activo,
            etiqueta
    );
}

    // Lista las opciones e indica cuáles ya están asignadas.
    public PaginaDTO<Map<String, Object>> listar(
            Relacion r,
            Object id,
            String q,
            Boolean asignado,
            int pagina,
            int tamano
    ) {
        String exists = "EXISTS (SELECT 1 FROM " + r.puente
                + " x WHERE x." + r.hijoId + " = h." + r.hijoId
                + " AND x." + r.padreId + " = ?)";

        var args = new ArrayList<Object>();
        args.add(id);
        args.add(Reglas.filtro(q));

        if (asignado != null) {
            args.add(asignado);
        }

        String from = "FROM (SELECT h.*, " + exists
                + " AS asignado FROM " + r.hijo + " h) v"
                + " WHERE v.nombre ILIKE ?"
                + (asignado == null ? "" : " AND v.asignado = ?");

        return db.page(
                "SELECT v.*",
                from,
                "ORDER BY v.nombre, v." + r.hijoId,
                pagina,
                tamano,
                args.toArray()
        );
    }

    // Agrega o retira una relación sin duplicar asignaciones.
    public void asignar(
            Relacion r,
            Object padre,
            int hijo,
            boolean asignar
    ) {
        if (asignar) {
            db.update(
                    "INSERT INTO " + r.puente
                            + " (" + r.padreId + ", " + r.hijoId + ")"
                            + " VALUES (?, ?) ON CONFLICT DO NOTHING",
                    padre,
                    hijo
            );
        } else {
            db.update(
                    "DELETE FROM " + r.puente
                            + " WHERE " + r.padreId + " = ?"
                            + " AND " + r.hijoId + " = ?",
                    padre,
                    hijo
            );
        }
    }

    // Lista los procesos disponibles para las asignaciones.
    public Object procesos(String q, int pagina, int tamano) {
        return db.page(
                "SELECT codp, nombre, enlace, estado, codigo",
                "FROM procesos WHERE nombre ILIKE ?",
                "ORDER BY nombre, codp",
                pagina,
                tamano,
                Reglas.filtro(q)
        );
    }
}