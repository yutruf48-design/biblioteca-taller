package com.example.backend.model;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "usuarios")
public class UsuarioE {

    @Id
    @Column(name = "login", length = 50)
    private String login;

    @Column(name = "passwd", nullable = false, length = 255)
    private String passwd;

    @Column(name = "estado")
    private Short estado = 1;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(
            name = "codper",
            referencedColumnName = "codper",
            unique = true,
            nullable = false
    )
    private PersonaE persona;

    // Permite que JPA cree la entidad.
    public UsuarioE() {
    }

    // Crea un usuario con sus datos y la persona relacionada.
    public UsuarioE(
            String login,
            String passwd,
            Short estado,
            PersonaE persona
    ) {
        this.login = login;
        this.passwd = passwd;
        this.estado = estado;
        this.persona = persona;
    }

    // Métodos para leer y asignar los datos del usuario.
    public String getLogin() {
        return login;
    }

    public void setLogin(String login) {
        this.login = login;
    }

    @JsonIgnore
    public String getPasswd() {
        return passwd;
    }

    public void setPasswd(String passwd) {
        this.passwd = passwd;
    }

    public Short getEstado() {
        return estado;
    }

    public void setEstado(Short estado) {
        this.estado = estado;
    }

    public PersonaE getPersona() {
        return persona;
    }

    public void setPersona(PersonaE persona) {
        this.persona = persona;
    }
}