package com.example.backend.exception;

import org.postgresql.util.PSQLException;

import java.sql.SQLException;
import java.util.ArrayDeque;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.Set;

// Traduce errores conocidos de PostgreSQL a mensajes seguros para la pantalla.
public final class TraductorIntegridad {

    private TraductorIntegridad() {
    }

    // Recorre las causas y errores SQL encadenados, incluso en operaciones por lotes.
    public static NegocioException traducir(Throwable error) {
        var pendientes = new ArrayDeque<Throwable>();

        Set<Throwable> vistos = Collections.newSetFromMap(
                new IdentityHashMap<>()
        );

        pendientes.add(error);

        while (!pendientes.isEmpty()) {
            Throwable actual = pendientes.removeFirst();

            // Evita recorrer dos veces la misma excepción.
            if (!vistos.add(actual)) {
                continue;
            }

            // Obtiene información estructurada del error de PostgreSQL.
            if (actual instanceof PSQLException pg) {
                var detalle = pg.getServerErrorMessage();

                String restriccion = detalle == null
                        ? null
                        : detalle.getConstraint();

                return clasificar(pg.getSQLState(), restriccion);
            }

            // Algunas herramientas envuelven el error original en otras excepciones.
            if (actual.getCause() != null) {
                pendientes.add(actual.getCause());
            }

            if (actual instanceof SQLException sql
                    && sql.getNextException() != null) {
                pendientes.add(sql.getNextException());
            }
        }

        // Conserva un mensaje seguro cuando no se identifica la causa exacta.
        return new NegocioException(
                409,
                "CONFLICTO_DATOS",
                "No se pudo guardar por un conflicto con los datos existentes. "
                        + "Actualiza la información e intenta nuevamente."
        );
    }

    // Usa el código y la restricción; nunca envía el mensaje SQL original.
    private static NegocioException clasificar(
            String estado,
            String restriccion
    ) {
        // El código 23505 identifica una violación de unicidad.
        if ("23505".equals(estado)) {
            return switch (restriccion == null ? "" : restriccion) {
                case "usuarios_pkey" -> duplicado(
                        "USUARIO_DUPLICADO",
                        "Este nombre de usuario ya existe. Elige otro.",
                        "login"
                );

                case "datos_pkey" -> duplicado(
                        "CEDULA_DUPLICADA",
                        "Esta cédula ya está registrada en otra persona.",
                        "ci"
                );

                case "usuarios_codper_key" -> new NegocioException(
                        409,
                        "PERSONA_CON_CUENTA",
                        "Esta persona ya tiene una cuenta de acceso."
                );

                case "ejemplares_pkey" -> duplicado(
                        "INVENTARIO_DUPLICADO",
                        "Este número de inventario ya está registrado.",
                        "codinv"
                );

                case "ux_ejemplar_prestamo_activo" -> new NegocioException(
                        409,
                        "EJEMPLAR_YA_PRESTADO",
                        "Uno de los ejemplares ya tiene un préstamo pendiente. "
                                + "Actualiza la lista."
                );

                default -> new NegocioException(
                        409,
                        "DATO_DUPLICADO",
                        "Ya existe un registro con uno de los datos "
                                + "que intentas guardar."
                );
            };
        }

        // Distingue otros conflictos mientras completamos sus casos específicos.
        return switch (estado == null ? "" : estado) {
            case "23503" -> new NegocioException(
                    409,
                    "RELACION_INVALIDA",
                    "No se pudo completar la operación con los registros "
                            + "relacionados. Actualiza la selección e intenta nuevamente."
            );

            case "23502" -> new NegocioException(
                    400,
                    "DATO_OBLIGATORIO",
                    "Falta un dato obligatorio para guardar el registro."
            );

            /*case "23514" -> new NegocioException(
                    409,
                    "CONDICION_NO_CUMPLIDA",
                    "La operación no cumple las condiciones del registro. "
                            + "Actualiza sus datos antes de continuar."
            );*/
            case "23514" -> reglaTrigger(restriccion);

            case "22001" -> new NegocioException(
                    400,
                    "TEXTO_DEMASIADO_LARGO",
                    "Uno de los textos supera la longitud permitida."
            );

            default -> new NegocioException(
                    409,
                    "CONFLICTO_DATOS",
                    "No se pudo guardar por un conflicto con los datos existentes. "
                            + "Actualiza la información e intenta nuevamente."
            );
        };
    }

    // Asocia el mensaje al campo para que Angular pueda resaltarlo más adelante.
    private static NegocioException duplicado(
            String code,
            String message,
            String campo
    ) {
        return new NegocioException(
                409,
                code,
                message,
                Map.of(campo, message)
        );
    }
    // Traduce los identificadores enviados por los triggers de circulación.
private static NegocioException reglaTrigger(String restriccion) {
    return switch (restriccion == null ? "" : restriccion) {
        case "ck_prestamo_activo" -> new NegocioException(
                409,
                "PRESTAMO_ANULADO",
                "El préstamo ya no está activo. Actualiza la información."
        );

        case "ck_ejemplar_disponible" -> new NegocioException(
                409,
                "EJEMPLAR_NO_DISPONIBLE",
                "Uno de los ejemplares ya no está disponible o está dado de baja. "
                        + "Actualiza la lista."
        );

        case "ck_devolucion_activa" -> new NegocioException(
                409,
                "DEVOLUCION_INACTIVA",
                "No se puede registrar un detalle en una devolución inactiva."
        );

        case "ck_devolucion_prestamo_activos" -> new NegocioException(
                409,
                "CIRCULACION_INACTIVA",
                "El préstamo o la devolución ya no están activos. "
                        + "Actualiza la información."
        );

        case "ck_ejemplar_pendiente" -> new NegocioException(
                409,
                "EJEMPLAR_NO_PENDIENTE",
                "El ejemplar ya no está pendiente en este préstamo. "
                        + "Actualiza la lista de devoluciones."
        );

        default -> new NegocioException(
                409,
                "CONDICION_NO_CUMPLIDA",
                "La operación no cumple las condiciones del registro. "
                        + "Actualiza sus datos antes de continuar."
        );
    };
}
}