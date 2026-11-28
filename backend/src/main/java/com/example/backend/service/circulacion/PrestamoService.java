package com.example.backend.service.circulacion;

import com.example.backend.dto.request.BibliotecaDTO.Prestamo;
import com.example.backend.repository.circulacion.CirculacionRepository;
import com.example.backend.service.Reglas;
import com.example.backend.exception.NegocioException;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
//ya no es nesesario el uso de este import 
//import java.time.LocalDateTime;
import java.util.Map;

@Service
public class PrestamoService {

    private final CirculacionRepository repo;

    public PrestamoService(CirculacionRepository repo) {
        this.repo = repo;
    }

    // Valida los filtros y consulta los préstamos.
    public Object listar(
            String q,
            LocalDate desde,
            LocalDate hasta,
            Integer estado,
            Boolean pendientes,
            int pagina,
            int tamano
    ) {
        rango(desde, hasta);
        Reglas.estado(estado);

        return repo.prestamos(
                q, desde, hasta, estado, null, pendientes, pagina, tamano
        );
    }

    // Comprueba que la fecha final no sea anterior a la inicial.
    /*public static void rango(LocalDate desde, LocalDate hasta) {
        Reglas.exigir(
                desde == null || hasta == null || !hasta.isBefore(desde),
                "La fecha final no puede ser anterior a la inicial"
        );
    }*/
// Comprueba el orden de las fechas, tanto en filtros como en préstamos.
public static void rango(LocalDate desde, LocalDate hasta) {
    if (desde != null && hasta != null && hasta.isBefore(desde)) {
        throw new NegocioException(
                400,
                "RANGO_FECHAS_INVALIDO",
                "La fecha final no puede ser anterior a la fecha inicial."
        );
    }
}   
    // Obtiene la cabecera y los detalles del préstamo.
    public Map<String, Object> obtener(int id) {
        var prestamo = repo.prestamo(id, false);
        prestamo.put("detalles", repo.detallesPrestamo(id));

        return prestamo;
    }

    // Bloquea y comprueba los ejemplares antes de registrar el préstamo.
    @Transactional
    public Object crear(Prestamo dto, String login) {
        rango(dto.fini(), dto.ffin());
        //se elimina para poder usar las nuevas reglas
        /*Reglas.exigir(
                dto.fecha() == null
                        || !dto.fecha().isAfter(LocalDateTime.now().plusMinutes(5)),
                "La fecha de registro no puede estar en el futuro"
        );*/

        repo.personaActiva(dto.codper());

        var ids = Reglas.ids(dto.ejemplares());

        for (int id : ids) {
            var ejemplar = repo.ejemplar(id, true);

            Reglas.exigir(
                    Boolean.TRUE.equals(ejemplar.get("disponible"))
                            && Reglas.numero(ejemplar, "estado") == 1
                            && Reglas.numero(ejemplar, "texto_estado") == 1,
                    "Ejemplar " + id + " no disponible"
            );
        }

        int prestamo = repo.crearPrestamo(dto, login);

        for (int id : ids) {
            repo.prestar(prestamo, id);
        }

        return obtener(prestamo);
    }

    // Anula el préstamo y libera sus ejemplares pendientes.
    /*@Transactional
    public Object anular(int id) {
        var prestamo = repo.prestamo(id, true);

        Reglas.exigir(
                Reglas.numero(prestamo, "estado") == 1,
                "El préstamo ya está anulado"
        );

        for (var detalle : repo.detallesPrestamo(id)) {
            if (Reglas.numero(detalle, "estado") == 1) {
                repo.ejemplar(Reglas.numero(detalle, "codinv"), true);
            }
        }

        repo.anularPrestamo(id);
        return obtener(id);
    }*/
// Anula el préstamo y libera únicamente sus ejemplares pendientes.
@Transactional
public Object anular(int id) {
    var prestamo = repo.prestamo(id, true);

    if (Reglas.numero(prestamo, "estado") != 1) {
        throw new NegocioException(
                409,
                "PRESTAMO_YA_ANULADO",
                "Este préstamo ya está anulado. Actualiza la lista."
        );
    }

    for (var detalle : repo.detallesPrestamo(id)) {
        if (Reglas.numero(detalle, "estado") == 1) {
            repo.ejemplar(
                    Reglas.numero(detalle, "codinv"),
                    true
            );
        }
    }

    repo.anularPrestamo(id);

    return obtener(id);
}
/////////////////////////////
    // Lista los préstamos de la persona vinculada al usuario conectado.
    public Object propios(String login, int pagina, int tamano) {
        return repo.prestamos(
                "", null, null, null,
                repo.personaUsuario(login), null, pagina, tamano
        );
    }

    // Permite consultar un préstamo propio y rechaza los ajenos.
    public Object propio(int id, String login) {
        var prestamo = obtener(id);

        if (Reglas.numero(prestamo, "codper") != repo.personaUsuario(login)) {
            throw new AccessDeniedException("No es tu préstamo");
        }

        return prestamo;
    }

    // Busca personas activas para prestarles ejemplares.
    public Object prestatarios(String q, int pagina, int tamano) {
        return repo.prestatarios(q, pagina, tamano);
    }
    ////////////////////////////////////////////////////////////////////
    // Explica qué condición impide utilizar el ejemplar.
public static void exigirDisponible(
        Map<String, Object> ejemplar,
        int inventario
) {
    String codigo;
    String mensaje;

    if (Reglas.numero(ejemplar, "estado") != 1) {
        codigo = "EJEMPLAR_INACTIVO";
        mensaje = "El ejemplar " + inventario
                + " está dado de baja. Actívalo antes de continuar.";

    } else if (Reglas.numero(ejemplar, "texto_estado") != 1) {
        codigo = "TEXTO_INACTIVO";
        mensaje = "El texto del ejemplar " + inventario
                + " está dado de baja. Actívalo antes de continuar.";

    } else if (!Boolean.TRUE.equals(ejemplar.get("disponible"))) {
        codigo = "EJEMPLAR_NO_DISPONIBLE";
        mensaje = "El ejemplar " + inventario
                + " no está disponible. Actualiza la lista y revisa sus préstamos.";

    } else {
        return;
    }

    throw new NegocioException(
            409,
            codigo,
            mensaje,
            Map.of("ejemplares", mensaje)
    );
}
}