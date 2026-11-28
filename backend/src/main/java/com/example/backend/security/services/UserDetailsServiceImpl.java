package com.example.backend.security.services;

import com.example.backend.repository.PermisoRepository;
import com.example.backend.repository.UsuarioRepo;

import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;

@Service
public class UserDetailsServiceImpl implements UserDetailsService {

    private final UsuarioRepo usuarios;
    private final PermisoRepository permisos;

    public UserDetailsServiceImpl(
            UsuarioRepo usuarios,
            PermisoRepository permisos
    ) {
        this.usuarios = usuarios;
        this.permisos = permisos;
    }

    // Carga la cuenta y sus permisos para autenticar la petición.
    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String login) {
        var usuario = usuarios.findByLogin(login)
                .orElseThrow(() ->
                        new UsernameNotFoundException("Cuenta no encontrada")
                );

        var authorities = new ArrayList<>(permisos.permisos(login));
        authorities.add("ROLE_USER");

        boolean cuentaInactiva =
                !Short.valueOf((short) 1).equals(usuario.getEstado())
                        || !Short.valueOf((short) 1)
                        .equals(usuario.getPersona().getEstado());

        return User.withUsername(usuario.getLogin())
                .password(usuario.getPasswd())
                .authorities(authorities.toArray(String[]::new))
                .disabled(cuentaInactiva)
                .build();
    }
}