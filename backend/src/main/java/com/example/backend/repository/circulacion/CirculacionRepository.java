package com.example.backend.repository.circulacion;

import com.example.backend.dto.request.BibliotecaDTO.Prestamo;
import com.example.backend.dto.response.PaginaDTO;
import com.example.backend.repository.SqlRepository;
import com.example.backend.service.Reglas;
import com.example.backend.exception.NegocioException;
import com.example.backend.exception.NegocioException;

import org.springframework.stereotype.Repository;
import com.example.backend.service.RelojService;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Repository
public class CirculacionRepository {

   // Recibe el acceso a datos y el reloj compartido del servidor.
    private final SqlRepository db;
    private final RelojService reloj;

    public CirculacionRepository(
            SqlRepository db,
            RelojService reloj
    ) {
        this.db = db;
        this.reloj = reloj;
    }

    // Consulta un ejemplar y permite bloquearlo durante una transacción.
    /*public Map<String, Object> ejemplar(int id, boolean lock) {
        return db.one(
                """
                SELECT e.*, t.titulo, t.estado AS texto_estado
                FROM ejemplares e
                JOIN textos t USING (codt)
                WHERE e.codinv = ?
                """ + (lock ? " FOR UPDATE OF e" : ""),
                id
        );
    }*/
// Consulta el ejemplar y permite bloquearlo durante una modificación.
public Map<String, Object> ejemplar(int id, boolean lock) {
    return db.oneConMensaje(
            """
            SELECT e.*, t.titulo, t.estado AS texto_estado
            FROM ejemplares e
            JOIN textos t USING (codt)
            WHERE e.codinv = ?
            """ + (lock ? " FOR UPDATE OF e" : ""),
            "EJEMPLAR_NO_ENCONTRADO",
            "No existe un ejemplar con el inventario " + id
                    + ". Actualiza la lista.",
            id
    );
}

    // Comprueba que el texto exista y esté activo.
    /*public void textoActivo(int id) {
        Reglas.exigir(
                db.count(
                        "SELECT count(*) FROM textos WHERE codt = ? AND estado = 1",
                        id
                ) == 1,
                "El texto no existe o está inactivo"
        );
    }*/
   // Distingue un texto inexistente de un texto dado de baja.
public void textoActivo(int id) {
    var texto = db.oneConMensaje(
            "SELECT estado FROM textos WHERE codt = ?",
            "TEXTO_NO_ENCONTRADO",
            "El texto seleccionado no existe. Actualiza la lista.",
            id
    );

    if (Reglas.numero(texto, "estado") != 1) {
        String mensaje = "El texto está de baja. "
                + "Actívalo antes de crear ejemplares.";

        throw new NegocioException(
                409,
                "TEXTO_INACTIVO",
                mensaje,
                Map.of("codt", mensaje)
        );
    }
}

    // Registra una copia física de un texto.
    public void crearEjemplar(int id, int texto) {
        db.update(
                "INSERT INTO ejemplares(codinv, codt) VALUES (?, ?)",
                id, texto
        );
    }

    // Cambia el número de inventario del ejemplar.
    public void renumerar(int id, int nuevo) {
        db.update(
                "UPDATE ejemplares SET codinv = ? WHERE codinv = ?",
                nuevo, id
        );
    }

    // Habilita o da de baja un ejemplar.
    public void estadoEjemplar(int id, int estado) {
        db.update(
                "UPDATE ejemplares SET estado = ? WHERE codinv = ?",
                estado, id
        );
    }

