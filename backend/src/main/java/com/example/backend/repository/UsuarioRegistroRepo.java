package com.example.backend.repository;

import com.example.backend.model.UsuarioE;

import jakarta.persistence.EntityManager;

import org.springframework.stereotype.Repository;

@Repository
public class UsuarioRegistroRepo {

    private final EntityManager entityManager;

    // Recibe el administrador de entidades de JPA.
    public UsuarioRegistroRepo(EntityManager entityManager) {
        this.entityManager = entityManager;
    }

    // Inserta un usuario nuevo y comprueba las restricciones de la base.
    public void insertar(UsuarioE usuario) {
        entityManager.persist(usuario);
        entityManager.flush();
    }
}
