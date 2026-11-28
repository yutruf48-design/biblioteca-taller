package com.example.backend.exception;

import java.util.Map;

// Describe un error esperado sin mostrar detalles internos del servidor.
public class NegocioException extends RuntimeException {

    private final int status;
    private final String code;
    private final Map<String, String> fieldErrors;

    // Crea un error general, sin asociarlo a un campo del formulario.
    public NegocioException(int status, String code, String message) {
        this(status, code, message, Map.of());
    }

    // Permite indicar qué campos debe corregir el usuario.
    public NegocioException(
            int status,
            String code,
            String message,
            Map<String, String> fieldErrors
    ) {
        super(message);
        this.status = status;
        this.code = code;
        this.fieldErrors = Map.copyOf(fieldErrors);
    }

    // Entrega los datos que utilizará el manejador global de errores.
    public int getStatus() {
        return status;
    }

    public String getCode() {
        return code;
    }

    public Map<String, String> getFieldErrors() {
        return fieldErrors;
    }
}