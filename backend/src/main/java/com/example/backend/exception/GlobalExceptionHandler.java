/*package com.example.backend.exception;

import jakarta.validation.ConstraintViolationException;

import org.springframework.dao.ConcurrencyFailureException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.multipart.support.MissingServletRequestPartException;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    // Construye una respuesta de error con estado y mensaje.
    private ResponseEntity<Map<String, Object>> error(
            int status,
            String message
    ) {
        return ResponseEntity.status(status).body(
                Map.of(
                        "status", status,
                        "message", message
                )
        );
    }

    // Responde 401 cuando las credenciales o la cuenta no son válidas.
    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<?> authentication(AuthenticationException e) {
        return error(
                401,
                "Credenciales inválidas o cuenta no disponible"
        );
    }

    // Responde 403 cuando falta un permiso para la operación.
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<?> denied(AccessDeniedException e) {
        return error(403, "Acceso denegado");
    }

    // Devuelve los campos que incumplen las validaciones del DTO.
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<?> validation(MethodArgumentNotValidException e) {
        var fields = e.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(field ->
                        field.getField() + ": " + field.getDefaultMessage()
                )
                .toList();

        return ResponseEntity.badRequest().body(
                Map.of(
                        "status", 400,
                        "message", "Revisa los datos enviados",
                        "errors", fields
                )
        );
    }

    // Responde 400 cuando no se puede interpretar el cuerpo JSON.
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<?> malformed(HttpMessageNotReadableException e) {
        return error(400, "JSON inválido");
    }

    // Responde 409 cuando se incumple una restricción de la base.
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<?> conflict(DataIntegrityViolationException e) {
        return error(
                409,
                "Los datos entran en conflicto con las restricciones de la base de datos"
        );
    }

    // Conserva el estado y mensaje de los errores definidos por la aplicación.
    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<?> status(ResponseStatusException e) {
        String message = e.getReason() == null
                ? "Solicitud rechazada"
                : e.getReason();

        return error(e.getStatusCode().value(), message);
    }

    // Responde 400 cuando faltan parámetros o tienen un formato incorrecto.
    @ExceptionHandler({
            MethodArgumentTypeMismatchException.class,
            MissingServletRequestParameterException.class,
            MissingServletRequestPartException.class,
            ConstraintViolationException.class,
            HandlerMethodValidationException.class
    })
    public ResponseEntity<?> parametros(Exception e) {
        return error(
                400,
                "Parámetros inválidos o incompletos"
        );
    }

    // Responde 413 cuando la carga supera el tamaño permitido.
    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ResponseEntity<?> archivoGrande(Exception e) {
        return error(
                413,
                "El archivo supera el límite de 20 MB"
        );
    }

    // Responde 409 cuando hay un conflicto entre operaciones concurrentes.
    @ExceptionHandler(ConcurrencyFailureException.class)
    public ResponseEntity<?> concurrencia(Exception e) {
        return error(
                409,
                "Otra operación modificó estos datos; actualiza la pantalla y vuelve a intentar"
        );
    }

    // Responde 500 cuando falla el acceso al almacenamiento.
    @ExceptionHandler(IOException.class)
    public ResponseEntity<?> almacenamiento(Exception e) {
        return error(
                500,
                "No se pudo acceder al almacenamiento de archivos"
        );
    }
}*/
package com.example.backend.exception;

import com.example.backend.dto.response.ErrorResponseDTO;

import jakarta.validation.ConstraintViolationException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.dao.ConcurrencyFailureException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.multipart.support.MissingServletRequestPartException;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;

@RestControllerAdvice
public class GlobalExceptionHandler {
        
    private static final Logger log =
            LoggerFactory.getLogger(GlobalExceptionHandler.class);

