package com.example.backend.dto.request;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.nio.charset.StandardCharsets;

public class RegistroUsuarioRequestDTO {

    @NotBlank(message = "El nombre es obligatorio")
    @Size(max = 100, message = "El nombre no puede superar 100 caracteres")
    private String nombre;

    @Size(max = 100, message = "El apellido paterno no puede superar 100 caracteres")
    private String ap;

    @Size(max = 100, message = "El apellido materno no puede superar 100 caracteres")
    private String am;

    @Size(max = 20, message = "El género no puede superar 20 caracteres")
    private String genero;

    @Size(max = 50, message = "El tipo de persona no puede superar 50 caracteres")
    private String tipoper;

    @Size(max = 2048, message = "La ruta de la foto es demasiado larga")
    private String foto;

    @NotBlank(message = "El usuario es obligatorio")
    @Size(max = 50, message = "El usuario no puede superar 50 caracteres")
    @Pattern(
            regexp = "[A-Za-z0-9_.@-]+",
            message = "El usuario solo admite letras, números, guion, punto, @ y guion bajo"
    )
    private String login;

    @NotBlank(message = "La contraseña es obligatoria")
    @Size(
            min = 8,
            max = 72,
            message = "La contraseña debe tener entre 8 y 72 caracteres"
    )
    private String passwd;

    // Permite crear el DTO al recibir el JSON.
    public RegistroUsuarioRequestDTO() {
    }

    // Métodos para leer y asignar los datos del registro.
    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getAp() {
        return ap;
    }

    public void setAp(String ap) {
        this.ap = ap;
    }

    public String getAm() {
        return am;
    }

    public void setAm(String am) {
        this.am = am;
    }

    public String getGenero() {
        return genero;
    }

    public void setGenero(String genero) {
        this.genero = genero;
    }

    public String getTipoper() {
        return tipoper;
    }

    public void setTipoper(String tipoper) {
        this.tipoper = tipoper;
    }

    public String getFoto() {
        return foto;
    }

    public void setFoto(String foto) {
        this.foto = foto;
    }

    public String getLogin() {
        return login;
    }

    public void setLogin(String login) {
        this.login = login;
    }

    public String getPasswd() {
        return passwd;
    }

    public void setPasswd(String passwd) {
        this.passwd = passwd;
    }

    // Comprueba el límite de 72 bytes que utilizaremos con BCrypt.
    @JsonIgnore
    @AssertTrue(message = "La contraseña no puede superar 72 bytes UTF-8")
    public boolean isPasswdDentroLimite() {
        return passwd == null
                || passwd.getBytes(StandardCharsets.UTF_8).length <= 72;
    }
}