    // Busca ejemplares por texto, estado, disponibilidad o inventario.
    public PaginaDTO<Map<String, Object>> ejemplares(
            Integer texto,
            Integer estado,
            Boolean disponible,
            String q,
            int pagina,
            int tamano
    ) {
        var args = new ArrayList<Object>();
        args.add(Reglas.filtro(q));
        args.add(Reglas.filtro(q));

        String from = """
                FROM ejemplares e
                JOIN textos t USING (codt)
                WHERE (t.titulo ILIKE ? OR CAST(e.codinv AS text) ILIKE ?)
                """;

        if (texto != null) {
            from += " AND e.codt = ?";
            args.add(texto);
        }

        if (estado != null) {
            from += " AND e.estado = ?";
            args.add(estado);
        }

        if (disponible != null) {
            from += " AND e.disponible = ?";
            args.add(disponible);

            if (disponible) {
                from += " AND e.estado = 1 AND t.estado = 1";
            }
        }

        return db.page(
                "SELECT e.*, t.titulo",
                from,
                "ORDER BY t.titulo, e.codinv",
                pagina, tamano, args.toArray()
        );
    }

    // Consulta la cabecera del préstamo y su prestatario.
    /*public Map<String, Object> prestamo(int id, boolean lock) {
        return db.one(
                """
                SELECT m.*, concat_ws(' ', p.nombre, p.ap, p.am) AS prestatario
                FROM mprestamo m
                JOIN personas p USING (codper)
                WHERE m.codp = ?
                """ + (lock ? " FOR UPDATE OF m" : ""),
                id
        );
    }*/
   // Consulta el préstamo y conserva su bloqueo cuando la operación lo requiere.
public Map<String, Object> prestamo(int id, boolean lock) {
    return db.oneConMensaje(
            """
            SELECT m.*, concat_ws(' ', p.nombre, p.ap, p.am) AS prestatario
            FROM mprestamo m
            JOIN personas p USING (codper)
            WHERE m.codp = ?
            """ + (lock ? " FOR UPDATE OF m" : ""),
            "PRESTAMO_NO_ENCONTRADO",
            "El préstamo seleccionado no existe. Actualiza la lista.",
            id
    );
}

    // Consulta la cabecera de una devolución.
    /*public Map<String, Object> devolucion(int id, boolean lock) {
        return db.one(
                "SELECT m.* FROM mdevol m WHERE codd = ?"
                        + (lock ? " FOR UPDATE" : ""),
                id
        );
    }*/
// Consulta la devolución y permite bloquearla durante su anulación.
public Map<String, Object> devolucion(int id, boolean lock) {
    return db.oneConMensaje(
            "SELECT m.* FROM mdevol m WHERE codd = ?"
                    + (lock ? " FOR UPDATE" : ""),
            "DEVOLUCION_NO_ENCONTRADA",
            "La devolución seleccionada no existe. Actualiza la lista.",
            id
    );
}

    // Lista los ejemplares incluidos en un préstamo.
    public List<Map<String, Object>> detallesPrestamo(int id) {
        return db.list(
                """
                SELECT d.*, e.codt, t.titulo
                FROM dprestamo d
                JOIN ejemplares e USING (codinv)
                JOIN textos t USING (codt)
                WHERE d.codp = ?
                ORDER BY d.codinv
                """,
                id
        );
    }

    // Lista los ejemplares incluidos en una devolución.
    public List<Map<String, Object>> detallesDevolucion(int id) {
        return db.list(
                """
                SELECT d.*, e.codt, t.titulo
                FROM ddevol d
                JOIN ejemplares e USING (codinv)
                JOIN textos t USING (codt)
                WHERE d.codd = ?
                ORDER BY d.codinv
                """,
                id
        );
    }

    // Comprueba si un ejemplar sigue pendiente en ese préstamo.
    public boolean pendiente(int prestamo, int ejemplar) {
        return db.count(
                """
                SELECT count(*)
                FROM dprestamo
                WHERE codp = ? AND codinv = ? AND estado = 1
                """,
                prestamo, ejemplar
        ) == 1;
    }

