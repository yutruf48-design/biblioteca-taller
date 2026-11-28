package com.example.backend.service.circulacion;

import com.example.backend.dto.request.BibliotecaDTO.Ejemplar;
import com.example.backend.repository.circulacion.CirculacionRepository;
import com.example.backend.service.Reglas;
import com.example.backend.exception.NegocioException;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class EjemplarService {

    private final CirculacionRepository repo;

    public EjemplarService(CirculacionRepository repo) {
        this.repo = repo;
    }

    // Valida los filtros y consulta los ejemplares.
    public Object listar(
            Integer codt,
            Integer estado,
            Boolean disponible,
            String q,
            int pagina,
            int tamano
    ) {
        Reglas.estado(estado);
        return repo.ejemplares(codt, estado, disponible, q, pagina, tamano);
    }

    // Consulta un ejemplar por su inventario.
    public Object obtener(int id) {
        return repo.ejemplar(id, false);
    }

    // Crea un ejemplar asociado a un texto activo.
    /*@Transactional
    public Object crear(Ejemplar dto) {
        repo.textoActivo(dto.codt());
        repo.crearEjemplar(dto.codinv(), dto.codt());

        return repo.ejemplar(dto.codinv(), false);
    }*/
    // Crea un ejemplar cuando el texto está activo y el inventario está libre.
@Transactional
public Object crear(Ejemplar dto) {
    repo.textoActivo(dto.codt());

    comprobarInventarioLibre(dto.codinv());

    repo.crearEjemplar(
            dto.codinv(),
            dto.codt()
    );

    return repo.ejemplar(dto.codinv(), false);
}
    // Corrige el inventario conservando sus relaciones históricas.
    /*@Transactional
    public Object renumerar(int id, int nuevo) {
        var ejemplar = repo.ejemplar(id, true);

        Reglas.exigir(
                Boolean.TRUE.equals(ejemplar.get("disponible")),
                "Devuelve el ejemplar antes de cambiar su inventario"
        );

        repo.renumerar(id, nuevo);
        return repo.ejemplar(nuevo, false);
    }*/
// Cambia el inventario cuando el ejemplar está disponible.
@Transactional
public Object renumerar(int id, int nuevo) {
    var ejemplar = repo.ejemplar(id, true);

    // Conservar el inventario no modifica el ejemplar.
    if (id == nuevo) {
        return ejemplar;
    }

    if (!Boolean.TRUE.equals(ejemplar.get("disponible"))) {
        throw new NegocioException(
                409,
                "EJEMPLAR_PRESTADO",
                "Devuelve el ejemplar antes de cambiar su número de inventario."
        );
    }

    comprobarInventarioLibre(nuevo);

    repo.renumerar(id, nuevo);

    return repo.ejemplar(nuevo, false);
}
    // Cambia el estado e impide dar de baja un ejemplar prestado.
    /*@Transactional
    public Object estado(int id, int estado) {
        var ejemplar = repo.ejemplar(id, true);

        if (estado == 0) {
            Reglas.exigir(
                    Boolean.TRUE.equals(ejemplar.get("disponible")),
                    "No se puede dar de baja un ejemplar prestado"
            );
        }

        repo.estadoEjemplar(id, estado);
        return repo.ejemplar(id, false);
    }*/
   // Cambia el estado e impide dar de baja un ejemplar prestado.
@Transactional
public Object estado(int id, int estado) {
    Reglas.estado(estado);

    var ejemplar = repo.ejemplar(id, true);

    if (estado == 0
            && !Boolean.TRUE.equals(ejemplar.get("disponible"))) {

        throw new NegocioException(
                409,
                "EJEMPLAR_PRESTADO",
                "No se puede dar de baja un ejemplar con un préstamo pendiente. "
                        + "Registra primero su devolución."
        );
    }

    repo.estadoEjemplar(id, estado);

    return repo.ejemplar(id, false);
}
    // Comparte el mismo error al crear y al cambiar un inventario.
private void comprobarInventarioLibre(int inventario) {
    if (repo.existeInventario(inventario)) {
        String mensaje = "Este número de inventario ya está registrado.";

        throw new NegocioException(
                409,
                "INVENTARIO_DUPLICADO",
                mensaje,
                java.util.Map.of("codinv", mensaje)
        );
    }
}
}
