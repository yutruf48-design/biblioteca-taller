package com.example.backend.repository.personas;

import com.example.backend.dto.request.BibliotecaDTO.Persona;
import com.example.backend.dto.response.PaginaDTO;
import com.example.backend.repository.SqlRepository;
import com.example.backend.service.Reglas;
import com.example.backend.exception.NegocioException;

import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.Map;

@Repository
public class PersonaGestionRepository {

    private final SqlRepository db;

    public PersonaGestionRepository(SqlRepository db) {
        this.db = db;
    }

    // Busca personas por nombre, estado y tipo, con paginación.
    public PaginaDTO<Map<String, Object>> listar(
            String q,
            Integer estado,
            String tipo,
            int pagina,
            int tamano
    ) {
        var args = new ArrayList<Object>();
        args.add(Reglas.filtro(q));

        String from = """
                FROM personas p
                LEFT JOIN usuarios u USING (codper)
                WHERE concat_ws(' ', p.nombre, p.ap, p.am) ILIKE ?
                """;

        if (estado != null) {
            from += " AND p.estado = ?";
            args.add(estado);
        }

        if (tipo != null && !tipo.isBlank()) {
            from += " AND p.tipoper = ?";
            args.add(tipo);
        }

        return db.page(
                "SELECT p.*, u.login, (u.login IS NOT NULL) AS tiene_acceso",
                from,
                "ORDER BY p.nombre, p.codper",
                pagina,
                tamano,
                args.toArray()
        );
    }

    // Obtiene una persona junto con su CI, teléfonos y cuenta.
    /*public Map<String, Object> obtener(int id) {
        var persona = db.one(
                """
                SELECT p.*, d.ci, u.login, u.estado AS usuario_estado
                FROM personas p
                LEFT JOIN datos d USING (codper)
                LEFT JOIN usuarios u USING (codper)
                WHERE p.codper = ?
                """,
                id
        );

        persona.put(
                "telefonos",
                db.list(
                        """
                        SELECT numero
                        FROM telefonos
                        WHERE codper = ?
                        ORDER BY id_telefono
                        """,
                        id
                ).stream()
                        .map(fila -> fila.get("numero"))
                        .toList()
        );

        return persona;
    }*/
   // Obtiene una persona y explica específicamente cuando ya no existe.
public Map<String, Object> obtener(int id) {
    var filas = db.list(
            """
            SELECT p.*, d.ci, u.login, u.estado AS usuario_estado
            FROM personas p
            LEFT JOIN datos d USING (codper)
            LEFT JOIN usuarios u USING (codper)
            WHERE p.codper = ?
            """,
            id
    );

    if (filas.isEmpty()) {
        throw new NegocioException(
                404,
                "PERSONA_NO_ENCONTRADA",
                "La persona seleccionada no existe. Actualiza la lista."
        );
    }

    var persona = filas.get(0);

    persona.put(
            "telefonos",
            db.list(
                    """
                    SELECT numero
                    FROM telefonos
                    WHERE codper = ?
                    ORDER BY id_telefono
                    """,
                    id
            ).stream()
                    .map(fila -> fila.get("numero"))
                    .toList()
    );

    return persona;
}

    // Bloquea la fila durante una modificación transaccional.
    /*public void bloquear(int id) {
        db.one(
                "SELECT codper FROM personas WHERE codper = ? FOR UPDATE",
                id
        );
    }*/
   // Bloquea la persona durante una modificación y comprueba que exista.
public void bloquear(int id) {
    var filas = db.list(
            "SELECT codper FROM personas WHERE codper = ? FOR UPDATE",
            id
    );

    if (filas.isEmpty()) {
        throw new NegocioException(
                404,
                "PERSONA_NO_ENCONTRADA",
                "La persona seleccionada no existe. Actualiza la lista."
        );
    }
}

