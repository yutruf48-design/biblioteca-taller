package com.example.backend.service.impl;

import com.example.backend.dto.request.LoginRequestDTO;
import com.example.backend.dto.request.RegistroUsuarioRequestDTO;
import com.example.backend.dto.response.LoginResponseDTO;
import com.example.backend.dto.response.UsuarioResponseDTO;
import com.example.backend.model.PersonaE;
import com.example.backend.model.UsuarioE;
import com.example.backend.repository.PersonaRepo;
import com.example.backend.repository.UsuarioRegistroRepo;
import com.example.backend.repository.UsuarioRepo;
import com.example.backend.security.jwt.JwtUtils;
import com.example.backend.service.IUsuarioService;
import com.example.backend.exception.NegocioException;
import com.example.backend.service.Reglas;

import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.beans.factory.annotation.Value;
//import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
//import org.springframework.web.server.ResponseStatusException;



@Service
public class UsuarioServiceImpl implements IUsuarioService {

    private static final Logger log =
            LoggerFactory.getLogger(UsuarioServiceImpl.class);

    @Value("${app.registration.enabled:true}")
    private boolean registroHabilitado;

    private final PersonaRepo personaRepo;
    private final UsuarioRepo usuarioRepo;
    private final UsuarioRegistroRepo usuarioRegistroRepo;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtUtils jwtUtils;

    // Recibe los repositorios y las herramientas de autenticación.
    public UsuarioServiceImpl(
            PersonaRepo personaRepo,
            UsuarioRepo usuarioRepo,
            UsuarioRegistroRepo usuarioRegistroRepo,
            PasswordEncoder passwordEncoder,
            AuthenticationManager authenticationManager,
            JwtUtils jwtUtils
    ) {
        this.personaRepo = personaRepo;
        this.usuarioRepo = usuarioRepo;
        this.usuarioRegistroRepo = usuarioRegistroRepo;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtUtils = jwtUtils;
    }

    // Registra una cuenta pública con la contraseña protegida.
    /*@Override
    @Transactional
    public UsuarioResponseDTO registrarUsuarioConPersona(
            RegistroUsuarioRequestDTO dto
    ) {
        if (!registroHabilitado) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Registro público deshabilitado"
            );
        }

        if (usuarioRepo.existsById(dto.getLogin())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "El login ya está registrado"
            );
        }

        PersonaE persona = new PersonaE();
        persona.setNombre(dto.getNombre());
        persona.setAp(dto.getAp());
        persona.setAm(dto.getAm());
        persona.setGenero(dto.getGenero());
        persona.setTipoper("Público");
        persona.setFoto(dto.getFoto());
        persona.setEstado((short) 1);

        PersonaE personaGuardada = personaRepo.save(persona);

        UsuarioE usuario = new UsuarioE();
        usuario.setLogin(dto.getLogin());
        usuario.setPasswd(
                passwordEncoder.encode(dto.getPasswd())
        );
        usuario.setEstado((short) 1);
        usuario.setPersona(personaGuardada);

        usuarioRegistroRepo.insertar(usuario);

        return UsuarioResponseDTO.from(usuario);
    }*/
// Registra una persona y su cuenta con mensajes comunes de validación.
@Override
@Transactional
public UsuarioResponseDTO registrarUsuarioConPersona(
        RegistroUsuarioRequestDTO dto
) {
    // Respeta la configuración que habilita o deshabilita el registro público.
    if (!registroHabilitado) {
        throw new NegocioException(
                403,
                "REGISTRO_PUBLICO_DESHABILITADO",
                "El registro público está deshabilitado. "
                        + "Solicita una cuenta al administrador."
        );
    }

    // Devuelve el mismo error que la asignación de acceso desde Personas.
    if (usuarioRepo.existsById(dto.getLogin())) {
        String mensaje = "Este nombre de usuario ya existe. Elige otro.";

        throw new NegocioException(
                409,
                "USUARIO_DUPLICADO",
                mensaje,
                Map.of("login", mensaje)
        );
    }

    // Valida la contraseña antes de crear la persona.
    Reglas.password(dto.getPasswd());

    PersonaE persona = new PersonaE();
    persona.setNombre(dto.getNombre());
    persona.setAp(dto.getAp());
    persona.setAm(dto.getAm());
    persona.setGenero(dto.getGenero());
    persona.setTipoper("Público");
    persona.setFoto(dto.getFoto());
    persona.setEstado((short) 1);

    PersonaE personaGuardada = personaRepo.save(persona);

    UsuarioE usuario = new UsuarioE();
    usuario.setLogin(dto.getLogin());
    usuario.setPasswd(
            passwordEncoder.encode(dto.getPasswd())
    );
    usuario.setEstado((short) 1);
    usuario.setPersona(personaGuardada);

    // Conserva la inserción y la comprobación inmediata de restricciones.
    usuarioRegistroRepo.insertar(usuario);

    return UsuarioResponseDTO.from(usuario);
}
    // Comprueba las credenciales y devuelve un token nuevo.
    @Override
    @Transactional(readOnly = true)
    public LoginResponseDTO login(LoginRequestDTO dto) {
        long versionSesion =
                jwtUtils.getSessionVersion(dto.getLogin());

        var authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        dto.getLogin(),
                        dto.getPasswd()
                )
        );

        String loginAutenticado = authentication.getName();

        UsuarioResponseDTO usuario =
                obtenerPorLogin(loginAutenticado);

        String token = jwtUtils.generateToken(
                loginAutenticado,
                versionSesion
        );

        log.info(
                "El usuario {} inició sesión",
                loginAutenticado
        );

        return new LoginResponseDTO(
                token,
                "Bearer",
                jwtUtils.getExpirationSeconds(),
                usuario
        );
    }

    // Devuelve los datos del usuario sin incluir la contraseña.
    /*@Override
    @Transactional(readOnly = true)
    public UsuarioResponseDTO obtenerPorLogin(String login) {
        UsuarioE usuario = usuarioRepo.findByLogin(login)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Usuario no encontrado"
                        )
                );

        return UsuarioResponseDTO.from(usuario);
    }*/
   // Obtiene el perfil de una cuenta sin incluir la contraseña.
@Override
@Transactional(readOnly = true)
public UsuarioResponseDTO obtenerPorLogin(String login) {
    UsuarioE usuario = usuarioRepo.findByLogin(login)
            .orElseThrow(() ->
                    new NegocioException(
                            404,
                            "USUARIO_NO_ENCONTRADO",
                            "La cuenta solicitada no existe."
                    )
            );

    return UsuarioResponseDTO.from(usuario);
}
}