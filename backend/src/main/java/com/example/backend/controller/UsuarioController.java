package com.example.backend.controller;

import com.example.backend.dto.request.LoginRequestDTO;
import com.example.backend.dto.request.RegistroUsuarioRequestDTO;
import com.example.backend.dto.response.LoginResponseDTO;
import com.example.backend.dto.response.UsuarioResponseDTO;
import com.example.backend.service.IUsuarioService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.security.Principal;

@RestController
@RequestMapping("/api/usuarios")
public class UsuarioController {

    private final IUsuarioService usuarioService;

    // Recibe el servicio encargado de las operaciones de usuarios.
    public UsuarioController(IUsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    // POST: Registrar un usuario (http://localhost:8081/api/usuarios/registro).
    @PostMapping("/registro")
    public ResponseEntity<UsuarioResponseDTO> registrarCompleto(
            @Valid @RequestBody RegistroUsuarioRequestDTO dto
    ) {
        UsuarioResponseDTO usuario =
                usuarioService.registrarUsuarioConPersona(dto);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(usuario);
    }

    // POST: Iniciar sesión (http://localhost:8081/api/usuarios/login).
    @PostMapping("/login")
    public ResponseEntity<LoginResponseDTO> login(
            @Valid @RequestBody LoginRequestDTO dto
    ) {
        LoginResponseDTO respuesta = usuarioService.login(dto);

        return ResponseEntity.ok()
                .header("Cache-Control", "no-store")
                .body(respuesta);
    }

    // GET: Obtener el perfil propio (http://localhost:8081/api/usuarios/me).
    @GetMapping("/me")
    public UsuarioResponseDTO miPerfil(Principal principal) {
        return usuarioService.obtenerPorLogin(principal.getName());
    }

    // GET: Consultar un login propio (http://localhost:8081/api/usuarios/cristian).
    @GetMapping("/{login}")
    @PreAuthorize("#p0 == authentication.name")
    public UsuarioResponseDTO obtenerPorLogin(
            @PathVariable("login") String login
    ) {
        return usuarioService.obtenerPorLogin(login);
    }
}