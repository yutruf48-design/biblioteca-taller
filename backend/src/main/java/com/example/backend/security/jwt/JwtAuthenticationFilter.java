package com.example.backend.security.jwt;

import com.example.backend.security.SecurityErrorHandler;

import io.jsonwebtoken.JwtException;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtUtils jwtUtils;
    private final UserDetailsService userDetailsService;
    private final SecurityErrorHandler errorHandler;

    public JwtAuthenticationFilter(
            JwtUtils jwtUtils,
            UserDetailsService userDetailsService,
            SecurityErrorHandler errorHandler
    ) {
        this.jwtUtils = jwtUtils;
        this.userDetailsService = userDetailsService;
        this.errorHandler = errorHandler;
    }

    // Omite la validación JWT en las rutas públicas.
    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = request.getRequestURI()
                .substring(request.getContextPath().length());

        boolean rutaPublica =
                "POST".equals(request.getMethod())
                        && ("/api/usuarios/login".equals(path)
                        || "/api/usuarios/registro".equals(path));

        return "OPTIONS".equals(request.getMethod())
                || rutaPublica
                || ("GET".equals(request.getMethod())
                && path.startsWith("/api/publico/"));
    }

    // Valida el token y establece el usuario autenticado.
    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {
        String header = request.getHeader(HttpHeaders.AUTHORIZATION);

        if (header != null
                && SecurityContextHolder.getContext().getAuthentication() == null) {
            try {
                if (!header.regionMatches(true, 0, "Bearer ", 0, 7)) {
                    throw new BadCredentialsException(
                            "Tipo de autenticación no admitido"
                    );
                }

                String token = header.substring(7);
                String login = jwtUtils.getUsernameFromToken(token);

                UserDetails userDetails =
                        userDetailsService.loadUserByUsername(login);

                if (!userDetails.isEnabled()
                        || !userDetails.isAccountNonLocked()
                        || !userDetails.isAccountNonExpired()
                        || !userDetails.isCredentialsNonExpired()) {
                    throw new BadCredentialsException(
                            "Cuenta no disponible"
                    );
                }

                UsernamePasswordAuthenticationToken authentication =
                        new UsernamePasswordAuthenticationToken(
                                userDetails,
                                null,
                                userDetails.getAuthorities()
                        );

                authentication.setDetails(
                        new WebAuthenticationDetailsSource()
                                .buildDetails(request)
                );

                var context = SecurityContextHolder.createEmptyContext();
                context.setAuthentication(authentication);
                SecurityContextHolder.setContext(context);

            } catch (JwtException
                     | IllegalArgumentException
                     | AuthenticationException e) {
                SecurityContextHolder.clearContext();

                errorHandler.commence(
                        request,
                        response,
                        new BadCredentialsException("Token inválido")
                );

                return;
            }
        }

        filterChain.doFilter(request, response);
    }
}