    // Comprueba que el prestatario exista y esté activo.
    /*public void personaActiva(int id) {
        Reglas.exigir(
                db.count(
                        "SELECT count(*) FROM personas WHERE codper = ? AND estado = 1",
                        id
                ) == 1,
                "La persona no existe o está inactiva"
        );
    }*/
// Distingue una persona inexistente de una persona dada de baja.
public void personaActiva(int id) {
    var persona = db.oneConMensaje(
            "SELECT estado FROM personas WHERE codper = ?",
            "PERSONA_NO_ENCONTRADA",
            "La persona seleccionada no existe. Actualiza la lista.",
            id
    );

    if (Reglas.numero(persona, "estado") != 1) {
        String mensaje = "La persona está dada de baja. "
                + "Actívala antes de registrar un préstamo.";

        throw new NegocioException(
                409,
                "PERSONA_INACTIVA",
                mensaje,
                Map.of("codper", mensaje)
        );
    }
}
    // Crea la cabecera usando el login del operador autenticado.
    /*public int crearPrestamo(Prestamo dto, String login) {
        return db.id(
                """
                INSERT INTO mprestamo(fecha, fini, ffin, tipopres, login, codper)
                VALUES (?, ?, ?, ?, ?, ?)
                RETURNING codp
                """,
                dto.fecha() == null ? LocalDateTime.now() : dto.fecha(),
                dto.fini(),
                dto.ffin(),
                dto.tipopres(),
                login,
                dto.codper()
        );
    }*/
    // Guarda la hora del servidor y el operador de la sesión autenticada.
    //CORRECCION PARA LLAMAR LA HORA DESDE EL BACKEND AL FRONDTEND Y NO USAR EL DEL FRONTEND
    public int crearPrestamo(Prestamo dto, String login) {
        return db.id(
                """
                INSERT INTO mprestamo(fecha, fini, ffin, tipopres, login, codper)
                VALUES (?, ?, ?, ?, ?, ?)
                RETURNING codp
                """,
                reloj.ahora().toLocalDateTime(),
                dto.fini(),
                dto.ffin(),
                dto.tipopres(),
                login,
                dto.codper()
        );
    }

    // Agrega un ejemplar al préstamo y activa el trigger de reserva.
    public void prestar(int prestamo, int ejemplar) {
        db.update(
                "INSERT INTO dprestamo(codp, codinv) VALUES (?, ?)",
                prestamo, ejemplar
        );
    }

    // Crea la cabecera de una devolución.
    //METODO SIN JALAR LA FECHA DE FORMA LOCAL EN EL BACKEND SINO DESDE EL FRONTEND 
    /*public int crearDevolucion(int prestamo, String login) {
        return db.id(
                "INSERT INTO mdevol(codp, login) VALUES (?, ?) RETURNING codd",
                prestamo, login
        );
    }*/
   // Registra la devolución con la hora proporcionada por el servidor.
   //CORRECION PARA JALAR LA FECHA 
    public int crearDevolucion(int prestamo, String login) {
        return db.id(
                """
                INSERT INTO mdevol(codp, login, fecha)
                VALUES (?, ?, ?)
                RETURNING codd
                """,
                prestamo,
                login,
                reloj.ahora().toLocalDateTime()
        );
    }

    // Agrega el ejemplar devuelto y activa el trigger de devolución.
    public void devolver(int devolucion, int ejemplar) {
        db.update(
                "INSERT INTO ddevol(codd, codinv) VALUES (?, ?)",
                devolucion, ejemplar
        );
    }

    // Cierra los pendientes y marca el préstamo como anulado.
    public void anularPrestamo(int id) {
        db.update(
                "UPDATE dprestamo SET estado = 0 WHERE codp = ? AND estado = 1",
                id
        );
        db.update("UPDATE mprestamo SET estado = 0 WHERE codp = ?", id);
    }

    // Reactiva un detalle cuando se anula su devolución.
    public void reabrirDetalle(int prestamo, int ejemplar) {
        db.update(
                "UPDATE dprestamo SET estado = 1 WHERE codp = ? AND codinv = ?",
                prestamo, ejemplar
        );
    }

    // Marca la devolución y sus detalles como anulados.
    public void anularDevolucion(int id) {
        db.update("UPDATE ddevol SET estado = 0 WHERE codd = ?", id);
        db.update("UPDATE mdevol SET estado = 0 WHERE codd = ?", id);
    }

