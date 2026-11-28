package com.example.backend.repository;

import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;

@Repository
public class PermisoRepository {

    private final SqlRepository db;

    public PermisoRepository(SqlRepository db) {
        this.db = db;
    }

    // Obtiene los permisos asignados mediante roles y menús activos.
    public List<String> permisos(String login) {
        return db.list(
                """
                SELECT DISTINCT p.codigo
                FROM rolusu ru
                JOIN roles r ON r.codr = ru.codr
                JOIN rolme rm ON rm.codr = r.codr
                JOIN menus m ON m.codm = rm.codm
                JOIN mepro mp ON mp.codm = m.codm
                JOIN procesos p ON p.codp = mp.codp
                WHERE ru.login = ?
                  AND r.estado = 1
                  AND m.estado = 1
                  AND p.estado = 1
                  AND p.codigo IS NOT NULL
                """,
                login
        ).stream()
                .map(r -> (String) r.get("codigo"))
                .toList();
    }

    // Obtiene la versión de sesión o -1 si el usuario no existe.
    public long version(String login) {
        return db.count(
                """
                SELECT COALESCE(
                    (SELECT version_sesion FROM usuarios WHERE login = ?),
                    -1
                )
                """,
                login
        );
    }

    // Invalida los tokens anteriores incrementando la versión de sesión.
    public void revocar(String login) {
        db.update(
                """
                UPDATE usuarios
                SET version_sesion = version_sesion + 1
                WHERE login = ?
                """,
                login
        );
    }

    // Lista los roles activos del usuario.
    public List<Map<String, Object>> roles(String login) {
        return db.list(
                """
                SELECT r.*
                FROM roles r
                JOIN rolusu ru USING (codr)
                WHERE ru.login = ?
                  AND r.estado = 1
                ORDER BY r.nombre, r.codr
                """,
                login
        );
    }

    // Lista los menús activos de un rol asignado al usuario.
    public List<Map<String, Object>> menus(String login, int rol) {
        return db.list(
                """
                SELECT DISTINCT m.*
                FROM menus m
                JOIN rolme rm USING (codm)
                JOIN roles r USING (codr)
                JOIN rolusu ru USING (codr)
                WHERE ru.login = ?
                  AND r.codr = ?
                  AND r.estado = 1
                  AND m.estado = 1
                ORDER BY m.nombre, m.codm
                """,
                login,
                rol
        );
    }

    // Lista los procesos activos de un menú.
    public List<Map<String, Object>> procesos(int menu) {
        return db.list(
                """
                SELECT p.*
                FROM procesos p
                JOIN mepro mp USING (codp)
                WHERE mp.codm = ?
                  AND p.estado = 1
                ORDER BY p.nombre, p.codp
                """,
                menu
        );
    }
    
    public long cantidadTelefonos(String login) {
    return db.count("""
        SELECT COUNT(*)
        FROM telefonos t
        JOIN usuarios u ON u.codper = t.codper
        WHERE u.login = ?
        """, login);
    }
}