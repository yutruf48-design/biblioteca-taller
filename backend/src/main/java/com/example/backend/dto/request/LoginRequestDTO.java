package com.example.backend.dto.request;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.nio.charset.StandardCharsets;

public class LoginRequestDTO {

    @NotBlank(message = "El usuario es obligatorio")
    @Size(max = 50, message = "El usuario no puede superar 50 caracteres")
    @Pattern(
            regexp = "[A-Za-z0-9_.@-]+",
            message = "El usuario solo admite letras, números, guion, punto, @ y guion bajo"
    )
    private String login;

    @NotBlank(message = "La contraseña es obligatoria")
    @Size(max = 72, message = "La contraseña no puede superar 72 caracteres")
    private String passwd;

    // Permite crear el DTO al recibir el JSON.
    public LoginRequestDTO() {
    }

    // Permite crear el DTO proporcionando las credenciales.
    public LoginRequestDTO(String login, String passwd) {
        this.login = login;
        this.passwd = passwd;
    }

    // Obtiene el nombre de usuario.
    public String getLogin() {
        return login;
    }

    // Asigna el nombre de usuario.
    public void setLogin(String login) {
        this.login = login;
    }

    // Obtiene la contraseña recibida.
    public String getPasswd() {
        return passwd;
    }

    // Asigna la contraseña recibida.
    public void setPasswd(String passwd) {
        this.passwd = passwd;
    }

    // Comprueba el límite de 72 bytes que se utiliza con BCrypt.
    @JsonIgnore
    @AssertTrue(message = "La contraseña no puede superar 72 bytes UTF-8")
    public boolean isPasswdDentroLimite() {
        return passwd == null
                || passwd.getBytes(StandardCharsets.UTF_8).length <= 72;
    }
}