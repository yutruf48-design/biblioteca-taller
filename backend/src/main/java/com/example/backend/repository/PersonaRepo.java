package com.example.backend.repository;

import com.example.backend.model.PersonaE;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PersonaRepo extends JpaRepository<PersonaE, Integer> {
    // Hereda métodos como save(), findById(), findAll(), deleteById(), etc.
    // Usamos 'Integer' porque el ID 'codper' es de tipo Integer.
}