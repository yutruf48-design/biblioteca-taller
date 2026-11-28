package com.example.backend.service.personas;

import com.example.backend.dto.request.BibliotecaDTO.Acceso;
import com.example.backend.dto.request.BibliotecaDTO.Clave;
import com.example.backend.dto.request.BibliotecaDTO.Persona;
import com.example.backend.repository.personas.PersonaGestionRepository;
import com.example.backend.service.Reglas;
//nueva linea 
import com.example.backend.exception.NegocioException;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
//mesaje de confirmacion
import com.example.backend.exception.GlobalExceptionHandler;
import java.util.Map;

@Service
public class PersonaGestionService {

    private final PersonaGestionRepository repo;
    private final PasswordEncoder encoder;

    public PersonaGestionService(
            PersonaGestionRepository repo,
            PasswordEncoder encoder
    ) {
        this.repo = repo;
        this.encoder = encoder;
    }

    // Valida el filtro de estado y consulta las personas.
    public Object listar(
            String q,
            Integer estado,
            String tipo,
            int pagina,
            int tamano
    ) {
        Reglas.estado(estado);
        return repo.listar(q, estado, tipo, pagina, tamano);
    }

    // Consulta los datos completos de una persona.
    public Map<String, Object> obtener(int id) {
        return repo.obtener(id);
    }

    // Guarda la persona, su identificación y sus teléfonos juntos.
    /*@Transactional
    public Object guardar(Integer id, Persona dto) {
        if (id != null) {
            repo.bloquear(id);
        }

        if (dto.telefonos() != null) {
            Reglas.exigir(
                    dto.telefonos().stream()
                            .map(String::trim)
                            .distinct()
                            .count() == dto.telefonos().size(),
                    "No repitas números de teléfono"
            );
        }

        return repo.obtener(repo.guardar(id, dto));
    }*/
   // Valida y guarda los datos de la persona dentro de una sola transacción.
@Transactional
public Object guardar(Integer id, Persona dto) {
    // Al editar, comprueba que la persona exista y bloquea su fila.
    if (id != null) {
        repo.bloquear(id);
    }

    // Permite conservar la propia cédula, pero rechaza la de otra persona.
    if (repo.cedulaEnOtraPersona(dto.ci(), id)) {
        String mensaje = "Esta cédula ya está registrada en otra persona.";

        throw new NegocioException(
                409,
                "CEDULA_DUPLICADA",
                mensaje,
                Map.of("ci", mensaje)
        );
    }

    // Detecta teléfonos repetidos después de quitar espacios exteriores.
    if (dto.telefonos() != null) {
        long cantidadDistinta = dto.telefonos().stream()
                .map(String::trim)
                .distinct()
                .count();

        if (cantidadDistinta != dto.telefonos().size()) {
            String mensaje = "No repitas el mismo número de teléfono.";

            throw new NegocioException(
                    400,
                    "TELEFONO_REPETIDO",
                    mensaje,
                    Map.of("telefonos", mensaje)
            );
        }
    }

    int idGuardado = repo.guardar(id, dto);
    //////
// Devuelve la persona recién guardada con un mensaje de confirmación.
////
    var persona = repo.obtener(idGuardado);
    persona.put("mensaje", GlobalExceptionHandler.DATOS_GUARDADOS);
    return persona;
}

    // Activa o da de baja a la persona sin borrar su historial.
    @Transactional
    public Object estado(int id, int estado) {
        repo.bloquear(id);
        repo.estado(id, estado);

        return repo.obtener(id);
    }

    // Asigna credenciales a una persona activa que todavía no tiene cuenta.
    /*@Transactional
    public Object acceso(int id, Acceso dto) {
        repo.bloquear(id);

        var persona = repo.obtener(id);

        Reglas.exigir(
                persona.get("login") == null,
                "La persona ya tiene cuenta"
        );

        Reglas.exigir(
                Reglas.numero(persona, "estado") == 1,
                "La persona está dada de baja"
        );

        Reglas.password(dto.passwd());

        repo.acceso(
                id,
                dto.login(),
                encoder.encode(dto.passwd())
        );

        return repo.usuario(dto.login());
    }*/
   // Asigna una cuenta a una persona activa que todavía no tiene acceso.
@Transactional
public Object acceso(int id, Acceso dto) {
    repo.bloquear(id);

    var persona = repo.obtener(id);

    // Cada persona puede tener una sola cuenta.
    if (persona.get("login") != null) {
        throw new NegocioException(
                409,
                "PERSONA_CON_CUENTA",
                "Esta persona ya tiene una cuenta de acceso."
        );
    }

    // No permite asignar acceso a una persona dada de baja.
    if (Reglas.numero(persona, "estado") != 1) {
        throw new NegocioException(
                409,
                "PERSONA_INACTIVA",
                "La persona está dada de baja. Actívala antes de asignarle una cuenta."
        );
    }

    // Comprueba el usuario antes de intentar insertarlo.
    if (repo.existeUsuario(dto.login())) {
        String mensaje = "Este nombre de usuario ya existe. Elige otro.";

        throw new NegocioException(
                409,
                "USUARIO_DUPLICADO",
                mensaje,
                Map.of("login", mensaje)
        );
    }

    // Comprueba las reglas de contraseña, incluido el límite en bytes.
    Reglas.password(dto.passwd());

    repo.acceso(
            id,
            dto.login(),
            encoder.encode(dto.passwd())
    );

    return repo.usuario(dto.login());
}

    // Restablece la contraseña y cierra las sesiones anteriores.
    @Transactional
    public Object clave(String login, Clave dto) {
        repo.usuario(login);
        Reglas.password(dto.passwd());

        repo.clave(
                login,
                encoder.encode(dto.passwd())
        );

        return Map.of(
                "message",
                "Contraseña actualizada; sesiones anteriores cerradas"
        );
    }

    // Habilita o deshabilita una cuenta de usuario.
    @Transactional
    public Object estadoUsuario(String login, int estado) {
        repo.usuario(login);
        repo.estadoUsuario(login, estado);

        return repo.usuario(login);
    }

    // Consulta las cuentas mediante una búsqueda paginada.
    public Object usuarios(String q, int pagina, int tamano) {
        return repo.usuarios(q, pagina, tamano);
    }
}