    // Construye una respuesta sencilla usando el formato común.
    private ResponseEntity<ErrorResponseDTO> error(
            int status,
            String code,
            String message
    ) {
        return ResponseEntity.status(status).body(
                new ErrorResponseDTO(status, code, message)
        );
    }//mensajes de datos guardados
    public static final String DATOS_GUARDADOS = "Datos guardados.";
    // Responde los errores esperados que definimos en nuestros servicios.
    @ExceptionHandler(NegocioException.class)
    public ResponseEntity<ErrorResponseDTO> negocio(NegocioException e) {
        return ResponseEntity.status(e.getStatus()).body(
                new ErrorResponseDTO(
                        e.getStatus(),
                        e.getCode(),
                        e.getMessage(),
                        List.of(),
                        e.getFieldErrors()
                )
        );
    }

    // Identifica la restricción de PostgreSQL antes de responder.
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErrorResponseDTO> conflicto(
            DataIntegrityViolationException e
    ) {
        return negocio(TraductorIntegridad.traducir(e));
    }

    // Mantiene los mensajes definidos actualmente mediante ResponseStatusException.
    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<ErrorResponseDTO> estado(ResponseStatusException e) {
        int status = e.getStatusCode().value();

        String mensaje = e.getReason() == null
                ? "No se pudo completar la solicitud."
                : e.getReason();

        return ResponseEntity.status(status)
                .headers(e.getHeaders())
                .body(
                        new ErrorResponseDTO(
                                status,
                                "HTTP_" + status,
                                mensaje
                        )
                );
    }

    // Reúne los errores del formulario sin incluir los valores rechazados.
    /*@ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponseDTO> validacion(
            MethodArgumentNotValidException e
    ) {
        var errores = new ArrayList<String>();
        var campos = new LinkedHashMap<String, String>();

        for (var campo : e.getBindingResult().getFieldErrors()) {
            String mensaje = campo.getDefaultMessage() == null
                    ? "Revisa este campo."
                    : campo.getDefaultMessage();

            errores.add(campo.getField() + ": " + mensaje);
            campos.putIfAbsent(campo.getField(), mensaje);
        }

        // Incluye también las validaciones que afectan al formulario completo.
        for (var global : e.getBindingResult().getGlobalErrors()) {
            errores.add(
                    global.getDefaultMessage() == null
                            ? "Revisa los datos del formulario."
                            : global.getDefaultMessage()
            );
        }

        return ResponseEntity.badRequest().body(
                new ErrorResponseDTO(
                        400,
                        "VALIDACION_FORMULARIO",
                        "Revisa los datos indicados.",
                        errores.stream().distinct().toList(),
                        campos
                )
        );
    }*/
   // Prepara mensajes legibles y conserva los nombres internos para el formulario.
        @ExceptionHandler(MethodArgumentNotValidException.class)
        public ResponseEntity<ErrorResponseDTO> validacion(
                MethodArgumentNotValidException e
        ) {
        var errores = new ArrayList<String>();
        var campos = new LinkedHashMap<String, String>();

        // Muestra una etiqueta amigable, pero mantiene la clave original en fieldErrors.
        for (var campo : e.getBindingResult().getFieldErrors()) {
                String mensaje = campo.getDefaultMessage() == null
                        ? "Revisa este campo."
                        : campo.getDefaultMessage();

                errores.add(
                        CamposError.nombre(campo.getField()) + ": " + mensaje
                );

                campos.putIfAbsent(campo.getField(), mensaje);
        }

        // Incluye las validaciones que afectan al formulario completo.
        for (var global : e.getBindingResult().getGlobalErrors()) {
                errores.add(
                        global.getDefaultMessage() == null
                                ? "Revisa los datos del formulario."
                                : global.getDefaultMessage()
                );
        }

        return ResponseEntity.badRequest().body(
                new ErrorResponseDTO(
                        400,
                        "VALIDACION_FORMULARIO",
                        "Revisa los datos indicados.",
                        errores.stream().distinct().toList(),
                        campos
                )
        );
        }

