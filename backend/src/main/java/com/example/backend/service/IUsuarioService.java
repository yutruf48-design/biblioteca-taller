package com.example.backend.service;

import com.example.backend.dto.request.LoginRequestDTO;
import com.example.backend.dto.request.RegistroUsuarioRequestDTO;
import com.example.backend.dto.response.LoginResponseDTO;
import com.example.backend.dto.response.UsuarioResponseDTO;

public interface IUsuarioService {

    // Registra una persona y su usuario.
    UsuarioResponseDTO registrarUsuarioConPersona(
            RegistroUsuarioRequestDTO dto
    );

    // Comprueba las credenciales y devuelve el token con el perfil.
    LoginResponseDTO login(LoginRequestDTO dto);

    // Obtiene los datos de un usuario sin incluir su contraseña.
    UsuarioResponseDTO obtenerPorLogin(String login);
}