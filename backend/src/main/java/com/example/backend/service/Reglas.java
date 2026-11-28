/*package com.example.backend.service;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.nio.charset.StandardCharsets;
import java.util.HashSet;
import java.util.List;
import java.util.Map;

public final class Reglas {

    private Reglas() {
    }

    // Detiene la operación si no se cumple una condición del negocio.
    public static void exigir(
            boolean condicion,
            String mensaje
    ) {
        if (!condicion) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    mensaje
            );
        }
    }

    // Valida el filtro de estado: activo, inactivo o todos.
    public static void estado(Integer estado) {
        if (estado != null && estado != 0 && estado != 1) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "estado debe ser 0, 1 o no enviarse (todos)"
            );
        }
    }

    // Prepara el texto para buscar coincidencias parciales.
    public static String filtro(String q) {
        return "%" + (q == null ? "" : q.trim()) + "%";
    }

    // Convierte un valor numérico de una fila en un entero.
    public static int numero(
            Map<String, Object> row,
            String field
    ) {
        return ((Number) row.get(field)).intValue();
    }

    // Comprueba la longitud de la contraseña antes de usar BCrypt.
    public static void password(String value) {
        exigir(
                value != null
                        && value.length() >= 8
                        && value.getBytes(StandardCharsets.UTF_8).length <= 72,
                "La contraseña requiere al menos 8 caracteres y máximo 72 bytes UTF-8"
        );
    }

    // Valida los identificadores y devuelve una lista ordenada.
    public static List<Integer> ids(List<Integer> values) {
        exigir(
                values != null
                        && !values.isEmpty()
                        && values.size() <= 100,
                "Selecciona entre 1 y 100 elementos"
        );

        exigir(
                values.stream().allMatch(i -> i != null && i > 0)
                        && new HashSet<>(values).size() == values.size(),
                "Los códigos deben ser positivos y no repetirse"
        );

        return values.stream().sorted().toList();
    }
}*/
package com.example.backend.service;

import com.example.backend.exception.NegocioException;

import java.nio.charset.StandardCharsets;
import java.util.HashSet;
import java.util.List;
import java.util.Map;

public final class Reglas {

    private Reglas() {
    }

    // Conserva las reglas existentes y su mensaje con el nuevo formato de error.
    public static void exigir(boolean condicion, String mensaje) {
        if (!condicion) {
            throw new NegocioException(
                    409,
                    "REGLA_NEGOCIO",
                    mensaje
            );
        }
    }

    // Acepta activos, bajas o ausencia del filtro para consultar todos.
    public static void estado(Integer estado) {
        if (estado != null && estado != 0 && estado != 1) {
            throw new NegocioException(
                    400,
                    "ESTADO_INVALIDO",
                    "Selecciona Activos, Bajas o Todos en el filtro de estado."
            );
        }
    }

    // Prepara el texto de las búsquedas sin cambiar su funcionamiento.
    public static String filtro(String q) {
        return "%" + (q == null ? "" : q.trim()) + "%";
    }

    // Convierte los valores numéricos que devuelve la base de datos.
    public static int numero(Map<String, Object> row, String field) {
        return ((Number) row.get(field)).intValue();
    }

    // Distingue contraseña vacía, demasiado corta y demasiado grande para BCrypt.
    public static void password(String value) {
        if (value == null || value.isBlank()) {
            throw new NegocioException(
                    400,
                    "CONTRASENA_OBLIGATORIA",
                    "La contraseña es obligatoria."
            );
        }

        if (value.length() < 8) {
            throw new NegocioException(
                    400,
                    "CONTRASENA_CORTA",
                    "La contraseña debe tener al menos 8 caracteres."
            );
        }

        if (value.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new NegocioException(
                    400,
                    "CONTRASENA_DEMASIADO_LARGA",
                    "La contraseña ocupa más de 72 bytes. "
                            + "Acórtala; algunos caracteres especiales ocupan varios bytes."
            );
        }
    }

    // Explica por separado cada problema de una selección de registros.
    public static List<Integer> ids(List<Integer> values) {
        if (values == null || values.isEmpty()) {
            throw new NegocioException(
                    400,
                    "SELECCION_VACIA",
                    "Selecciona al menos un elemento para continuar."
            );
        }

        if (values.size() > 100) {
            throw new NegocioException(
                    400,
                    "SELECCION_DEMASIADO_GRANDE",
                    "Puedes seleccionar hasta 100 elementos por operación."
            );
        }

        if (values.stream().anyMatch(id -> id == null || id <= 0)) {
            throw new NegocioException(
                    400,
                    "SELECCION_INVALIDA",
                    "La selección contiene un elemento inválido. "
                            + "Actualiza la lista y vuelve a seleccionarlo."
            );
        }

        if (new HashSet<>(values).size() != values.size()) {
            throw new NegocioException(
                    400,
                    "SELECCION_REPETIDA",
                    "No selecciones el mismo elemento más de una vez."
            );
        }

        return values.stream().sorted().toList();
    }
}