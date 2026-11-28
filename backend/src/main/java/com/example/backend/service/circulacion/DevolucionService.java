package com.example.backend.service.circulacion;

import com.example.backend.dto.request.BibliotecaDTO.Devolucion;
import com.example.backend.repository.circulacion.CirculacionRepository;
import com.example.backend.service.Reglas;
import com.example.backend.exception.NegocioException;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Map;

@Service
public class DevolucionService {

    private final CirculacionRepository repo;

    public DevolucionService(CirculacionRepository repo) {
        this.repo = repo;
    }

    // Valida los filtros y consulta las devoluciones.
    public Object listar(
            String q,
            LocalDate desde,
            LocalDate hasta,
            Integer estado,
            int pagina,
            int tamano
    ) {
        PrestamoService.rango(desde, hasta);
        Reglas.estado(estado);

        return repo.devoluciones(q, desde, hasta, estado, pagina, tamano);
    }

    // Obtiene la cabecera y los detalles de la devolución.
    public Map<String, Object> obtener(int id) {
        var devolucion = repo.devolucion(id, false);
        devolucion.put("detalles", repo.detallesDevolucion(id));

        return devolucion;
    }

    // Registra la devolución de los ejemplares seleccionados.
    /*@Transactional
    public Object crear(Devolucion dto, String login) {
        var prestamo = repo.prestamo(dto.codp(), true);

        Reglas.exigir(
                Reglas.numero(prestamo, "estado") == 1,
                "Préstamo anulado"
        );

        var ids = Reglas.ids(dto.ejemplares());

        for (int id : ids) {
            repo.ejemplar(id, true);

            Reglas.exigir(
                    repo.pendiente(dto.codp(), id),
                    "El ejemplar " + id
                            + " no pertenece a los pendientes de este préstamo"
            );
        }

        int devolucion = repo.crearDevolucion(dto.codp(), login);

        for (int id : ids) {
            repo.devolver(devolucion, id);
        }

        return obtener(devolucion);
    }*/
// Registra únicamente ejemplares que siguen pendientes en el préstamo.
@Transactional
public Object crear(Devolucion dto, String login) {
    var prestamo = repo.prestamo(dto.codp(), true);

    if (Reglas.numero(prestamo, "estado") != 1) {
        throw new NegocioException(
                409,
                "PRESTAMO_ANULADO",
                "No se pueden registrar devoluciones de un préstamo anulado."
        );
    }

    var ids = Reglas.ids(dto.ejemplares());

    for (int id : ids) {
        repo.ejemplar(id, true);

        if (!repo.pendiente(dto.codp(), id)) {
            String mensaje = "El ejemplar " + id
                    + " no está pendiente en este préstamo. "
                    + "Puede haber sido devuelto o pertenecer a otro préstamo.";

            throw new NegocioException(
                    409,
                    "EJEMPLAR_NO_PENDIENTE",
                    mensaje,
                    Map.of("ejemplares", mensaje)
            );
        }
    }

    int devolucion = repo.crearDevolucion(dto.codp(), login);

    for (int id : ids) {
        repo.devolver(devolucion, id);
    }

    return obtener(devolucion);
}
    // Anula la devolución completa si sus ejemplares pueden volver al préstamo.
    /*@Transactional
    public Object anular(int id) {
        int prestamoId = Reglas.numero(
                repo.devolucion(id, false),
                "codp"
        );

        var prestamo = repo.prestamo(prestamoId, true);
        var devolucion = repo.devolucion(id, true);

        Reglas.exigir(
                Reglas.numero(prestamo, "estado") == 1,
                "No puedes reabrir detalles de un préstamo anulado"
        );

        Reglas.exigir(
                Reglas.numero(devolucion, "estado") == 1,
                "La devolución ya está anulada"
        );

        var detalles = repo.detallesDevolucion(id);

        for (var detalle : detalles) {
            int inventario = Reglas.numero(detalle, "codinv");
            var ejemplar = repo.ejemplar(inventario, true);

            Reglas.exigir(
                    Boolean.TRUE.equals(ejemplar.get("disponible"))
                            && Reglas.numero(ejemplar, "estado") == 1
                            && Reglas.numero(ejemplar, "texto_estado") == 1,
                    "Ejemplar " + inventario
                            + " prestado nuevamente o inactivo: no se puede anular"
            );

            Reglas.exigir(
                    !repo.pendiente(prestamoId, inventario),
                    "El ejemplar ya está pendiente"
            );
        }

        for (var detalle : detalles) {
            repo.reabrirDetalle(
                    prestamoId,
                    Reglas.numero(detalle, "codinv")
            );
        }

        repo.anularDevolucion(id);
        return obtener(id);
    }*/
   // Anula una devolución si sus ejemplares pueden volver al préstamo original.
@Transactional
public Object anular(int id) {
    int prestamoId = Reglas.numero(
            repo.devolucion(id, false),
            "codp"
    );

    // Conserva el orden de bloqueo: préstamo, devolución y ejemplares.
    var prestamo = repo.prestamo(prestamoId, true);
    var devolucion = repo.devolucion(id, true);

    if (Reglas.numero(prestamo, "estado") != 1) {
        throw new NegocioException(
                409,
                "PRESTAMO_ANULADO",
                "No se puede anular esta devolución porque su préstamo está anulado."
        );
    }

    if (Reglas.numero(devolucion, "estado") != 1) {
        throw new NegocioException(
                409,
                "DEVOLUCION_YA_ANULADA",
                "Esta devolución ya está anulada. Actualiza la lista."
        );
    }

    var detalles = repo.detallesDevolucion(id);

    // Comprueba todos los ejemplares antes de reabrir los detalles.
    for (var detalle : detalles) {
        int inventario = Reglas.numero(detalle, "codinv");
        var ejemplar = repo.ejemplar(inventario, true);

        PrestamoService.exigirDisponible(ejemplar, inventario);

        if (repo.pendiente(prestamoId, inventario)) {
            throw new NegocioException(
                    409,
                    "EJEMPLAR_YA_PENDIENTE",
                    "El ejemplar " + inventario
                            + " ya figura como pendiente en el préstamo. "
                            + "Actualiza la información antes de continuar."
            );
        }
    }

    for (var detalle : detalles) {
        repo.reabrirDetalle(
                prestamoId,
                Reglas.numero(detalle, "codinv")
        );
    }

    repo.anularDevolucion(id);

    return obtener(id);
}
}