    // Informa que el cuerpo recibido no tiene el formato esperado.
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponseDTO> formato(
            HttpMessageNotReadableException e
    ) {
        return error(
                400,
                "FORMATO_SOLICITUD_INVALIDO",
                "No se pudieron interpretar los datos enviados. "
                        + "Revisa el formato de las fechas, números y demás campos."
        );
    }

    // Atiende parámetros ausentes o con tipos incorrectos.
    /*@ExceptionHandler({
            MethodArgumentTypeMismatchException.class,
            MissingServletRequestParameterException.class,
            MissingServletRequestPartException.class,
            ConstraintViolationException.class,
            HandlerMethodValidationException.class
    })
    public ResponseEntity<ErrorResponseDTO> parametros(Exception e) {
        // Un fallo al validar la respuesta del servidor no es culpa del usuario.
        if (e instanceof HandlerMethodValidationException validacion
                && validacion.isForReturnValue()) {
            log.error("Falló la validación de una respuesta del servidor", e);

            return error(
                    500,
                    "ERROR_RESPUESTA",
                    "No se pudo preparar la respuesta del servidor."
            );
        }

        return error(
                400,
                "PARAMETROS_INVALIDOS",
                "Faltan datos obligatorios o alguno tiene un formato incorrecto."
        );
    }*/
   // Identifica el parámetro incorrecto y explica cómo corregirlo.
@ExceptionHandler({
        MethodArgumentTypeMismatchException.class,
        MissingServletRequestParameterException.class,
        MissingServletRequestPartException.class,
        ConstraintViolationException.class,
        HandlerMethodValidationException.class
})
public ResponseEntity<ErrorResponseDTO> parametros(Exception e) {

    // Atiende valores que no pueden convertirse al tipo esperado.
    if (e instanceof MethodArgumentTypeMismatchException tipo) {
        String campo = CamposError.nombre(tipo.getName());
        Class<?> esperado = tipo.getRequiredType();

        String mensaje;

        if (esperado == java.time.LocalDate.class) {
            mensaje = campo
                    + ": utiliza una fecha válida con formato año-mes-día.";
        } else if (
                esperado == Integer.class || esperado == int.class
                        || esperado == Long.class || esperado == long.class
        ) {
            mensaje = campo + ": escribe un número entero válido.";
        } else if (esperado == Boolean.class || esperado == boolean.class) {
            mensaje = campo
                    + ": la opción recibida no es válida. Vuelve a seleccionarla.";
        } else {
            mensaje = campo + ": el valor enviado tiene un formato incorrecto.";
        }

        return error(
                400,
                "FORMATO_PARAMETRO_INVALIDO",
                mensaje
        );
    }

    // Indica cuál de los parámetros obligatorios no fue enviado.
    if (e instanceof MissingServletRequestParameterException faltante) {
        return error(
                400,
                "PARAMETRO_OBLIGATORIO",
                "Completa el dato obligatorio: "
                        + CamposError.nombre(faltante.getParameterName())
                        + "."
        );
    }

    // Informa que faltó el archivo requerido por la operación.
    if (e instanceof MissingServletRequestPartException) {
        return error(
                400,
                "ARCHIVO_OBLIGATORIO",
                "Selecciona el archivo que deseas enviar."
        );
    }

    // Conserva los mensajes de las validaciones de métodos.
    if (e instanceof HandlerMethodValidationException validacion) {
        if (validacion.isForReturnValue()) {
            log.error("Falló la validación de una respuesta del servidor", e);

            return error(
                    500,
                    "ERROR_RESPUESTA",
                    "No se pudo preparar la respuesta del servidor."
            );
        }

        var mensajes = validacion.getAllErrors()
                .stream()
                .map(fallo -> fallo.getDefaultMessage() == null
                        ? "Revisa el dato indicado."
                        : fallo.getDefaultMessage())
                .distinct()
                .toList();

        return ResponseEntity.badRequest().body(
                new ErrorResponseDTO(
                        400,
                        "VALIDACION_PARAMETROS",
                        "Revisa los datos indicados.",
                        mensajes,
                        java.util.Map.of()
                )
        );
    }

    // Conserva los mensajes de las restricciones de Jakarta Validation.
    if (e instanceof ConstraintViolationException validacion) {
        var mensajes = validacion.getConstraintViolations()
                .stream()
                .map(fallo -> fallo.getMessage())
                .distinct()
                .sorted()
                .toList();

        return ResponseEntity.badRequest().body(
                new ErrorResponseDTO(
                        400,
                        "VALIDACION_PARAMETROS",
                        "Revisa los datos indicados.",
                        mensajes,
                        java.util.Map.of()
                )
        );
    }

    return error(
            400,
            "PARAMETROS_INVALIDOS",
            "Revisa los datos obligatorios y su formato."
    );
}

