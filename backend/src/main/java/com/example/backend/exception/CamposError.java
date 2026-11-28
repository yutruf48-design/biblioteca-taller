package com.example.backend.exception;

// Traduce nombres internos a etiquetas comprensibles para los formularios.
public final class CamposError {

    private CamposError() {
    }

    // Agrupa los campos de listas para no mostrar rutas internas.
    public static String nombre(String campo) {
        if (campo == null) {
            return "Dato";
        }

        if (campo.equals("telefonos") || campo.startsWith("telefonos[")) {
            return "Teléfonos";
        }

        if (campo.equals("autores") || campo.startsWith("autores[")) {
            return "Autores";
        }

        if (campo.equals("tipos") || campo.startsWith("tipos[")) {
            return "Tipos de texto";
        }

        if (campo.equals("ejemplares") || campo.startsWith("ejemplares[")) {
            return "Ejemplares";
        }

        // Relaciona los nombres del backend con las etiquetas de la pantalla.
        return switch (campo) {
            case "nombre" -> "Nombre";
            case "ap" -> "Apellido paterno";
            case "am" -> "Apellido materno";
            case "genero" -> "Género";
            case "tipoper" -> "Tipo de persona";
            case "ci" -> "Cédula";
            case "login" -> "Usuario";
            case "passwd", "passwdDentroLimite" -> "Contraseña";
            case "estado" -> "Estado";
            case "sw" -> "Clasificación física o digital";
            case "titulo" -> "Título";
            case "resumen" -> "Resumen";
            case "isbn" -> "ISBN";
            case "edicion" -> "Edición";
            case "fechapub" -> "Fecha de publicación";
            case "fecha" -> "Fecha de registro";
            case "fini" -> "Fecha inicial";
            case "ffin" -> "Fecha final";
            case "desde" -> "Fecha desde";
            case "hasta" -> "Fecha hasta";
            case "tipopres" -> "Tipo de préstamo";
            case "codper" -> "Persona";
            case "codinv" -> "Número de inventario";
            case "codt", "texto" -> "Texto";
            case "coda" -> "Área";
            case "code" -> "Editorial";
            case "codtipo", "tipo" -> "Tipo de texto";
            case "codp" -> "Préstamo";
            case "codd" -> "Devolución";
            case "docum" -> "Documento";
            case "archivo", "foto" -> "Archivo";
            case "pagina" -> "Página";
            case "tamano" -> "Cantidad de resultados por página";
            case "disponible" -> "Disponibilidad";
            case "pendientes" -> "Filtro de pendientes";
            case "asignado" -> "Filtro de asignación";
            case "rol" -> "Rol";
            case "q" -> "Búsqueda";
            case "autor" -> "Autor";
            case "id", "padre", "hijo" -> "Registro seleccionado";
            default -> "Dato";
        };
    }
}