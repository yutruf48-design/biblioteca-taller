package com.example.backend.repository;

import com.example.backend.model.UsuarioE;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface UsuarioRepo extends JpaRepository<UsuarioE, String> {
    // Usamos 'String' porque la clave primaria 'login' es de tipo String.

    // Método derivado personalizado para buscar usuario por su login
    Optional<UsuarioE> findByLogin(String login);
}