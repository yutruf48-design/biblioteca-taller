package com.example.backend.service.archivos;

import com.example.backend.repository.personas.PersonaGestionRepository;
import com.example.backend.exception.NegocioException;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.util.Map;

@Service
public class FotoService {

    private final ArchivoService archivos;
    private final PersonaGestionRepository personas;

    public FotoService(
            ArchivoService archivos,
            PersonaGestionRepository personas
    ) {
        this.archivos = archivos;
        this.personas = personas;
    }

    // Guarda la foto y elimina el archivo nuevo si la transacción se revierte.
    @Transactional
    public Object guardar(int id, MultipartFile file) throws IOException {
        personas.bloquear(id);

        String nombre = archivos.guardar(file, false);

        TransactionSynchronizationManager.registerSynchronization(
                new TransactionSynchronization() {
                    @Override
                    public void afterCompletion(int status) {
                        if (status != STATUS_COMMITTED) {
                            try {
                                archivos.eliminarNuevo(nombre, false);
                            } catch (IOException ignored) {
                            }
                        }
                    }
                }
        );

        personas.foto(id, nombre);

        return Map.of(
                "foto", nombre,
                "url", "/api/personas/" + id + "/foto"
        );
    }

    // Obtiene el archivo de foto asociado a la persona.
    /*public byte[] leer(int id) throws IOException {
        var persona = personas.obtener(id);
        Object foto = persona.get("foto");

        if (foto == null) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "La persona no tiene foto"
            );
        }

        return archivos.leer((String) foto, false);
    }*/
   // Comprueba que la persona tenga una foto antes de buscar el archivo.
public byte[] leer(int id) throws IOException {
    var persona = personas.obtener(id);
    Object foto = persona.get("foto");

    if (foto == null || foto.toString().isBlank()) {
        throw new NegocioException(
                404,
                "FOTO_NO_ASIGNADA",
                "Esta persona todavía no tiene una foto."
        );
    }

    return archivos.leer((String) foto, false);
}
}