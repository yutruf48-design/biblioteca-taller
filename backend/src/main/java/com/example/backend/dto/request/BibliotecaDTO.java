/*package com.example.backend.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public final class BibliotecaDTO {

    private BibliotecaDTO() {
    }

    // Recibe el nombre de un catálogo sencillo.
    public record Nombre(
            @NotBlank @Size(max = 100) String nombre
    ) {
    }

    // Recibe el nombre y la clasificación de un tipo.
    public record Tipo(
            @NotBlank @Size(max = 100) String nombre,
            @NotNull @Min(0) @Max(1) Integer sw
    ) {
    }

    // Recibe los datos de un autor.
    public record Autor(
            @NotBlank @Size(max = 100) String nombre,
            @Size(max = 100) String ap,
            @Size(max = 100) String am,
            @Size(max = 20) String genero
    ) {
    }

    // Recibe los datos personales, la identificación y los teléfonos.
    public record Persona(
            @NotBlank @Size(max = 100) String nombre,
            @Size(max = 100) String ap,
            @Size(max = 100) String am,
            @Size(max = 20) String genero,
            @NotBlank @Size(max = 50) String tipoper,
            @Size(max = 20) String ci,
            @Size(max = 10)
            List<@NotBlank @Size(max = 20) String> telefonos
    ) {
    }

    // Recibe las credenciales que se asignarán a una persona.
    public record Acceso(
            @NotBlank
            @Size(max = 50)
            @Pattern(regexp = "[A-Za-z0-9_.@-]+")
            String login,

            @NotBlank
            @Size(min = 8, max = 72)
            String passwd
    ) {
    }

    // Recibe una contraseña nueva.
    public record Clave(
            @NotBlank @Size(min = 8, max = 72) String passwd
    ) {
    }

    // Recibe el estado activo o inactivo de un registro.
    public record Estado(
            @NotNull @Min(0) @Max(1) Integer estado
    ) {
    }

    // Relaciona un texto con un tipo y su documento.
    public record TipoTexto(
            @NotNull @Positive Integer codtipo,
            @Size(max = 255) String docum
    ) {
    }

    // Recibe la información bibliográfica y sus relaciones.
    public record Texto(
            @NotBlank @Size(max = 255) String titulo,
            @Size(max = 100000) String resumen,
            @Size(max = 30) String isbn,
            @Size(max = 50) String edicion,
            LocalDate fechapub,
            @NotNull @Positive Integer coda,
            @NotNull @Positive Integer code,

            @NotEmpty
            @Size(max = 100)
            List<@NotNull @Positive Integer> autores,

            @NotEmpty
            @Size(max = 20)
            List<@Valid TipoTexto> tipos
    ) {
    }

    // Recibe el inventario y el texto al que pertenece un ejemplar.
    public record Ejemplar(
            @NotNull @Positive Integer codinv,
            @NotNull @Positive Integer codt
    ) {
    }

    // Recibe el nuevo número de inventario de un ejemplar.
    public record Inventario(
            @NotNull @Positive Integer codinv
    ) {
    }

    // Recibe las fechas, el prestatario y los ejemplares solicitados.
    public record Prestamo(
            LocalDateTime fecha,
            @NotNull LocalDate fini,
            @NotNull LocalDate ffin,

            @NotBlank
            @Pattern(regexp = "Domicilio|Sala")
            String tipopres,

            @NotNull @Positive Integer codper,

            @NotEmpty
            @Size(max = 100)
            List<@NotNull @Positive Integer> ejemplares
    ) {
    }

    // Recibe el préstamo y los ejemplares que se devuelven.
    public record Devolucion(
            @NotNull @Positive Integer codp,

            @NotEmpty
            @Size(max = 100)
            List<@NotNull @Positive Integer> ejemplares
    ) {
    }
}*/
package com.example.backend.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public final class BibliotecaDTO {

    private BibliotecaDTO() {
    }

    // Valida el nombre de un catálogo.
    public record Nombre(
            @NotBlank(message = "El nombre es obligatorio.")
            @Size(max = 100, message = "El nombre no puede superar 100 caracteres.")
            String nombre
    ) {
    }
    //valida el nivvel de la editorial --usado en el examen
    /*public record Editorial(
            @NotBlank @Size(max = 100) String nombre,
            @NotNull(message = "El nivel es obligatorio") Integer nivel
    ) {
    }*/
    // Valida el nombre y la clasificación de un tipo.
    public record Tipo(
            @NotBlank(message = "El nombre es obligatorio.")
            @Size(max = 100, message = "El nombre no puede superar 100 caracteres.")
            String nombre,

            @NotNull(message = "Selecciona si el tipo es físico o digital.")
            @Min(value = 0, message = "La clasificación debe ser físico (0) o digital (1).")
            @Max(value = 1, message = "La clasificación debe ser físico (0) o digital (1).")
            Integer sw
    ) {
    }

    // Valida los datos de un autor.
    public record Autor(
            @NotBlank(message = "El nombre es obligatorio.")
            @Size(max = 100, message = "El nombre no puede superar 100 caracteres.")
            String nombre,

            @Size(max = 100, message = "El apellido paterno no puede superar 100 caracteres.")
            String ap,

            @Size(max = 100, message = "El apellido materno no puede superar 100 caracteres.")
            String am,

            @Size(max = 20, message = "El género no puede superar 20 caracteres.")
            String genero
    ) {
    }

    // Valida los datos personales; la cédula y los teléfonos son opcionales.
    public record Persona(
            @NotBlank(message = "El nombre es obligatorio.")
            @Size(max = 100, message = "El nombre no puede superar 100 caracteres.")
            String nombre,

            @Size(max = 100, message = "El apellido paterno no puede superar 100 caracteres.")
            String ap,

            @Size(max = 100, message = "El apellido materno no puede superar 100 caracteres.")
            String am,

            @Size(max = 20, message = "El género no puede superar 20 caracteres.")
            String genero,

            @NotBlank(message = "Selecciona el tipo de persona.")
            @Size(max = 50, message = "El tipo de persona no puede superar 50 caracteres.")
            String tipoper,

            @Size(max = 20, message = "La cédula no puede superar 20 caracteres.")
            String ci,

            @Size(max = 10, message = "Puedes registrar hasta 10 teléfonos por persona.")
            List<
                    @NotBlank(message = "Completa o elimina el teléfono vacío.")
                    @Size(max = 20, message = "Cada teléfono admite hasta 20 caracteres.")
                    String
            > telefonos
    ) {
    }

    // Valida las credenciales que se asignarán a una persona.
    public record Acceso(
            @NotBlank(message = "El usuario es obligatorio.")
            @Size(max = 50, message = "El usuario no puede superar 50 caracteres.")
            @Pattern(
                    regexp = "[A-Za-z0-9_.@-]+",
                    message = "El usuario solo admite letras sin acentos, números, punto, guion, guion bajo y @."
            )
            String login,

            @NotBlank(message = "La contraseña es obligatoria.")
            @Size(
                    min = 8,
                    max = 72,
                    message = "La contraseña debe tener entre 8 y 72 caracteres."
            )
            String passwd
    ) {
    }

    // Valida la nueva contraseña.
    public record Clave(
            @NotBlank(message = "La contraseña es obligatoria.")
            @Size(
                    min = 8,
                    max = 72,
                    message = "La contraseña debe tener entre 8 y 72 caracteres."
            )
            String passwd
    ) {
    }

    // Valida el estado activo o inactivo.
    public record Estado(
            @NotNull(message = "Selecciona el estado del registro.")
            @Min(value = 0, message = "El estado debe ser activo (1) o inactivo (0).")
            @Max(value = 1, message = "El estado debe ser activo (1) o inactivo (0).")
            Integer estado
    ) {
    }

    // Valida cada tipo asociado a un texto y el nombre de su documento.
    public record TipoTexto(
            @NotNull(message = "Selecciona un tipo de texto.")
            @Positive(message = "Selecciona un tipo de texto válido.")
            Integer codtipo,

            @Size(max = 255, message = "El nombre del documento no puede superar 255 caracteres.")
            String docum
    ) {
    }

    // Valida la información bibliográfica y sus selecciones.
    public record Texto(
            @NotBlank(message = "El título es obligatorio.")
            @Size(max = 255, message = "El título no puede superar 255 caracteres.")
            String titulo,

            @Size(max = 100000, message = "El resumen no puede superar 100000 caracteres.")
            String resumen,

            @Size(max = 30, message = "El ISBN no puede superar 30 caracteres.")
            String isbn,

            @Size(max = 50, message = "La edición no puede superar 50 caracteres.")
            String edicion,

            LocalDate fechapub,

            @NotNull(message = "Selecciona un área.")
            @Positive(message = "La selección de área no es válida.")
            Integer coda,

            @NotNull(message = "Selecciona una editorial.")
            @Positive(message = "La selección de editorial no es válida.")
            Integer code,

            @NotEmpty(message = "Selecciona al menos un autor.")
            @Size(max = 100, message = "Puedes seleccionar hasta 100 autores.")
            List<
                    @NotNull(message = "Selecciona un autor válido.")
                    @Positive(message = "Selecciona un autor válido.")
                    Integer
            > autores,

            @NotEmpty(message = "Selecciona al menos un tipo de texto.")
            @Size(max = 20, message = "Puedes seleccionar hasta 20 tipos de texto.")
            List<
                    @NotNull(message = "Selecciona un tipo de texto válido.")
                    @Valid TipoTexto
            > tipos
    ) {
    }

    // Valida el inventario y el texto al que pertenece el ejemplar.
    public record Ejemplar(
            @NotNull(message = "El número de inventario es obligatorio.")
            @Positive(message = "El número de inventario debe ser mayor que cero.")
            Integer codinv,

            @NotNull(message = "Selecciona un texto.")
            @Positive(message = "Selecciona un texto válido.")
            Integer codt
    ) {
    }

    // Valida el nuevo número de inventario.
    public record Inventario(
            @NotNull(message = "El número de inventario es obligatorio.")
            @Positive(message = "El número de inventario debe ser mayor que cero.")
            Integer codinv
    ) {
    }

    // Valida el préstamo; la fecha de registro sigue generándose en el backend.
    public record Prestamo(
            LocalDateTime fecha,

            @NotNull(message = "Selecciona la fecha inicial del préstamo.")
            LocalDate fini,

            @NotNull(message = "Selecciona la fecha final del préstamo.")
            LocalDate ffin,

            @NotBlank(message = "Selecciona el tipo de préstamo.")
            @Pattern(
                    regexp = "Domicilio|Sala",
                    message = "El tipo de préstamo debe ser Sala o Domicilio."
            )
            String tipopres,

            @NotNull(message = "Selecciona una persona.")
            @Positive(message = "La selección de persona no es válida.")
            Integer codper,

            @NotEmpty(message = "Selecciona al menos un ejemplar.")
            @Size(max = 100, message = "Puedes seleccionar hasta 100 ejemplares por operación.")
            List<
                    @NotNull(message = "Selecciona un ejemplar válido.")
                    @Positive(message = "Selecciona un ejemplar válido.")
                    Integer
            > ejemplares
    ) {
    }

    // Valida el préstamo y los ejemplares que se devolverán.
    public record Devolucion(
            @NotNull(message = "Selecciona un préstamo.")
            @Positive(message = "Selecciona un préstamo válido.")
            Integer codp,

            @NotEmpty(message = "Selecciona al menos un ejemplar.")
            @Size(max = 100, message = "Puedes seleccionar hasta 100 ejemplares por operación.")
            List<
                    @NotNull(message = "Selecciona un ejemplar válido.")
                    @Positive(message = "Selecciona un ejemplar válido.")
                    Integer
            > ejemplares
    ) {
    }
}