    // No distingue públicamente entre una cuenta inexistente y una clave incorrecta.
    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<ErrorResponseDTO> autenticacion(
            AuthenticationException e
    ) {
        return error(
                401,
                "CREDENCIALES_INVALIDAS",
                "Usuario o contraseña incorrectos, o cuenta no disponible."
        );
    }

    // Responde cuando la cuenta carece del permiso necesario.
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ErrorResponseDTO> permiso(AccessDeniedException e) {
        return error(
                403,
                "ACCESO_DENEGADO",
                "Tu cuenta no tiene permiso para realizar esta operación."
        );
    }

    // Atiende archivos rechazados por el límite de carga del servidor.
    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ResponseEntity<ErrorResponseDTO> archivoGrande(
            MaxUploadSizeExceededException e
    ) {
        return error(
                413,
                "ARCHIVO_DEMASIADO_GRANDE",
                "El archivo supera el límite de 20 MB."
        );
    }

    // Explica qué hacer cuando dos operaciones entran en conflicto.
    @ExceptionHandler(ConcurrencyFailureException.class)
    public ResponseEntity<ErrorResponseDTO> concurrencia(
            ConcurrencyFailureException e
    ) {
        return error(
                409,
                "CONFLICTO_CONCURRENCIA",
                "Otra operación está modificando o modificó estos datos. "
                        + "Actualiza la pantalla y vuelve a intentar."
        );
    }

    // Guarda el detalle técnico en el servidor y muestra una explicación breve.
    @ExceptionHandler(IOException.class)
    public ResponseEntity<ErrorResponseDTO> almacenamiento(IOException e) {
        log.error("Error al acceder al almacenamiento de archivos", e);

        return error(
                500,
                "ERROR_ALMACENAMIENTO",
                "No se pudo acceder al archivo. "
                        + "Si el problema continúa, contacta al administrador."
        );
    }

    // Atiende errores restantes sin exponer consultas SQL ni detalles internos.
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponseDTO> inesperado(Exception e) {
        // Conserva el estado y las cabeceras de los errores HTTP de Spring.
        if (e instanceof ErrorResponse respuesta) {
            int status = respuesta.getStatusCode().value();

            if (status >= 500) {
                log.error("Error HTTP del servidor", e);
            }

            String mensaje = switch (status) {
                case 404 -> "No se encontró el recurso solicitado.";
                case 405 -> "Esta operación no está disponible en esa dirección.";
                case 415 -> "El formato enviado no es compatible con esta operación.";
                default -> status >= 500
                        ? "No se pudo completar la operación. Intenta nuevamente."
                        : "No se pudo procesar la solicitud.";
            };

            return ResponseEntity.status(status)
                    .headers(respuesta.getHeaders())
                    .body(
                            new ErrorResponseDTO(
                                    status,
                                    "HTTP_" + status,
                                    mensaje
                            )
                    );
        }

        log.error("Error inesperado al procesar una solicitud", e);

        return error(
                500,
                "ERROR_INTERNO",
                "No se pudo completar la operación. "
                        + "Si el problema continúa, contacta al administrador."
        );
    }
}