    // Obtiene la persona vinculada con una cuenta.
    /*public int personaUsuario(String login) {
        return db.id(
                "SELECT codper FROM usuarios WHERE login = ?",
                login
        );
    }*/
   // Obtiene la persona vinculada con la cuenta autenticada.
public int personaUsuario(String login) {
    var usuario = db.oneConMensaje(
            "SELECT codper FROM usuarios WHERE login = ?",
            "USUARIO_NO_ENCONTRADO",
            "La cuenta ya no está disponible. Vuelve a iniciar sesión.",
            login
    );

    return Reglas.numero(usuario, "codper");
}

    // Busca préstamos y cuenta sus ejemplares pendientes.
    public PaginaDTO<Map<String, Object>> prestamos(
            String q,
            LocalDate desde,
            LocalDate hasta,
            Integer estado,
            Integer persona,
            Boolean pendientes,
            int pagina,
            int tamano
    ) {
        var args = new ArrayList<Object>();
        args.add(Reglas.filtro(q));

        String from = """
                FROM mprestamo m
                JOIN personas p USING (codper)
                WHERE concat_ws(' ', p.nombre, p.ap, p.am) ILIKE ?
                """;

        if (desde != null) {
            from += " AND m.fecha >= ?";
            args.add(desde.atStartOfDay());
        }

        if (hasta != null) {
            from += " AND m.fecha < ?";
            args.add(hasta.plusDays(1).atStartOfDay());
        }

        if (estado != null) {
            from += " AND m.estado = ?";
            args.add(estado);
        }

        if (persona != null) {
            from += " AND m.codper = ?";
            args.add(persona);
        }

        if (pendientes != null) {
            from += " AND " + (pendientes ? "" : "NOT ")
                    + "EXISTS (SELECT 1 FROM dprestamo d"
                    + " WHERE d.codp = m.codp AND d.estado = 1)";
        }

        return db.page(
                """
                SELECT m.*, concat_ws(' ', p.nombre, p.ap, p.am) AS prestatario,
                       (SELECT count(*) FROM dprestamo d
                        WHERE d.codp = m.codp AND d.estado = 1) AS pendientes
                """,
                from,
                "ORDER BY m.fecha DESC, m.codp DESC",
                pagina, tamano, args.toArray()
        );
    }

    // Busca devoluciones por prestatario, fecha y estado.
    public PaginaDTO<Map<String, Object>> devoluciones(
            String q,
            LocalDate desde,
            LocalDate hasta,
            Integer estado,
            int pagina,
            int tamano
    ) {
        var args = new ArrayList<Object>();
        args.add(Reglas.filtro(q));

        String from = """
                FROM mdevol m
                JOIN mprestamo pr USING (codp)
                JOIN personas p USING (codper)
                WHERE concat_ws(' ', p.nombre, p.ap, p.am) ILIKE ?
                """;

        if (desde != null) {
            from += " AND m.fecha >= ?";
            args.add(desde.atStartOfDay());
        }

        if (hasta != null) {
            from += " AND m.fecha < ?";
            args.add(hasta.plusDays(1).atStartOfDay());
        }

        if (estado != null) {
            from += " AND m.estado = ?";
            args.add(estado);
        }

        return db.page(
                """
                SELECT m.*, pr.codper,
                       concat_ws(' ', p.nombre, p.ap, p.am) AS prestatario
                """,
                from,
                "ORDER BY m.fecha DESC, m.codd DESC",
                pagina, tamano, args.toArray()
        );
    }

    // Busca personas activas para seleccionar al prestatario.
    public Object prestatarios(String q, int pagina, int tamano) {
        return db.page(
                "SELECT codper, concat_ws(' ', nombre, ap, am) AS nombre, tipoper",
                """
                FROM personas
                WHERE estado = 1
                  AND concat_ws(' ', nombre, ap, am) ILIKE ?
                """,
                "ORDER BY nombre, codper",
                pagina, tamano, Reglas.filtro(q)
        );
    }
    // Comprueba si el inventario ya pertenece a un ejemplar.
public boolean existeInventario(int inventario) {
    return db.count(
            "SELECT COUNT(*) FROM ejemplares WHERE codinv = ?",
            inventario
    ) > 0;
}
}