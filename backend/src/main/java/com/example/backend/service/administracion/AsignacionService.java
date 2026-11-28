package com.example.backend.service.administracion;

import com.example.backend.repository.administracion.AsignacionRepository;
import com.example.backend.repository.administracion.AsignacionRepository.Relacion;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;

@Service
public class AsignacionService {

    private final AsignacionRepository repo;

    public AsignacionService(AsignacionRepository repo) {
        this.repo = repo;
    }

    // Comprueba el registro principal y consulta sus opciones de asignación.
    public Object listar(
            Relacion r,
            Object id,
            String q,
            Boolean asignado,
            int pagina,
            int tamano
    ) {
        repo.padre(r, id, false);

        return repo.listar(
                r, id, q, asignado, pagina, tamano
        );
    }

    // Valida los registros y confirma una asignación o su eliminación.
    @Transactional
    public Object asignar(
            Relacion r,
            Object padre,
            int hijo,
            boolean asignar
    ) {
        repo.padre(r, padre, asignar);
        repo.hijo(r, hijo, asignar);
        repo.asignar(r, padre, hijo, asignar);

        return Map.of("asignado", asignar);
    }

    // Consulta los procesos definidos en el sistema.
    public Object procesos(String q, int pagina, int tamano) {
        return repo.procesos(q, pagina, tamano);
    }
}
