package com.example.backend.service.archivos;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;
import com.example.backend.exception.NegocioException;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.UUID;

@Service
public class ArchivoService {

    private final Path raiz;

    public ArchivoService(@Value("${app.storage.path}") String ruta) {
        raiz = Path.of(ruta).toAbsolutePath().normalize();
    }

    // Comprueba tamaño y cabecera, y guarda el archivo con un nombre generado.
    public String guardar(MultipartFile archivo, boolean pdf) throws IOException {
        /*if (archivo.isEmpty() || archivo.getSize() > 20 * 1024 * 1024) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Archivo vacío o superior a 20 MB"
            );
        }*/
       // Rechaza archivos vacíos antes de intentar leerlos.
if (archivo == null || archivo.isEmpty()) {
    throw new NegocioException(
            400,
            "ARCHIVO_VACIO",
            "El archivo está vacío. Selecciona otro archivo."
    );
}

// Distingue el exceso de tamaño de los demás problemas.
if (archivo.getSize() > 20L * 1024 * 1024) {
    throw new NegocioException(
            413,
            "ARCHIVO_DEMASIADO_GRANDE",
            "El archivo supera el límite de 20 MB."
    );
}
        byte[] bytes = archivo.getBytes();
        String extension;

        if (pdf
                && bytes.length >= 5
                && new String(bytes, 0, 5, StandardCharsets.US_ASCII)
                .equals("%PDF-")) {
            extension = ".pdf";
        } else if (!pdf
                && bytes.length >= 8
                && bytes[0] == (byte) 137
                && bytes[1] == 80
                && bytes[2] == 78
                && bytes[3] == 71
                && bytes[4] == 13
                && bytes[5] == 10
                && bytes[6] == 26
                && bytes[7] == 10) {
            extension = ".png";
        } else if (!pdf
                && bytes.length >= 3
                && bytes[0] == (byte) 255
                && bytes[1] == (byte) 216
                && bytes[2] == (byte) 255) {
            extension = ".jpg";
        } else {
            /*throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    pdf
                            ? "Solo se admiten documentos PDF"
                            : "Solo se admiten fotos JPG o PNG"
            );*/
throw new NegocioException(
        400,
        "TIPO_ARCHIVO_INVALIDO",
        pdf
                ? "Solo se admiten documentos PDF."
                : "Solo se admiten fotos JPG o PNG."
);
        }

        String nombre = UUID.randomUUID() + extension;
        Path path = ruta(nombre, pdf);

        Files.createDirectories(path.getParent());
        Files.write(path, bytes, StandardOpenOption.CREATE_NEW);

        return nombre;
    }

    // Construye una ruta dentro de la carpeta permitida.
    /*private Path ruta(String nombre, boolean pdf) {
        if (nombre == null
                || !nombre.matches("[A-Za-z0-9_.-]{1,200}")
                || nombre.contains("..")) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Nombre de archivo inválido"
            );
        }

        Path base = raiz.resolve(pdf ? "pdf" : "fotos");
        Path file = base.resolve(nombre).normalize();

        if (!file.startsWith(base)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Ruta no permitida"
            );
        }

        return file;
    }*/
   // Construye una ruta dentro de la carpeta permitida.
private Path ruta(String nombre, boolean pdf) {
    if (nombre == null
            || !nombre.matches("[A-Za-z0-9_.-]{1,200}")
            || nombre.contains("..")) {

        throw new NegocioException(
                400,
                "NOMBRE_ARCHIVO_INVALIDO",
                "La referencia del archivo no es válida. Vuelve a cargarlo."
        );
    }

    Path base = raiz.resolve(pdf ? "pdf" : "fotos");
    Path file = base.resolve(nombre).normalize();

    if (!file.startsWith(base)) {
        throw new NegocioException(
                400,
                "RUTA_ARCHIVO_INVALIDA",
                "La referencia del archivo no es válida. Vuelve a cargarlo."
        );
    }

    return file;
}
    // Comprueba si el PDF indicado existe en el almacenamiento.
    /*public boolean existePdf(String nombre) {
        return nombre != null
                && nombre.endsWith(".pdf")
                && Files.isRegularFile(ruta(nombre, true));
    }*/
   // Comprueba que la referencia sea válida y que el PDF exista.
public boolean existePdf(String nombre) {
    return nombre != null
            && nombre.matches("[A-Za-z0-9_.-]{1,200}")
            && !nombre.contains("..")
            && nombre.endsWith(".pdf")
            && Files.isRegularFile(ruta(nombre, true));
}
    // Lee el contenido de un archivo existente.
   /* public byte[] leer(String nombre, boolean pdf) throws IOException {
        Path path = ruta(nombre, pdf);

        if (!Files.isRegularFile(path)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Archivo no encontrado en storage"
            );
        }

        return Files.readAllBytes(path);
    }*/

    // Elimina un archivo nuevo cuando se necesita deshacer su guardado.
    public void eliminarNuevo(String nombre, boolean pdf) throws IOException {
        Files.deleteIfExists(ruta(nombre, pdf));
    }
   // Lee el archivo y distingue entre un documento o una foto inexistentes.
public byte[] leer(String nombre, boolean pdf) throws IOException {
    Path path = ruta(nombre, pdf);

    if (!Files.isRegularFile(path)) {
        throw new NegocioException(
                404,
                "ARCHIVO_NO_ENCONTRADO",
                pdf
                        ? "El documento PDF no está disponible. Contacta al administrador."
                        : "La foto no está disponible. Vuelve a cargarla."
        );
    }

    return Files.readAllBytes(path);
}
}