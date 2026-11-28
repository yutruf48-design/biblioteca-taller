package com.example.backend.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "personas")
public class PersonaE {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "codper")
    private Integer codper;

    @Column(name = "nombre", nullable = false, length = 100)
    private String nombre;

    @Column(name = "ap", length = 100)
    private String ap;

    @Column(name = "am", length = 100)
    private String am;

    @Column(name = "estado")
    private Short estado = 1;

    @Column(name = "genero", length = 20)
    private String genero;

    @Column(name = "tipoper", length = 50)
    private String tipoper;

    @Column(name = "foto", columnDefinition = "TEXT")
    private String foto;

    // Constructor vacío (Requerido obligatoriamente por JPA)
    public PersonaE() {
    }

    // Constructor con parámetros
    public PersonaE(Integer codper, String nombre, String ap, String am, Short estado, 
        String genero, String tipoper, String foto) {
        this.codper = codper;
        this.nombre = nombre;
        this.ap = ap;
        this.am = am;
        this.estado = estado;
        this.genero = genero;
        this.tipoper = tipoper;
        this.foto = foto;
    }

    // Getters y Setters
    public Integer getCodper() {
        return codper;
    }

    public void setCodper(Integer codper) {
        this.codper = codper;
    }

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

    public Short getEstado() {
        return estado;
    }

    public void setEstado(Short estado) {
        this.estado = estado;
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
}