    // Guarda los datos personales y reemplaza su CI y teléfonos.
    public int guardar(Integer id, Persona dto) {
        if (id == null) {
            id = db.id(
                    """
                    INSERT INTO personas(nombre, ap, am, genero, tipoper)
                    VALUES (?, ?, ?, ?, ?)
                    RETURNING codper
                    """,
                    dto.nombre().trim(),
                    dto.ap(),
                    dto.am(),
                    dto.genero(),
                    dto.tipoper()
            );
        } else {
            db.update(
                    """
                    UPDATE personas
                    SET nombre = ?, ap = ?, am = ?, genero = ?, tipoper = ?
                    WHERE codper = ?
                    """,
                    dto.nombre().trim(),
                    dto.ap(),
                    dto.am(),
                    dto.genero(),
                    dto.tipoper(),
                    id
            );
        }

        db.update("DELETE FROM telefonos WHERE codper = ?", id);
        db.update("DELETE FROM datos WHERE codper = ?", id);

        String ci = dto.ci() == null || dto.ci().isBlank()
                ? null
                : dto.ci().trim();

        if (ci != null) {
            db.update(
                    "INSERT INTO datos(ci, codper) VALUES (?, ?)",
                    ci,
                    id
            );
        }

        if (dto.telefonos() != null) {
            for (String numero : dto.telefonos()) {
                db.update(
                        """
                        INSERT INTO telefonos(numero, ci, codper)
                        VALUES (?, ?, ?)
                        """,
                        numero.trim(),
                        ci,
                        id
                );
            }
        }

        return id;
    }

    // Cambia el estado de la persona e invalida sus tokens.
    public void estado(int id, int estado) {
        db.update(
                "UPDATE personas SET estado = ? WHERE codper = ?",
                estado,
                id
        );

        db.update(
                """
                UPDATE usuarios
                SET version_sesion = version_sesion + 1
                WHERE codper = ?
                """,
                id
        );
    }

    // Crea una cuenta para una persona existente.
    public void acceso(int id, String login, String hash) {
        db.update(
                """
                INSERT INTO usuarios(login, passwd, codper)
                VALUES (?, ?, ?)
                """,
                login,
                hash,
                id
        );
    }

    // Cambia la contraseña e invalida las sesiones anteriores.
    public void clave(String login, String hash) {
        db.update(
                """
                UPDATE usuarios
                SET passwd = ?, version_sesion = version_sesion + 1
                WHERE login = ?
                """,
                hash,
                login
        );
    }

    // Cambia el estado de la cuenta e invalida sus tokens.
    public void estadoUsuario(String login, int estado) {
        db.update(
                """
                UPDATE usuarios
                SET estado = ?, version_sesion = version_sesion + 1
                WHERE login = ?
                """,
                estado,
                login
        );
    }

    // Consulta una cuenta sin devolver su contraseña.
    /*public Map<String, Object> usuario(String login) {
        return db.one(
                "SELECT login, estado, codper FROM usuarios WHERE login = ?",
                login
        );
    }*/
   // Consulta una cuenta sin devolver su contraseña.
public Map<String, Object> usuario(String login) {
    var filas = db.list(
            "SELECT login, estado, codper FROM usuarios WHERE login = ?",
            login
    );

    if (filas.isEmpty()) {
        throw new NegocioException(
                404,
                "USUARIO_NO_ENCONTRADO",
                "La cuenta seleccionada no existe. Actualiza la lista de usuarios."
        );
    }

    return filas.get(0);
}

    // Guarda el nombre del archivo de foto asociado a la persona.
    public void foto(int id, String nombre) {
        db.update(
                "UPDATE personas SET foto = ? WHERE codper = ?",
                nombre,
                id
        );
    }

    // Busca cuentas por nombre de persona o login.
    public PaginaDTO<Map<String, Object>> usuarios(
            String q,
            int pagina,
            int tamano
    ) {
        return db.page(
                """
                SELECT u.login, u.estado, u.codper,
                       concat_ws(' ', p.nombre, p.ap, p.am) AS nombre
                """,
                """
                FROM usuarios u
                JOIN personas p USING (codper)
                WHERE concat_ws(' ', p.nombre, p.ap, p.am, u.login) ILIKE ?
                """,
                "ORDER BY p.nombre, u.login",
                pagina,
                tamano,
                Reglas.filtro(q)
        );
    }
// Comprueba si el nombre de usuario ya pertenece a una cuenta.
public boolean existeUsuario(String login) {
    return db.count(
            "SELECT COUNT(*) FROM usuarios WHERE login = ?",
            login
    ) > 0;
}

// Comprueba si la cédula pertenece a alguien distinto de la persona editada.
public boolean cedulaEnOtraPersona(String ci, Integer idPersona) {
    // La cédula continúa siendo opcional.
    if (ci == null || ci.isBlank()) {
        return false;
    }

    String cedula = ci.trim();

    // Al crear una persona, cualquier coincidencia es un duplicado.
    if (idPersona == null) {
        return db.count(
                "SELECT COUNT(*) FROM datos WHERE ci = ?",
                cedula
        ) > 0;
    }

    // Al editar, excluye a la propia persona.
    return db.count(
            """
            SELECT COUNT(*)
            FROM datos
            WHERE ci = ?
              AND codper <> ?
            """,
            cedula,
            idPersona
    ) > 0;
}
}