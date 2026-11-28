package com.example.backend.service.catalogo;

import com.example.backend.repository.catalogo.CatalogoRepository;
import com.example.backend.repository.catalogo.CatalogoRepository.Tabla;
import com.example.backend.service.Reglas;
import com.example.backend.exception.NegocioException;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;

@Service
public class CatalogoService {

    private final CatalogoRepository repo;

    public CatalogoService(CatalogoRepository repo) {
        this.repo = repo;
    }

    // Valida el filtro de estado y consulta el catálogo.
    public Object listar(
            Tabla t,
            String q,
            Integer estado,
            int pagina,
            int tamano
    ) {
        Reglas.estado(estado);
        return repo.listar(t, q, estado, pagina, tamano);
    }

    // Obtiene un registro o responde que no existe.
    public Map<String, Object> obtener(Tabla t, int id) {
        return repo.obtener(t, id);
    }

    // Valida y guarda un registro del catálogo indicado.
    /*@Transactional
    public Object guardar(
            Tabla t,
            Integer id,
            String nombre,
            String ap,
            String am,
            String genero,
            Integer sw
    ) {
        if (id != null) {
            repo.obtener(t, id);
        }

        if (t == Tabla.ROLES || t == Tabla.MENUS) {
            Reglas.exigir(
                    nombre.trim().length() <= 50,
                    "El nombre admite hasta 50 caracteres"
            );
        }

        if (t == Tabla.TIPOS && id != null && sw == 1) {
            Reglas.exigir(
                    !repo.tieneTextosSinDocumento(id),
                    "El tipo tiene textos sin documento: no puede convertirse en digital"
            );
        }

        int key = repo.guardar(t, id, nombre, ap, am, genero, sw);

        return repo.obtener(t, key);
    }*/
   // Valida las condiciones particulares del catálogo y guarda sus datos.
@Transactional
public Object guardar(
        Tabla t,
        Integer id,
        String nombre,
        String ap,
        String am,
        String genero,
        Integer sw
) {
    if (id != null) {
        repo.obtener(t, id);
    }

    // Roles y menús tienen un límite de 50 caracteres.
    if ((t == Tabla.ROLES || t == Tabla.MENUS)
            && nombre.trim().length() > 50) {

        String mensaje = "El nombre no puede superar 50 caracteres.";

        throw new NegocioException(
                400,
                "NOMBRE_DEMASIADO_LARGO",
                mensaje,
                Map.of("nombre", mensaje)
        );
    }

    // Comprueba los documentos de los textos antes de convertir su tipo.
    if (t == Tabla.TIPOS
            && id != null
            && Integer.valueOf(1).equals(sw)
            && repo.tieneTextosSinDocumento(id)) {

        String mensaje = "Este tipo tiene textos sin documento PDF. "
                + "Completa sus documentos antes de convertirlo en digital.";

        throw new NegocioException(
                409,
                "TIPO_CON_TEXTOS_SIN_DOCUMENTO",
                mensaje,
                Map.of("sw", mensaje)
        );
    }

    int key = repo.guardar(
            t,
            id,
            nombre,
            ap,
            am,
            genero,
            sw
    );

    return repo.obtener(t, key);
}

    // Activa o desactiva un registro existente.
    @Transactional
    public Object estado(Tabla t, int id, int estado) {
        Reglas.estado(estado);
        repo.obtener(t, id);
        repo.estado(t, id, estado);

        return repo.obtener(t, id);
    }
    //usado en el examen
    /*@Transactional
    public Object guardarEditorial(Integer id, String nombre, Integer nivel) {
        if (id != null) {
            repo.obtener(Tabla.EDITORIALES, id);
        }

        int codigo = repo.guardarEditorial(id, nombre, nivel);

        return repo.obtener(Tabla.EDITORIALES, codigo);
    }*/
}