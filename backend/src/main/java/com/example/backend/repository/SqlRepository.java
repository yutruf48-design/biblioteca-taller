package com.example.backend.repository;

import com.example.backend.dto.response.PaginaDTO;
import com.example.backend.exception.NegocioException;

import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

@Repository
public class SqlRepository {

    private final JdbcTemplate jdbc;

    // Recibe la herramienta que ejecuta las consultas SQL.
    public SqlRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    // Consulta varios registros utilizando parámetros.
    /*public List<Map<String, Object>> list(
            String sql,
            Object... args
    ) {
        return jdbc.queryForList(sql, args);
    }*/

//se utiliza para conservar valores y mandarlos al frontend
//Este cambio no modifica fechas almacenadas. Normaliza cómo se entregan en las respuestas.
    // Consulta los registros y conserva las fechas de calendario de PostgreSQL.
        public List<Map<String, Object>> list(
                String sql,
                Object... args
        ) {
        var rows = jdbc.queryForList(sql, args);

        // Evita conversiones implícitas de los tipos JDBC al generar el JSON.
        for (var row : rows) {
                row.replaceAll((key, value) -> {
                if (value instanceof java.sql.Timestamp timestamp) {
                        return timestamp.toLocalDateTime().toString();
                }

                if (value instanceof java.sql.Date date) {
                        return date.toLocalDate().toString();
                }

                return value;
                });
        }

        return rows;
        }
    // Obtiene el primer registro o responde que no existe.
    public Map<String, Object> one(
            String sql,
            Object... args
    ) {
        var rows = list(sql, args);

        if (rows.isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Registro no encontrado"
            );
        }

        return rows.getFirst();
    }

    // Ejecuta una modificación y devuelve la cantidad de filas afectadas.
    public int update(
            String sql,
            Object... args
    ) {
        return jdbc.update(sql, args);
    }

    // Ejecuta una consulta que devuelve un identificador entero.
    public int id(
            String sql,
            Object... args
    ) {
        return jdbc.queryForObject(
                sql,
                Integer.class,
                args
        );
    }

    // Ejecuta una consulta que devuelve una cantidad total.
    public long count(
            String sql,
            Object... args
    ) {
        return jdbc.queryForObject(
                sql,
                Long.class,
                args
        );
    }

    // Consulta una página de resultados con un máximo de 100 registros.
    public PaginaDTO<Map<String, Object>> page(
            String select,
            String from,
            String order,
            int page,
            int size,
            Object... args
    ) {
        if (page < 0 || size < 1 || size > 100) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "pagina >= 0 y tamano entre 1 y 100"
            );
        }

        long total = count(
                "select count(*) " + from,
                args
        );

        var params = new ArrayList<>(Arrays.asList(args));
        params.add(size);
        params.add((long) page * size);

        return PaginaDTO.of(
                list(
                        select + " " + from + " " + order
                                + " limit ? offset ?",
                        params.toArray()
                ),
                page,
                size,
                total
        );
    }
    // Consulta un registro con un mensaje específico si no existe.
public Map<String, Object> oneConMensaje(
        String sql,
        String codigo,
        String mensaje,
        Object... args
) {
    var filas = list(sql, args);

    if (filas.isEmpty()) {
        throw new NegocioException(
                404,
                codigo,
                mensaje
        );
    }

    return filas.get(0);
}
}